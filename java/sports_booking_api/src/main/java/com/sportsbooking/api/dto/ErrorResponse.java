package com.sportsbooking.api.dto;

import java.time.Instant;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

/*
 * Định dạng JSON chung cho MỌI lỗi, để app phía client chỉ cần xử lý một kiểu:
 * {
 *   "timestamp": "2026-12-03T08:00:00Z",
 *   "status": 400,
 *   "error": "Bad Request",
 *   "message": "Dữ liệu không hợp lệ",
 *   "path": "/api/auth/login",
 *   "fieldErrors": { "username": "Vui lòng nhập tên đăng nhập" }   ← chỉ có khi lỗi từng ô
 * }
 * @JsonInclude(NON_NULL): bỏ hẳn trường có giá trị null khỏi JSON (fieldErrors thường là null).
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponse(
        Instant timestamp,
        int status,
        String error,
        String message,
        String path,
        Map<String, String> fieldErrors
) {
}
