package com.sportsbooking.api.exception;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import com.sportsbooking.api.dto.ErrorResponse;

import jakarta.servlet.http.HttpServletRequest;

/*
 * ============================================================================
 * GlobalExceptionHandler: BẮT MỌI LỖI, ĐỔI THÀNH JSON + MÃ HTTP
 * ============================================================================
 * @RestControllerAdvice: áp dụng cho MỌI controller. Lỗi ném ra ở controller, service,
 * repository hay interceptor đều chạy tới đây (tương đương BackgroundTask bắt
 * ServiceException rồi hiện hộp thoại, bên bài tập lớn).
 * Mỗi hàm @ExceptionHandler(LoạiLỗi.class) xử lý một loại lỗi.
 * ============================================================================
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Lỗi nghiệp vụ do ta tự ném: dùng mã HTTP và câu tiếng Việt có sẵn. */
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> handleApi(ApiException e, HttpServletRequest req) {
        return build(e.getStatus(), e.getMessage(), req, null);
    }

    /** @Valid thất bại: gom lỗi của từng ô vào fieldErrors. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidation(MethodArgumentNotValidException e, HttpServletRequest req) {
        Map<String, String> fields = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors()
                .forEach(f -> fields.putIfAbsent(f.getField(), f.getDefaultMessage()));
        return build(HttpStatus.BAD_REQUEST, "Dữ liệu không hợp lệ", req, fields);
    }

    /** JSON sai cú pháp, thiếu body, hoặc giá trị enum sai (ví dụ theme = "BLUE"). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleBadJson(HttpMessageNotReadableException e, HttpServletRequest req) {
        return build(HttpStatus.BAD_REQUEST, "Dữ liệu gửi lên không đúng định dạng", req, null);
    }

    /** Gọi sai phương thức, ví dụ GET vào đường dẫn chỉ nhận POST. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ErrorResponse> handleMethod(HttpRequestMethodNotSupportedException e, HttpServletRequest req) {
        return build(HttpStatus.METHOD_NOT_ALLOWED, "Phương thức " + e.getMethod() + " không được hỗ trợ", req, null);
    }

    /** Đường dẫn không tồn tại. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ErrorResponse> handleNotFound(NoResourceFoundException e, HttpServletRequest req) {
        return build(HttpStatus.NOT_FOUND, "Không tìm thấy đường dẫn", req, null);
    }

    /** Lỗi CSDL (MySQL tắt, sai câu SQL...): ghi log chi tiết, trả câu dễ hiểu. */
    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<ErrorResponse> handleDb(DataAccessException e, HttpServletRequest req) {
        log.error("Lỗi CSDL tại {}", req.getRequestURI(), e);
        return build(HttpStatus.SERVICE_UNAVAILABLE, "Không kết nối được cơ sở dữ liệu, vui lòng thử lại sau", req, null);
    }

    /** Mọi lỗi còn lại (lỗi lập trình): không lộ chi tiết kỹ thuật ra ngoài. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleOther(Exception e, HttpServletRequest req) {
        log.error("Lỗi không mong muốn tại {}", req.getRequestURI(), e);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "Đã xảy ra lỗi không mong muốn", req, null);
    }

    /** Tạo JSON lỗi theo định dạng chung ErrorResponse. */
    private ResponseEntity<ErrorResponse> build(HttpStatus status, String message, HttpServletRequest req,
                                                Map<String, String> fieldErrors) {
        ErrorResponse body = new ErrorResponse(Instant.now(), status.value(), status.getReasonPhrase(),
                message, req.getRequestURI(), fieldErrors);
        return ResponseEntity.status(status).body(body);
    }
}
