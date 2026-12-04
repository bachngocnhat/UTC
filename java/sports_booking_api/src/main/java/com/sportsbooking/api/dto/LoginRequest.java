package com.sportsbooking.api.dto;

import jakarta.validation.constraints.NotBlank;

/*
 * DTO (Data Transfer Object) = hình dạng JSON client GỬI LÊN hoặc NHẬN VỀ.
 * Tách riêng khỏi model để: không lộ dữ liệu nội bộ (passwordHash), và đổi CSDL không làm đổi API.
 *
 * Body của POST /api/auth/login:  { "username": "admin", "password": "abc123" }
 * Spring (Jackson) tự đổi JSON thành record này.
 *
 * @NotBlank: không được null, rỗng hay chỉ có khoảng trắng.
 * Controller gắn @Valid thì Spring kiểm tra trước khi gọi service; sai thì trả 400 kèm "fieldErrors".
 */
public record LoginRequest(
        @NotBlank(message = "Vui lòng nhập tên đăng nhập") String username,
        @NotBlank(message = "Vui lòng nhập mật khẩu") String password
) {
}
