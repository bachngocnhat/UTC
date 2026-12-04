package com.sportsbooking.api.dto;

import com.sportsbooking.api.model.Theme;

import jakarta.validation.constraints.NotNull;

/*
 * Body của PUT /api/users/me/theme:   { "theme": "DARK" }
 * Gửi giá trị khác LIGHT / DARK thì Spring không đổi được sang enum
 * → GlobalExceptionHandler trả 400 "Dữ liệu gửi lên không đúng định dạng".
 */
public record ThemeRequest(
        @NotNull(message = "Vui lòng chọn giao diện LIGHT hoặc DARK") Theme theme
) {
}
