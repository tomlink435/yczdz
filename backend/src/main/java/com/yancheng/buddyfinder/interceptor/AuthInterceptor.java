package com.yancheng.buddyfinder.interceptor;

import com.yancheng.buddyfinder.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 认证拦截器
 * 验证请求中的Token，除了公开API外，其他API都需要Token验证
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class AuthInterceptor implements HandlerInterceptor {

    private final UserService userService;

    /**
     * 在请求处理之前进行拦截
     * 验证Token并将用户ID存储到request attribute中
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 获取Authorization请求头
        String authHeader = request.getHeader("Authorization");
        
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // 没有Token，返回401未授权
            sendErrorResponse(response, "未提供Token，请先登录");
            return false;
        }

        // 提取Token
        String token = authHeader.substring(7);
        
        // 验证Token
        Long userId = userService.validateToken(token);
        if (userId == null) {
            // Token无效，返回401未授权
            sendErrorResponse(response, "Token无效或已过期，请重新登录");
            return false;
        }

        // Token有效，将用户ID存储到request attribute中，供Controller使用
        request.setAttribute("userId", userId);
        
        log.debug("Token验证成功，用户ID: {}", userId);
        return true;
    }

    /**
     * 发送错误响应
     */
    private void sendErrorResponse(HttpServletResponse response, String message) throws Exception {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(
            "{\"status\":\"error\",\"message\":\"" + message + "\"}"
        );
        response.getWriter().flush();
    }
}

