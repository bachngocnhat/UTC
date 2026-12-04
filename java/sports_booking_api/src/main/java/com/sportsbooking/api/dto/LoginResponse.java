package com.sportsbooking.api.dto;

/*
 * JSON trả về khi đăng nhập thành công:
 * {
 *   "accessToken": "eyJhbGciOi...",   ← client lưu lại, gửi kèm mọi request sau
 *   "tokenType": "Bearer",
 *   "expiresIn": 3600,                ← số giây token còn hiệu lực
 *   "user": { "id": 2, "username": "chusan_level", ... }
 * }
 */
public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresIn,
        UserResponse user
) {
}
