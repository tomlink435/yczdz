package com.yancheng.buddyfinder.service;

import com.yancheng.buddyfinder.config.RabbitMQConfig;
import com.yancheng.buddyfinder.entity.Application;
import com.yancheng.buddyfinder.entity.BuddyRequest;
import com.yancheng.buddyfinder.entity.Message;
import com.yancheng.buddyfinder.repository.ApplicationRepository;
import com.yancheng.buddyfinder.repository.BuddyRequestRepository;
import com.yancheng.buddyfinder.repository.MessageRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 申请服务类
 * 处理用户申请加入找搭子需求的业务逻辑
 * 使用Redis分布式锁防止并发申请导致超员
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final BuddyRequestRepository buddyRequestRepository;
    private final MessageRepository messageRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final BuddyRequestService buddyRequestService; // 用于更新热度分数

    private static final String LOCK_KEY_PREFIX = "lock:buddy_request:";
    private static final long LOCK_EXPIRE_SECONDS = 10; // 锁过期时间10秒

    /**
     * 申请加入找搭子需求
     * 使用Redis分布式锁确保并发安全
     */
    @Transactional
    public Application applyForRequest(Long buddyRequestId, Long applicantId, String message) {
        // 1. 检查是否已经申请过
        if (applicationRepository.existsByBuddyRequestIdAndApplicantId(buddyRequestId, applicantId)) {
            throw new RuntimeException("您已经申请过此需求，请勿重复申请");
        }

        // 2. 获取找搭子需求信息
        BuddyRequest request = buddyRequestRepository.findById(buddyRequestId)
                .orElseThrow(() -> new RuntimeException("找搭子需求不存在"));

        // 3. 检查是否是自己发布的需求
        if (request.getUserId().equals(applicantId)) {
            throw new RuntimeException("不能申请自己发布的需求");
        }

        // 4. 检查需求状态
        if (!"OPEN".equals(request.getStatus())) {
            throw new RuntimeException("该需求已关闭，无法申请");
        }

        // 5. 使用Redis分布式锁，防止并发申请导致超员
        String lockKey = LOCK_KEY_PREFIX + buddyRequestId;
        String lockValue = UUID.randomUUID().toString(); // 锁的唯一标识

        try {
            // 尝试获取锁，设置过期时间防止死锁
            Boolean lockAcquired = redisTemplate.opsForValue().setIfAbsent(
                    lockKey, 
                    lockValue, 
                    LOCK_EXPIRE_SECONDS, 
                    TimeUnit.SECONDS
            );

            if (Boolean.FALSE.equals(lockAcquired)) {
                // 获取锁失败，说明有其他请求正在处理
                throw new RuntimeException("系统繁忙，请稍后重试");
            }

            log.debug("成功获取分布式锁: {}", lockKey);

            // 6. 在锁保护下重新检查人数（双重检查）
            BuddyRequest lockedRequest = buddyRequestRepository.findById(buddyRequestId)
                    .orElseThrow(() -> new RuntimeException("找搭子需求不存在"));

            if (lockedRequest.getCurrentCount() >= lockedRequest.getRequiredCount()) {
                throw new RuntimeException("该需求已满员，无法申请");
            }

            // 7. 创建申请记录
            Application application = new Application();
            application.setBuddyRequestId(buddyRequestId);
            application.setApplicantId(applicantId);
            application.setMessage(message);
            application.setStatus("PENDING");

            Application savedApplication = applicationRepository.save(application);

            // 8. 更新需求的热度分数（新增申请+10分）
            buddyRequestService.onApplicationCreated(buddyRequestId);

            // 9. 发送RabbitMQ消息通知发布者
            try {
                Map<String, Object> notificationMessage = new HashMap<>();
                notificationMessage.put("type", "NEW_APPLICATION");
                notificationMessage.put("applicationId", savedApplication.getId());
                notificationMessage.put("buddyRequestId", buddyRequestId);
                notificationMessage.put("applicantId", applicantId);
                notificationMessage.put("message", message);
                notificationMessage.put("timestamp", System.currentTimeMillis());

                rabbitTemplate.convertAndSend(RabbitMQConfig.BUDDY_QUEUE, notificationMessage);
                log.info("已发送新申请通知消息到RabbitMQ，申请ID: {}", savedApplication.getId());
            } catch (Exception e) {
                log.warn("RabbitMQ消息发送失败，但不影响申请创建: {}", e.getMessage());
            }

            log.info("申请创建成功，申请ID: {}, 需求ID: {}", savedApplication.getId(), buddyRequestId);
            return savedApplication;

        } finally {
            // 10. 释放锁（使用Lua脚本确保原子性）
            releaseLock(lockKey, lockValue);
        }
    }

    /**
     * 通过申请（发布者审核通过）
     * 使用分布式锁确保并发安全
     */
    @Transactional
    public Application acceptApplication(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("申请不存在"));

        if (!"PENDING".equals(application.getStatus())) {
            throw new RuntimeException("该申请已处理，无法重复操作");
        }

        Long buddyRequestId = application.getBuddyRequestId();
        String lockKey = LOCK_KEY_PREFIX + buddyRequestId;
        String lockValue = UUID.randomUUID().toString();

        try {
            // 获取分布式锁
            Boolean lockAcquired = redisTemplate.opsForValue().setIfAbsent(
                    lockKey, 
                    lockValue, 
                    LOCK_EXPIRE_SECONDS, 
                    TimeUnit.SECONDS
            );

            if (Boolean.FALSE.equals(lockAcquired)) {
                throw new RuntimeException("系统繁忙，请稍后重试");
            }

            // 在锁保护下检查人数
            BuddyRequest request = buddyRequestRepository.findById(buddyRequestId)
                    .orElseThrow(() -> new RuntimeException("找搭子需求不存在"));

            if (request.getCurrentCount() >= request.getRequiredCount()) {
                throw new RuntimeException("该需求已满员，无法通过更多申请");
            }

            // 更新申请状态
            application.setStatus("ACCEPTED");
            Application savedApplication = applicationRepository.save(application);
            // 刷新实体以确保状态已保存
            applicationRepository.flush();
            log.info("申请状态已更新为ACCEPTED，申请ID: {}, 状态: {}", savedApplication.getId(), savedApplication.getStatus());

            // 更新需求的当前人数
            request.setCurrentCount(request.getCurrentCount() + 1);
            
            // 如果已满员，更新需求状态
            if (request.getCurrentCount() >= request.getRequiredCount()) {
                request.setStatus("FULL");
            }
            
            buddyRequestRepository.save(request);
            
            // 清除缓存，确保数据一致性
            buddyRequestService.clearCache();

            // 创建通知消息并保存到数据库
            try {
                Message notification = new Message();
                notification.setSenderId(null); // 系统消息
                notification.setReceiverId(application.getApplicantId());
                notification.setBuddyRequestId(buddyRequestId);
                notification.setType("NOTIFICATION");
                notification.setContent(String.format("恭喜！您的申请已通过。需求：%s", request.getTitle()));
                notification.setIsRead(false);
                messageRepository.save(notification);
                log.info("已创建申请通过通知消息，接收者ID: {}", application.getApplicantId());
            } catch (Exception e) {
                log.warn("创建通知消息失败: {}", e.getMessage());
            }

            // 发送RabbitMQ消息通知
            try {
                Map<String, Object> notificationMessage = new HashMap<>();
                notificationMessage.put("type", "APPLICATION_ACCEPTED");
                notificationMessage.put("applicationId", applicationId);
                notificationMessage.put("buddyRequestId", buddyRequestId);
                notificationMessage.put("applicantId", application.getApplicantId());
                notificationMessage.put("timestamp", System.currentTimeMillis());

                rabbitTemplate.convertAndSend(RabbitMQConfig.BUDDY_QUEUE, notificationMessage);
            } catch (Exception e) {
                log.warn("RabbitMQ消息发送失败: {}", e.getMessage());
            }

            log.info("申请已通过，申请ID: {}, 需求ID: {}", applicationId, buddyRequestId);
            return application;

        } finally {
            releaseLock(lockKey, lockValue);
        }
    }

    /**
     * 拒绝申请
     */
    @Transactional
    public Application rejectApplication(Long applicationId) {
        Application application = applicationRepository.findById(applicationId)
                .orElseThrow(() -> new RuntimeException("申请不存在"));

        if (!"PENDING".equals(application.getStatus())) {
            throw new RuntimeException("该申请已处理，无法重复操作");
        }

        application.setStatus("REJECTED");
        Application savedApplication = applicationRepository.save(application);
        // 刷新实体以确保状态已保存到数据库
        applicationRepository.flush();
        log.info("申请状态已更新为REJECTED，申请ID: {}, 状态: {}", savedApplication.getId(), savedApplication.getStatus());
        return savedApplication;
    }

    /**
     * 获取某个需求的所有申请
     */
    public List<Application> getApplicationsByRequestId(Long buddyRequestId) {
        return applicationRepository.findByBuddyRequestId(buddyRequestId);
    }

    /**
     * 获取某个用户的所有申请
     */
    public List<Application> getApplicationsByApplicantId(Long applicantId) {
        List<Application> applications = applicationRepository.findByApplicantId(applicantId);
        // 调试：记录返回的申请状态
        applications.forEach(app -> 
            log.debug("返回申请ID: {}, 状态: {}", app.getId(), app.getStatus())
        );
        return applications;
    }

    /**
     * 检查用户是否已申请某个需求
     * 
     * @param buddyRequestId 找搭子需求ID
     * @param applicantId 申请人ID
     * @return 如果已申请返回Application对象，否则返回null
     */
    public Application checkApplication(Long buddyRequestId, Long applicantId) {
        return applicationRepository.findByBuddyRequestIdAndApplicantId(buddyRequestId, applicantId)
                .orElse(null);
    }

    /**
     * 批量检查用户对多个需求的申请状态
     * 
     * @param requestIds 需求ID列表
     * @param applicantId 申请人ID
     * @return Map<需求ID, 申请状态>，如果已申请则value为Application对象，否则为null
     */
    public Map<Long, Application> checkApplicationsBatch(List<Long> requestIds, Long applicantId) {
        Map<Long, Application> result = new HashMap<>();
        for (Long requestId : requestIds) {
            applicationRepository.findByBuddyRequestIdAndApplicantId(requestId, applicantId)
                    .ifPresent(app -> result.put(requestId, app));
        }
        return result;
    }

    /**
     * 释放分布式锁
     * 使用Lua脚本确保原子性：只有锁的持有者才能释放锁
     */
    private void releaseLock(String lockKey, String lockValue) {
        try {
            // Lua脚本：只有当锁的值匹配时才删除锁
            String luaScript = 
                "if redis.call('get', KEYS[1]) == ARGV[1] then " +
                "    return redis.call('del', KEYS[1]) " +
                "else " +
                "    return 0 " +
                "end";

            DefaultRedisScript<Long> script = new DefaultRedisScript<>();
            script.setScriptText(luaScript);
            script.setResultType(Long.class);

            Long result = redisTemplate.execute(script, Collections.singletonList(lockKey), lockValue);
            
            if (result != null && result > 0) {
                log.debug("成功释放分布式锁: {}", lockKey);
            } else {
                log.warn("释放锁失败，可能锁已过期或被其他线程释放: {}", lockKey);
            }
        } catch (Exception e) {
            log.error("释放分布式锁时发生错误: {}", e.getMessage());
        }
    }
}

