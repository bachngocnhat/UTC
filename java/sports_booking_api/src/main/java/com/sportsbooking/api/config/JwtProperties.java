package com.sportsbooking.api.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/*
 * Đọc phần "app.jwt" trong application.yml vào record này:
 *     app.jwt.secret              → secret()
 *     app.jwt.expiration-minutes  → expirationMinutes()   (Spring tự đổi kebab-case thành camelCase)
 * Nhờ @ConfigurationPropertiesScan ở lớp Application, Spring tự tạo bean này để JwtService dùng.
 */
@ConfigurationProperties(prefix = "app.jwt")
public record JwtProperties(String secret, long expirationMinutes) {
}
