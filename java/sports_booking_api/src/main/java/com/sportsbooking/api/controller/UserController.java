package com.sportsbooking.api.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.sportsbooking.api.dto.ChangePasswordRequest;
import com.sportsbooking.api.dto.ThemeRequest;
import com.sportsbooking.api.dto.UserResponse;
import com.sportsbooking.api.security.AuthInterceptor;
import com.sportsbooking.api.security.AuthUser;
import com.sportsbooking.api.service.AuthService;
import com.sportsbooking.api.service.UserService;

import jakarta.validation.Valid;

/*
 * ============================================================================
 * UserController: TÀI KHOẢN CỦA NGƯỜI ĐANG ĐĂNG NHẬP ("me" = chính mình)
 * ============================================================================
 *   GET /api/users/me            → 200 + thông tin tài khoản
 *   PUT /api/users/me/password   → 204  (đổi mật khẩu)
 *   PUT /api/users/me/theme      → 204  (lưu giao diện sáng / tối)
 * Tất cả đều cần token (AuthInterceptor đã kiểm tra trước khi vào đây).
 * Dùng "me" thay vì /api/users/{id}: người dùng chỉ sửa được tài khoản của CHÍNH MÌNH,
 * không thể đổi id trên đường dẫn để sửa tài khoản người khác.
 * ============================================================================
 */
@RestController
@RequestMapping("/api/users/me")
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    public UserController(UserService userService, AuthService authService) {
        this.userService = userService;
        this.authService = authService;
    }

    @GetMapping
    public UserResponse getMe(@RequestAttribute(AuthInterceptor.CURRENT_USER) AuthUser me) {
        return userService.getMe(me);
    }

    @PutMapping("/password")
    public ResponseEntity<Void> changePassword(@RequestAttribute(AuthInterceptor.CURRENT_USER) AuthUser me,
                                               @Valid @RequestBody ChangePasswordRequest request) {
        authService.changePassword(me, request);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/theme")
    public ResponseEntity<Void> updateTheme(@RequestAttribute(AuthInterceptor.CURRENT_USER) AuthUser me,
                                            @Valid @RequestBody ThemeRequest request) {
        userService.updateTheme(me, request.theme());
        return ResponseEntity.noContent().build();
    }
}
