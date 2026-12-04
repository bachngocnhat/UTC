package com.sportsbooking.api.security;

import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import com.sportsbooking.api.exception.ApiException;
import com.sportsbooking.api.model.User;
import com.sportsbooking.api.model.UserStatus;
import com.sportsbooking.api.repository.UserRepository;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/*
 * ============================================================================
 * AuthInterceptor: "BẢO VỆ CỔNG": KIỂM TRA ĐĂNG NHẬP TRƯỚC KHI VÀO CONTROLLER
 * ============================================================================
 * HandlerInterceptor: Spring gọi preHandle() TRƯỚC mọi controller trong phạm vi đăng ký
 * (xem WebConfig: mọi /api/** trừ /api/auth/login).
 *
 * Client gửi token trong header:   Authorization: Bearer eyJhbGciOi...
 *
 * Các bước kiểm tra:
 *   1. Có header "Authorization: Bearer ..." không?            → không có: 401
 *   2. Token đúng chữ ký, còn hạn không? (JwtService.parse)     → sai: 401
 *   3. Token đã đăng xuất chưa? (TokenBlacklist)                → rồi: 401
 *   4. Tài khoản còn tồn tại và còn ACTIVE không? (đọc CSDL)    → bị khóa sau khi đăng nhập: 401
 *   5. Gắn AuthUser vào request để controller lấy ra dùng.
 * Ném ApiException ở đây cũng được GlobalExceptionHandler đổi thành JSON lỗi.
 *
 * So với Spring Security: Spring Security làm việc này bằng "filter chain", mạnh hơn
 * nhưng khó hiểu khi mới học. Interceptor tự viết giúp thấy rõ từng bước.
 * ============================================================================
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    /** Tên thuộc tính gắn vào request. Controller lấy ra bằng @RequestAttribute(CURRENT_USER). */
    public static final String CURRENT_USER = "currentUser";

    private final JwtService jwtService;
    private final TokenBlacklist blacklist;
    private final UserRepository userRepository;

    // Spring tự truyền 3 bean vào (constructor injection)
    public AuthInterceptor(JwtService jwtService, TokenBlacklist blacklist, UserRepository userRepository) {
        this.jwtService = jwtService;
        this.blacklist = blacklist;
        this.userRepository = userRepository;
    }

    /** [BƯỚC 2] Trả về true = cho đi tiếp vào controller. Lỗi thì ném ApiException. */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. Đọc header Authorization
        String header = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (header == null || !header.startsWith("Bearer ")) {
            throw ApiException.unauthorized("Bạn chưa đăng nhập");
        }
        String token = header.substring("Bearer ".length());   // Bỏ chữ "Bearer " ở đầu

        // 2. Kiểm tra chữ ký, hạn dùng
        AuthUser authUser = jwtService.parse(token);

        // 3. Token đã đăng xuất?
        if (blacklist.isRevoked(authUser.tokenId())) {
            throw ApiException.unauthorized("Phiên đăng nhập đã kết thúc, vui lòng đăng nhập lại");
        }

        // 4. Tài khoản bị xóa / khóa SAU khi đăng nhập thì chặn ngay (quan trọng với hệ thống tiền bạc)
        User user = userRepository.findById(authUser.id())
                .orElseThrow(() -> ApiException.unauthorized("Tài khoản không tồn tại"));
        if (user.status() != UserStatus.ACTIVE) {
            throw ApiException.unauthorized("Tài khoản không còn hoạt động");
        }

        // 5. Gắn vào request cho controller dùng
        request.setAttribute(CURRENT_USER, authUser);
        return true;
    }
}
