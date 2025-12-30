package com.yancheng.buddyfinder.config;

import com.yancheng.buddyfinder.interceptor.AuthInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web配置类
 * 配置拦截器，设置哪些路径需要Token验证，哪些路径不需要
 */
@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                // 排除不需要Token验证的路径
                .excludePathPatterns(
                        "/api/users/register",      // 用户注册
                        "/api/users/login",         // 用户登录
                        "/api/buddy-requests/hot",  // 热门推荐（不需要Token）
                        "/api/test/**"              // 测试接口
                )
                // 其他所有路径都需要Token验证
                .addPathPatterns("/api/**");
    }
}

