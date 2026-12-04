package com.sportsbooking.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

/*
 * ============================================================================
 * SportsBookingApiApplication: ĐIỂM KHỞI CHẠY (đọc file này đầu tiên)
 * ============================================================================
 * @SpringBootApplication làm 3 việc:
 *   1. Quét mọi lớp trong package com.sportsbooking.api (và các package con)
 *      có gắn @RestController, @Service, @Repository, @Component, @Configuration...
 *   2. TỰ TẠO đối tượng cho các lớp đó (gọi là "bean") và TỰ TRUYỀN chúng cho nhau
 *      qua constructor. Đây là Dependency Injection (DI): ta không tự viết "new AuthService()".
 *   3. Tự cấu hình theo thư viện có trong pom.xml: thấy MySQL driver + application.yml
 *      thì tạo sẵn kết nối CSDL và JdbcTemplate; thấy Spring Web thì bật server Tomcat ở cổng 8080.
 *
 * @ConfigurationPropertiesScan: tìm các lớp @ConfigurationProperties (ví dụ JwtProperties)
 * và đổ giá trị từ application.yml vào đó.
 *
 * LUỒNG XỬ LÝ MỘT REQUEST (ví dụ POST /api/auth/login):
 *   [1] Tomcat nhận HTTP request
 *   [2] AuthInterceptor          kiểm tra token (riêng /api/auth/login được bỏ qua)
 *   [3] AuthController           đọc JSON thành LoginRequest, kiểm tra @Valid
 *   [4] AuthService              nghiệp vụ: kiểm tra mật khẩu, trạng thái tài khoản
 *   [5] UserRepository           chạy SQL qua JdbcTemplate → MySQL
 *   [6] JwtService               tạo token
 *   [7] AuthController           trả LoginResponse → Spring đổi thành JSON
 *   Có lỗi ở bất kỳ bước nào → GlobalExceptionHandler đổi thành JSON lỗi + mã HTTP.
 * ============================================================================
 */
@SpringBootApplication
@ConfigurationPropertiesScan
public class SportsBookingApiApplication {

    public static void main(String[] args) {
        // Khởi động Spring: tạo các bean, kết nối CSDL, bật server ở cổng 8080
        SpringApplication.run(SportsBookingApiApplication.class, args);
    }
}
