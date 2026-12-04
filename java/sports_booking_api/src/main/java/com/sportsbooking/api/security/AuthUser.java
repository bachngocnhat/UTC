package com.sportsbooking.api.security;

import java.time.Instant;

import com.sportsbooking.api.exception.ApiException;
import com.sportsbooking.api.model.Role;

/*
 * ============================================================================
 * AuthUser: NGƯỜI ĐANG GỌI API (lấy từ token)
 * ============================================================================
 * Bài tập lớn dùng UserSession (biến static), vì app desktop chỉ có 1 người dùng.
 * Server phục vụ NHIỀU người cùng lúc, nên không dùng biến static được.
 * Thay vào đó: MỖI request mang theo token → AuthInterceptor đọc token → tạo AuthUser
 * → gắn vào request → controller lấy ra bằng @RequestAttribute.
 * ============================================================================
 */
public record AuthUser(
        int id,
        String username,
        Role role,
        String tokenId,          // jti: mã riêng của token, dùng khi đăng xuất
        Instant tokenExpiresAt   // Thời điểm token hết hạn
) {
    /** Kiểm tra quyền ở tầng service, ví dụ me.requireRole(Role.ADMIN). Sai vai trò → 403. */
    public void requireRole(Role... allowed) {
        for (Role r : allowed) {
            if (role == r) {
                return;
            }
        }
        throw ApiException.forbidden("Bạn không có quyền thực hiện thao tác này");
    }
}
