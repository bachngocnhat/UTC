package com.sportsbooking.api.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/*
 * @Configuration: lớp khai báo bean bằng tay.
 * @Bean: giá trị trả về của hàm được Spring giữ lại làm bean, rồi truyền cho ai cần (AuthService).
 *
 * BCryptPasswordEncoder đọc được chuỗi băm "$2a$10$..." mà bài tập lớn tạo bằng jBCrypt,
 * nên các tài khoản mẫu (mật khẩu abc123) đăng nhập được ngay.
 * Số 10 = độ khó, giống BCrypt.gensalt(10) bên bài tập lớn.
 */
@Configuration
public class PasswordConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
