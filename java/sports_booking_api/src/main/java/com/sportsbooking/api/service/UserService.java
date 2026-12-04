package com.sportsbooking.api.service;

import org.springframework.stereotype.Service;

import com.sportsbooking.api.dto.UserResponse;
import com.sportsbooking.api.exception.ApiException;
import com.sportsbooking.api.model.Theme;
import com.sportsbooking.api.repository.UserRepository;
import com.sportsbooking.api.security.AuthUser;

/*
 * UserService: thông tin tài khoản của người đang đăng nhập.
 * Ai gọi?  UserController.   Gọi tới?  UserRepository.
 */
@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /** Lấy hồ sơ của chính mình (GET /api/users/me). */
    public UserResponse getMe(AuthUser me) {
        return userRepository.findById(me.id())
                .map(UserResponse::from)   // Có User → đổi thành UserResponse
                .orElseThrow(() -> ApiException.notFound("Không tìm thấy tài khoản"));
    }

    /** F09: lưu giao diện sáng / tối (PUT /api/users/me/theme). */
    public void updateTheme(AuthUser me, Theme theme) {
        userRepository.updateTheme(me.id(), theme);
    }
}
