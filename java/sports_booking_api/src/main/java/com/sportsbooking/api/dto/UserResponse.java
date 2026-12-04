package com.sportsbooking.api.dto;

import com.sportsbooking.api.model.Role;
import com.sportsbooking.api.model.Theme;
import com.sportsbooking.api.model.User;

/*
 * Thông tin tài khoản trả cho client. KHÔNG có passwordHash, statusReason.
 * Ví dụ JSON:
 * { "id": 2, "username": "chusan_level", "fullName": "Nguyễn Văn An", "phone": "0912000002",
 *   "email": "an.nguyen@gmail.com", "role": "OWNER", "roleName": "Chủ sân", "uiTheme": "LIGHT" }
 */
public record UserResponse(
        int id,
        String username,
        String fullName,
        String phone,
        String email,
        Role role,
        String roleName,
        Theme uiTheme
) {
    /** Đổi model User (nội bộ) thành UserResponse (trả ra ngoài). static: gọi bằng UserResponse.from(user). */
    public static UserResponse from(User u) {
        return new UserResponse(u.id(), u.username(), u.fullName(), u.phone(), u.email(),
                u.role(), u.role().getDisplayName(), u.uiTheme());
    }
}
