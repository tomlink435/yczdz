package com.yancheng.buddyfinder.service;

import com.yancheng.buddyfinder.config.RabbitMQConfig;
import com.yancheng.buddyfinder.entity.BuddyRequest;
import com.yancheng.buddyfinder.repository.BuddyRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 找搭子需求服务类
 * 处理找搭子需求的业务逻辑
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class BuddyRequestService {

    private final BuddyRequestRepository buddyRequestRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final RabbitTemplate rabbitTemplate; // RabbitMQ消息模板，用于发送消息

    private static final String CACHE_KEY_PREFIX = "buddy:request:";
    private static final String CACHE_LIST_KEY = "buddy:request:list";
    private static final String HOT_REQUESTS_KEY = "hot:buddy_requests"; // 热门需求Sorted Set
    private static final long CACHE_EXPIRE_HOURS = 1; // 缓存1小时

    /**
     * 获取所有找搭子需求列表
     * 优先从Redis缓存读取，如果没有则从数据库查询并缓存
     */
    public List<BuddyRequest> getAllRequests() {
        // 尝试从Redis缓存读取（如果Redis不可用，直接查询数据库）
        try {
            @SuppressWarnings("unchecked")
            List<BuddyRequest> cachedList = (List<BuddyRequest>) redisTemplate.opsForValue().get(CACHE_LIST_KEY);
            
            if (cachedList != null && !cachedList.isEmpty()) {
                log.debug("从Redis缓存读取找搭子需求列表");
                // 过滤掉已满员的需求
                return cachedList.stream()
                        .filter(r -> !"FULL".equals(r.getStatus()) && r.getCurrentCount() < r.getRequiredCount())
                        .toList();
            }
        } catch (Exception e) {
            log.warn("Redis缓存读取失败，直接查询数据库: {}", e.getMessage());
        }

        // 缓存未命中或Redis不可用，从数据库查询
        List<BuddyRequest> requests = buddyRequestRepository.findAll();
        
        // 过滤掉已满员的需求
        requests = requests.stream()
                .filter(r -> !"FULL".equals(r.getStatus()) && r.getCurrentCount() < r.getRequiredCount())
                .toList();
        
        // 存入Redis缓存（如果Redis可用）
        try {
            if (!requests.isEmpty()) {
                redisTemplate.opsForValue().set(CACHE_LIST_KEY, requests, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
                log.debug("找搭子需求列表已存入Redis缓存");
            }
        } catch (Exception e) {
            log.warn("Redis缓存写入失败，继续使用数据库查询: {}", e.getMessage());
        }

        return requests;
    }

    /**
     * 根据ID获取找搭子需求详情
     */
    public BuddyRequest getRequestById(Long id) {
        String cacheKey = CACHE_KEY_PREFIX + id;
        
        // 尝试从Redis缓存读取（如果Redis不可用，直接查询数据库）
        try {
            BuddyRequest cached = (BuddyRequest) redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("从Redis缓存读取找搭子需求详情: {}", id);
                return cached;
            }
        } catch (Exception e) {
            log.warn("Redis缓存读取失败，直接查询数据库: {}", e.getMessage());
        }

        // 从数据库查询
        BuddyRequest request = buddyRequestRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("找搭子需求不存在"));

        // 存入Redis缓存（如果Redis可用）
        try {
            redisTemplate.opsForValue().set(cacheKey, request, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Redis缓存写入失败: {}", e.getMessage());
        }
        
        return request;
    }

    /**
     * 根据分类获取找搭子需求
     */
    public List<BuddyRequest> getRequestsByCategory(String category) {
        List<BuddyRequest> results = buddyRequestRepository.findByCategory(category);
        // 过滤掉已满员的需求
        return results.stream()
                .filter(r -> !"FULL".equals(r.getStatus()) && r.getCurrentCount() < r.getRequiredCount())
                .toList();
    }

    /**
     * 根据状态获取找搭子需求
     */
    public List<BuddyRequest> getRequestsByStatus(String status) {
        return buddyRequestRepository.findByStatus(status);
    }

    /**
     * 获取即将开始的活动（活动时间在未来）
     */
    public List<BuddyRequest> getUpcomingRequests() {
        return buddyRequestRepository.findByActivityTimeAfter(LocalDateTime.now());
    }

    /**
     * 清除缓存（当数据更新时调用）
     */
    public void clearCache() {
        redisTemplate.delete(CACHE_LIST_KEY);
        log.debug("已清除找搭子需求列表缓存");
    }

    /**
     * 关键词搜索
     * 在标题和描述中搜索包含关键词的需求
     */
    public List<BuddyRequest> searchByKeyword(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllRequests();
        }
        List<BuddyRequest> results = buddyRequestRepository.searchByKeyword(keyword.trim());
        // 过滤掉已满员的需求
        return results.stream()
                .filter(r -> !"FULL".equals(r.getStatus()) && r.getCurrentCount() < r.getRequiredCount())
                .toList();
    }

    /**
     * 多条件组合搜索
     * 支持按分类、状态、地点、关键词组合查询
     */
    public List<BuddyRequest> searchByConditions(String category, String status, 
                                                  String location, String keyword) {
        // 处理空字符串为null
        String cat = (category != null && !category.trim().isEmpty()) ? category.trim() : null;
        String stat = (status != null && !status.trim().isEmpty()) ? status.trim() : null;
        String loc = (location != null && !location.trim().isEmpty()) ? location.trim() : null;
        String kw = (keyword != null && !keyword.trim().isEmpty()) ? keyword.trim() : null;
        
        List<BuddyRequest> results = buddyRequestRepository.searchByMultipleConditions(cat, stat, loc, kw);
        // 过滤掉已满员的需求
        return results.stream()
                .filter(r -> !"FULL".equals(r.getStatus()) && r.getCurrentCount() < r.getRequiredCount())
                .toList();
    }

    /**
     * 根据地点搜索
     */
    public List<BuddyRequest> searchByLocation(String location) {
        if (location == null || location.trim().isEmpty()) {
            return getAllRequests();
        }
        List<BuddyRequest> results = buddyRequestRepository.findByLocationContaining(location.trim());
        // 过滤掉已满员的需求
        return results.stream()
                .filter(r -> !"FULL".equals(r.getStatus()) && r.getCurrentCount() < r.getRequiredCount())
                .toList();
    }

    /**
     * 创建找搭子需求
     * 使用Redis清除缓存，使用RabbitMQ发送通知消息
     */
    public BuddyRequest createRequest(BuddyRequest request) {
        // 设置初始状态
        request.setStatus("OPEN");
        request.setCurrentCount(0);
        
        // 保存到数据库
        BuddyRequest savedRequest = buddyRequestRepository.save(request);
        
        // 1. 清除Redis缓存，使新数据立即生效
        clearCache();
        
        // 2. 使用RabbitMQ异步发送通知消息
        // 通知关注该分类的用户有新需求发布
        try {
            Map<String, Object> notificationMessage = new HashMap<>();
            notificationMessage.put("type", "NEW_BUDDY_REQUEST");
            notificationMessage.put("requestId", savedRequest.getId());
            notificationMessage.put("title", savedRequest.getTitle());
            notificationMessage.put("category", savedRequest.getCategory());
            notificationMessage.put("userId", savedRequest.getUserId());
            notificationMessage.put("timestamp", System.currentTimeMillis());
            
            // 发送消息到找搭子队列
            rabbitTemplate.convertAndSend(RabbitMQConfig.BUDDY_QUEUE, notificationMessage);
            log.info("已发送新需求通知消息到RabbitMQ，需求ID: {}", savedRequest.getId());
        } catch (Exception e) {
            // RabbitMQ发送失败不影响主流程，只记录日志
            log.warn("RabbitMQ消息发送失败，但不影响需求创建: {}", e.getMessage());
        }
        
        log.info("创建找搭子需求成功，ID: {}", savedRequest.getId());
        
        // 3. 更新热门需求排行榜（初始热度为0）
        updateHotScore(savedRequest.getId(), 0);
        
        return savedRequest;
    }

    /**
     * 获取最热门的10个找搭子需求
     * 使用Redis Sorted Set存储热度分数，按分数降序排列
     */
    public List<BuddyRequest> getHotRequests(int limit) {
        try {
            // 从Redis Sorted Set获取热门需求ID（按分数降序，取前limit个）
            // reverseRange返回Set，需要转换为List
            @SuppressWarnings("unchecked")
            java.util.Set<Object> hotIdsSet = redisTemplate.opsForZSet().reverseRange(HOT_REQUESTS_KEY, 0, limit - 1);
            
            if (hotIdsSet != null && !hotIdsSet.isEmpty()) {
                // 将Set转换为List，然后转换为Long
                List<Long> requestIds = hotIdsSet.stream()
                        .map(id -> Long.parseLong(id.toString()))
                        .toList();
                
                // 从数据库查询这些需求
                List<BuddyRequest> hotRequests = buddyRequestRepository.findAllById(requestIds);
                
                // 按照Redis中的顺序排序（保持热门顺序），过滤掉已满员的需求
                return requestIds.stream()
                        .map(id -> hotRequests.stream()
                                .filter(r -> r.getId().equals(id))
                                .findFirst()
                                .orElse(null))
                        .filter(r -> r != null && "OPEN".equals(r.getStatus()) && r.getCurrentCount() < r.getRequiredCount())
                        .toList();
            }
        } catch (Exception e) {
            log.warn("从Redis获取热门需求失败，从数据库查询: {}", e.getMessage());
        }
        
        // Redis失败时，从数据库查询（按申请数量降序），过滤掉已满员的需求
        return buddyRequestRepository.findAll().stream()
                .filter(r -> "OPEN".equals(r.getStatus()) && r.getCurrentCount() < r.getRequiredCount())
                .sorted((a, b) -> Integer.compare(b.getCurrentCount(), a.getCurrentCount()))
                .limit(limit)
                .toList();
    }


    /**
     * 更新需求的热度分数
     * 热度计算：申请数量 * 10 + 浏览量 * 1 + 时间衰减因子
     * 
     * @param requestId 需求ID
     * @param incrementScore 增加的分数（如新增申请+10，新增浏览+1）
     */
    public void updateHotScore(Long requestId, double incrementScore) {
        try {
            BuddyRequest request = buddyRequestRepository.findById(requestId).orElse(null);
            if (request == null) return;

            // 计算热度分数
            // 基础分数：申请数量 * 10 + 当前分数增量
            double baseScore = request.getCurrentCount() * 10.0 + incrementScore;
            
            // 时间衰减因子：距离发布时间越近，分数越高
            // 24小时内发布的需求额外加分
            long hoursSinceCreated = java.time.Duration.between(
                    request.getCreateTime() != null ? request.getCreateTime() : java.time.LocalDateTime.now(),
                    java.time.LocalDateTime.now()
            ).toHours();
            
            double timeBonus = Math.max(0, 100 - hoursSinceCreated); // 24小时后开始衰减
            double finalScore = baseScore + timeBonus;

            // 更新Redis Sorted Set中的分数
            redisTemplate.opsForZSet().add(HOT_REQUESTS_KEY, requestId.toString(), finalScore);
            
            log.debug("更新需求热度分数，ID: {}, 分数: {}", requestId, finalScore);
        } catch (Exception e) {
            log.warn("更新热度分数失败: {}", e.getMessage());
        }
    }

    /**
     * 获取用户发布的所有需求
     */
    public List<BuddyRequest> getRequestsByUserId(Long userId) {
        return buddyRequestRepository.findByUserId(userId);
    }

    /**
     * 更新需求信息
     */
    public BuddyRequest updateRequest(Long requestId, BuddyRequest updatedRequest) {
        BuddyRequest existingRequest = buddyRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("需求不存在"));
        
        // 更新字段
        if (updatedRequest.getTitle() != null) {
            existingRequest.setTitle(updatedRequest.getTitle());
        }
        if (updatedRequest.getDescription() != null) {
            existingRequest.setDescription(updatedRequest.getDescription());
        }
        if (updatedRequest.getCategory() != null) {
            existingRequest.setCategory(updatedRequest.getCategory());
        }
        if (updatedRequest.getLocation() != null) {
            existingRequest.setLocation(updatedRequest.getLocation());
        }
        if (updatedRequest.getActivityTime() != null) {
            existingRequest.setActivityTime(updatedRequest.getActivityTime());
        }
        if (updatedRequest.getRequiredCount() != null) {
            existingRequest.setRequiredCount(updatedRequest.getRequiredCount());
            // 如果更新后当前人数已达到或超过需要人数，更新状态为FULL
            if (existingRequest.getCurrentCount() >= existingRequest.getRequiredCount()) {
                existingRequest.setStatus("FULL");
            } else if ("FULL".equals(existingRequest.getStatus()) && existingRequest.getCurrentCount() < existingRequest.getRequiredCount()) {
                // 如果之前是FULL状态，但更新后人数未满，恢复为OPEN
                existingRequest.setStatus("OPEN");
            }
        }
        if (updatedRequest.getGenderRequirement() != null) {
            existingRequest.setGenderRequirement(updatedRequest.getGenderRequirement());
        }
        if (updatedRequest.getMinAge() != null) {
            existingRequest.setMinAge(updatedRequest.getMinAge());
        }
        if (updatedRequest.getMaxAge() != null) {
            existingRequest.setMaxAge(updatedRequest.getMaxAge());
        }
        if (updatedRequest.getContact() != null) {
            existingRequest.setContact(updatedRequest.getContact());
        }
        
        // 清除缓存
        clearCache();
        
        return buddyRequestRepository.save(existingRequest);
    }

    /**
     * 删除需求
     */
    public void deleteRequest(Long requestId) {
        BuddyRequest request = buddyRequestRepository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("需求不存在"));
        
        buddyRequestRepository.delete(request);
        
        // 清除缓存
        clearCache();
        
        // 从热门排行榜中移除
        try {
            redisTemplate.opsForZSet().remove(HOT_REQUESTS_KEY, requestId.toString());
        } catch (Exception e) {
            log.warn("从热门排行榜移除失败: {}", e.getMessage());
        }
    }

    /**
     * 当有新的申请时，更新热度分数
     */
    public void onApplicationCreated(Long requestId) {
        updateHotScore(requestId, 10.0); // 新增申请+10分
    }

    /**
     * 当需求被查看时，更新热度分数
     */
    public void onRequestViewed(Long requestId) {
        updateHotScore(requestId, 1.0); // 新增浏览+1分
    }
}

