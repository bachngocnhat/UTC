package com.sportsbooking.api.model;

import java.time.LocalDateTime;

/*
 * ============================================================================
 * User: MỘT DÒNG TRONG BẢNG users
 * ============================================================================
 * record (Java 16+): lớp chỉ chứa dữ liệu, KHÔNG đổi được sau khi tạo (immutable).
 * Java tự sinh constructor, hàm đọc (user.username(), user.role()...), equals, toString.
 * Ngắn hơn nhiều so với lớp User có getter/setter bên bài tập lớn.
 *
 * Model là dữ liệu NỘI BỘ của server (có cả passwordHash).
 * KHÔNG trả thẳng User ra JSON; phải đổi sang dto/UserResponse (không có mật khẩu).
 *
 * Ai tạo User?  UserRepository (đọc từ MySQL).
 * Ai dùng?      AuthService, UserService, AuthInterceptor.
 * ============================================================================
 */
public record User(
        int id,                     // users.id
        String username,            // users.username
        String passwordHash,        // users.password_hash (đã băm BCrypt)
        String fullName,            // users.full_name
        String phone,               // users.phone
        String email,               // users.email (có thể null)
        Role role,                  // users.role
        UserStatus status,          // users.status
        String statusReason,        // users.status_reason (lý do khóa / từ chối)
        Theme uiTheme,              // users.ui_theme
        LocalDateTime createdAt     // users.created_at
) {
}
