package com.sportsbooking.api.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * Body của PUT /api/users/me/password:
 * { "oldPassword": "abc123", "newPassword": "xyz789", "confirmPassword": "xyz789" }
 *
 * DTO chỉ kiểm tra "có nhập hay chưa". Các quy tắc nghiệp vụ (mật khẩu cũ đúng không,
 * mật khẩu mới đủ mạnh không - BR02, nhập lại có khớp không) nằm ở AuthService.
 */
public record ChangePasswordRequest(
        @NotBlank(message = "Vui lòng nhập mật khẩu hiện tại") String oldPassword,
        @NotBlank(message = "Vui lòng nhập mật khẩu mới") String newPassword,
        @NotBlank(message = "Vui lòng nhập lại mật khẩu mới") String confirmPassword
) {
}
