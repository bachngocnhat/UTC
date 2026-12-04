package com.sportsbooking.api.exception;

import org.springframework.http.HttpStatus;

/*
 * ============================================================================
 * ApiException: LỖI NGHIỆP VỤ KÈM MÃ HTTP (tương đương ServiceException bên bài tập lớn)
 * ============================================================================
 * Service ném lỗi này khi có gì sai. GlobalExceptionHandler bắt lại và trả về JSON:
 *     HTTP 401   {"status":401, "message":"Sai tên đăng nhập hoặc mật khẩu", ...}
 *
 * Khác bài tập lớn: kế thừa RuntimeException (unchecked) thay vì Exception (checked).
 *   → Không cần viết "throws ..." ở mọi hàm. Đây là cách làm phổ biến trong Spring,
 *     vì lỗi luôn được GlobalExceptionHandler bắt ở một chỗ duy nhất.
 *
 * Mã HTTP hay dùng:
 *   400 Bad Request   : dữ liệu gửi lên sai (thiếu ô, sai định dạng, mật khẩu yếu...)
 *   401 Unauthorized  : chưa đăng nhập, token sai / hết hạn, sai mật khẩu
 *   403 Forbidden     : đã biết là ai nhưng KHÔNG có quyền (sai vai trò, tài khoản bị khóa)
 *   404 Not Found     : không tìm thấy dữ liệu
 *   409 Conflict      : trùng dữ liệu (ví dụ tên đăng nhập đã tồn tại)
 * ============================================================================
 */
public class ApiException extends RuntimeException {

    private final HttpStatus status;   // Mã HTTP sẽ trả về

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }

    // Các hàm "tạo nhanh" để code service dễ đọc: throw ApiException.badRequest("...")
    public static ApiException badRequest(String message) {
        return new ApiException(HttpStatus.BAD_REQUEST, message);
    }

    public static ApiException unauthorized(String message) {
        return new ApiException(HttpStatus.UNAUTHORIZED, message);
    }

    public static ApiException forbidden(String message) {
        return new ApiException(HttpStatus.FORBIDDEN, message);
    }

    public static ApiException notFound(String message) {
        return new ApiException(HttpStatus.NOT_FOUND, message);
    }

    public static ApiException conflict(String message) {
        return new ApiException(HttpStatus.CONFLICT, message);
    }
}
