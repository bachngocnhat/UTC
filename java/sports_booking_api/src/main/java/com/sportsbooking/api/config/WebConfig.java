package com.sportsbooking.api.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import com.sportsbooking.api.security.AuthInterceptor;

/*
 * Đăng ký AuthInterceptor: áp dụng cho mọi đường dẫn /api/**,
 * TRỪ /api/auth/login (chưa đăng nhập thì chưa có token).
 * Sau này thêm API đăng ký (/api/auth/register) thì cũng thêm vào excludePathPatterns.
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;

    public WebConfig(AuthInterceptor authInterceptor) {
        this.authInterceptor = authInterceptor;
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login");
    }
}
