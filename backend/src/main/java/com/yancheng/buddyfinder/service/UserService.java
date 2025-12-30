package com.yancheng.buddyfinder.service;

import com.yancheng.buddyfinder.entity.User;
import com.yancheng.buddyfinder.repository.UserRepository;
import com.yancheng.buddyfinder.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 用户服务类
 * 处理用户的业务逻辑
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final JwtUtil jwtUtil;

    private static final String CACHE_KEY_PREFIX = "user:";
    private static final String TOKEN_KEY_PREFIX = "token:";
    private static final long CACHE_EXPIRE_HOURS = 2; // 缓存2小时

    @Value("${jwt.expiration:86400000}") // 默认24小时（86400000毫秒）
    private Long tokenExpiration; // Token过期时间（毫秒）

    /**
     * 获取所有用户列表
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * 根据ID获取用户信息
     * 优先从Redis缓存读取
     */
    public User getUserById(Long id) {
        String cacheKey = CACHE_KEY_PREFIX + id;
        
        // 尝试从Redis缓存读取（如果Redis不可用，直接查询数据库）
        try {
            User cached = (User) redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("从Redis缓存读取用户信息: {}", id);
                return cached;
            }
        } catch (Exception e) {
            log.warn("Redis缓存读取失败，直接查询数据库: {}", e.getMessage());
        }

        // 从数据库查询
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("用户不存在"));

        // 存入Redis缓存（如果Redis可用）
        try {
            redisTemplate.opsForValue().set(cacheKey, user, CACHE_EXPIRE_HOURS, TimeUnit.HOURS);
        } catch (Exception e) {
            log.warn("Redis缓存写入失败: {}", e.getMessage());
        }
        
        return user;
    }

    /**
     * 根据用户名查找用户
     */
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElse(null);
    }

    /**
     * 用户注册
     */
    public User register(String username, String password, String nickname, String phone, String email) {
        // 检查用户名是否已存在
        if (userRepository.findByUsername(username).isPresent()) {
            throw new RuntimeException("用户名已存在");
        }
        
        // 检查手机号是否已存在（如果提供了手机号）
        if (phone != null && !phone.isEmpty()) {
            if (userRepository.findByPhone(phone).isPresent()) {
                throw new RuntimeException("手机号已被注册");
            }
        }
        
        // 创建新用户
        User user = new User();
        user.setUsername(username);
        user.setPassword(password); // 实际项目中应该加密存储
        user.setNickname(nickname != null ? nickname : username);
        user.setPhone(phone);
        user.setEmail(email);
        user.setStatus("ACTIVE");
        
        User savedUser = userRepository.save(user);
        
        // 清除缓存
        try {
            redisTemplate.delete(CACHE_KEY_PREFIX + savedUser.getId());
        } catch (Exception e) {
            log.warn("清除用户缓存失败: {}", e.getMessage());
        }
        
        log.info("用户注册成功，ID: {}, 用户名: {}", savedUser.getId(), savedUser.getUsername());
        return savedUser;
    }

    /**
     * 用户登录
     * 生成JWT Token并存储到Redis
     * 
     * @param username 用户名
     * @param password 密码
     * @return 包含用户信息和Token的Map
     */
    public String login(String username, String password) {
        User user = getUserByUsername(username);
        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 验证密码（实际项目中应该使用加密比较）
        if (!user.getPassword().equals(password)) {
            throw new RuntimeException("用户名或密码错误");
        }
        
        // 检查账户状态
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new RuntimeException("账户已被禁用");
        }
        
        // 生成JWT Token
        String token = jwtUtil.generateToken(user.getId(), user.getUsername());
        
        // 将Token存储到Redis，key为 token:userId，value为token字符串
        String tokenKey = TOKEN_KEY_PREFIX + user.getId();
        try {
            // 计算过期时间（秒）：从毫秒转换为秒
            long expireSeconds = tokenExpiration / 1000;
            redisTemplate.opsForValue().set(tokenKey, token, expireSeconds, TimeUnit.SECONDS);
            log.info("Token已存储到Redis，用户ID: {}, Token过期时间: {}秒", user.getId(), expireSeconds);
        } catch (Exception e) {
            log.warn("Token存储到Redis失败: {}", e.getMessage());
            // Token存储失败不影响登录，但建议记录日志
        }
        
        log.info("用户登录成功，ID: {}, 用户名: {}, Token已生成", user.getId(), user.getUsername());
        return token;
    }

    /**
     * 验证Token是否有效（检查Redis中是否存在）
     * 
     * @param token JWT Token
     * @return 用户ID，如果Token无效则返回null
     */
    public Long validateToken(String token) {
        // 先验证JWT Token本身是否有效
        if (!jwtUtil.validateToken(token)) {
            log.warn("JWT Token验证失败");
            return null;
        }
        
        // 从Token中获取用户ID
        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            log.warn("无法从Token中获取用户ID");
            return null;
        }
        
        // 检查Redis中是否存在该Token
        String tokenKey = TOKEN_KEY_PREFIX + userId;
        try {
            String storedToken = (String) redisTemplate.opsForValue().get(tokenKey);
            if (storedToken == null || !storedToken.equals(token)) {
                log.warn("Token在Redis中不存在或已过期，用户ID: {}", userId);
                return null;
            }
            return userId;
        } catch (Exception e) {
            log.warn("从Redis验证Token失败: {}", e.getMessage());
            // Redis失败时，如果JWT Token有效，仍然允许访问（降级策略）
            return userId;
        }
    }

    /**
     * 用户登出，删除Redis中的Token
     * 
     * @param token JWT Token
     */
    public void logout(String token) {
        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId != null) {
            String tokenKey = TOKEN_KEY_PREFIX + userId;
            try {
                redisTemplate.delete(tokenKey);
                log.info("用户登出成功，已删除Redis中的Token，用户ID: {}", userId);
            } catch (Exception e) {
                log.warn("删除Redis中的Token失败: {}", e.getMessage());
            }
        }
    }
}

