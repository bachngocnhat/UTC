package com.sportsbooking.api.service;

import java.util.regex.Pattern;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.sportsbooking.api.dto.ChangePasswordRequest;
import com.sportsbooking.api.dto.LoginRequest;
import com.sportsbooking.api.dto.LoginResponse;
import com.sportsbooking.api.dto.UserResponse;
import com.sportsbooking.api.exception.ApiException;
import com.sportsbooking.api.model.User;
import com.sportsbooking.api.repository.UserRepository;
import com.sportsbooking.api.security.AuthUser;
import com.sportsbooking.api.security.JwtService;
import com.sportsbooking.api.security.TokenBlacklist;

/*
 * ============================================================================
 * AuthService: NGHIỆP VỤ ĐĂNG NHẬP, ĐĂNG XUẤT, ĐỔI MẬT KHẨU
 * ============================================================================
 * Logic gần như GIỐNG HỆT AuthService bên bài tập lớn. Khác biệt:
 *   - Ném ApiException (kèm mã HTTP) thay cho ServiceException.
 *   - Đăng nhập trả về token thay vì lưu UserSession.
 *   - Biết "ai đang gọi" qua tham số AuthUser thay vì UserSession.getCurrentUser().
 *   - Không tự tạo đối tượng phụ thuộc (new UserDao()); Spring truyền vào qua constructor.
 *
 * Ai gọi?     AuthController, UserController.
 * Gọi tới?    UserRepository, PasswordEncoder, JwtService, TokenBlacklist.
 * Luồng đăng nhập: BƯỚC [4].
 * ============================================================================
 */
@Service
public class AuthService {

    // BR02: ít nhất 6 ký tự, có cả chữ và số
    private static final Pattern PASSWORD_RULE = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{6,}$");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final TokenBlacklist blacklist;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       JwtService jwtService, TokenBlacklist blacklist) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.blacklist = blacklist;
    }

    /**
     * [BƯỚC 4] F01: ĐĂNG NHẬP.
     * Ô rỗng đã được @Valid kiểm tra ở controller, nên ở đây chỉ còn kiểm tra nghiệp vụ.
     */
    public LoginResponse login(LoginRequest req) {
        // [BƯỚC 5] Tìm tài khoản. Không có → Optional rỗng.
        User user = userRepository.findByUsername(req.username().trim()).orElse(null);

        // Cùng một câu báo cho "không có tài khoản" và "sai mật khẩu", để không lộ tên đăng nhập nào có thật.
        // matches(mật khẩu gõ vào, chuỗi băm trong CSDL): băm lại rồi so sánh.
        if (user == null || !passwordEncoder.matches(req.password(), user.passwordHash())) {
            throw ApiException.unauthorized("Sai tên đăng nhập hoặc mật khẩu");
        }

        // BR03: chỉ ACTIVE được vào. Đúng mật khẩu nhưng không được phép → 403 (khác 401).
        String reason = user.statusReason() == null ? "" : ". Lý do: " + user.statusReason();
        switch (user.status()) {
            case PENDING -> throw ApiException.forbidden("Tài khoản chủ sân đang chờ quản trị viên duyệt");
            case REJECTED -> throw ApiException.forbidden("Tài khoản đã bị từ chối" + reason);
            case LOCKED -> throw ApiException.forbidden("Tài khoản đã bị khóa" + reason);
            case ACTIVE -> { /* hợp lệ */ }
        }

        // [BƯỚC 6] Tạo token, trả về cho controller
        JwtService.TokenResult token = jwtService.createToken(user);
        return new LoginResponse(token.token(), "Bearer", token.expiresInSeconds(), UserResponse.from(user));
    }

    /** F04: ĐĂNG XUẤT. Đưa token hiện tại vào danh sách đen; từ giờ token này bị từ chối. */
    public void logout(AuthUser me) {
        blacklist.revoke(me.tokenId(), me.tokenExpiresAt());
    }

    /** F05: ĐỔI MẬT KHẨU của người đang gọi API. Kiểm tra lần lượt, gặp lỗi đầu tiên thì dừng. */
    public void changePassword(AuthUser me, ChangePasswordRequest req) {
        User user = userRepository.findById(me.id())
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy tài khoản"));

        if (!passwordEncoder.matches(req.oldPassword(), user.passwordHash())) {
            throw ApiException.badRequest("Mật khẩu hiện tại không đúng");
        }
        if (!PASSWORD_RULE.matcher(req.newPassword()).matches()) {
            throw ApiException.badRequest("Mật khẩu mới phải có ít nhất 6 ký tự, gồm cả chữ và số");
        }
        if (!req.newPassword().equals(req.confirmPassword())) {
            throw ApiException.badRequest("Nhập lại mật khẩu mới không khớp");
        }
        if (req.newPassword().equals(req.oldPassword())) {
            throw ApiException.badRequest("Mật khẩu mới phải khác mật khẩu hiện tại");
        }

        userRepository.updatePasswordHash(me.id(), passwordEncoder.encode(req.newPassword()));
    }
}
