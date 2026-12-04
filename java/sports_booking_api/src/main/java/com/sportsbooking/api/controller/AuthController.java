package com.sportsbooking.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sportsbooking.api.dto.LoginRequest;
import com.sportsbooking.api.dto.LoginResponse;
import com.sportsbooking.api.security.AuthInterceptor;
import com.sportsbooking.api.security.AuthUser;
import com.sportsbooking.api.service.AuthService;

import jakarta.validation.Valid;

/*
 * ============================================================================
 * AuthController: CÁC ENDPOINT ĐĂNG NHẬP / ĐĂNG XUẤT
 * ============================================================================
 * Tầng CONTROLLER (thay cho tầng view Swing bên bài tập lớn):
 *   - Nhận HTTP request, đổi JSON thành DTO, kiểm tra @Valid.
 *   - Gọi service. KHÔNG chứa nghiệp vụ, KHÔNG có SQL.
 *   - Trả kết quả; Spring tự đổi đối tượng thành JSON.
 *
 * @RestController = @Controller + @ResponseBody: giá trị trả về của mỗi hàm được ghi thẳng ra JSON.
 * @RequestMapping("/api/auth"): mọi đường dẫn trong lớp này bắt đầu bằng /api/auth.
 *
 *   POST /api/auth/login    → 200 + token          (không cần token)
 *   POST /api/auth/logout   → 204 (không có body)  (cần token)
 * ============================================================================
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * [BƯỚC 3] Đăng nhập.
     * @RequestBody: lấy JSON trong body đổi thành LoginRequest.
     * @Valid: kiểm tra các annotation @NotBlank trong LoginRequest; sai → 400, không vào hàm này.
     * [BƯỚC 7] Trả về LoginResponse → Spring đổi thành JSON, mã 200.
     */
    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /**
     * Đăng xuất. @RequestAttribute lấy AuthUser mà AuthInterceptor đã gắn vào request.
     * ResponseEntity.noContent(): trả mã 204 No Content (thành công, không có dữ liệu trả về).
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestAttribute(AuthInterceptor.CURRENT_USER) AuthUser me) {
        authService.logout(me);
        return ResponseEntity.noContent().build();
    }
}
