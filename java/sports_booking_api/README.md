# Sports Booking API (Spring Boot + REST)

REST API cho ứng dụng đặt lịch thể thao: **Java 17 · Spring Boot 4.2 · Spring Web MVC · JdbcTemplate · MySQL 8.4 · JWT**.
Dùng chung CSDL MySQL với project [bai_tap_lon](../bai_tap_lon).

## 1. Chạy

```bash
# 1. Bật MySQL (dùng chung với bài tập lớn)
cd ../bai_tap_lon && docker compose up -d && cd ../sports_booking_api

# 2. Chạy API ở http://localhost:8080
mvn spring-boot:run
```

Trong IntelliJ: mở thư mục này, chạy class `SportsBookingApiApplication`.
Tài khoản mẫu: `admin`, `chusan_level`, `nguoichoi1`... mật khẩu `abc123`.

## 2. Danh sách API

| Phương thức | Đường dẫn | Cần token | Thành công | Việc |
|---|---|:---:|---|---|
| POST | `/api/auth/login` | | 200 + token | Đăng nhập |
| POST | `/api/auth/logout` | ✔ | 204 | Đăng xuất (token hết hiệu lực) |
| GET | `/api/users/me` | ✔ | 200 | Thông tin tài khoản đang đăng nhập |
| PUT | `/api/users/me/password` | ✔ | 204 | Đổi mật khẩu |
| PUT | `/api/users/me/theme` | ✔ | 204 | Lưu giao diện sáng / tối |

Gửi token trong header: `Authorization: Bearer <accessToken>`

### Mã lỗi
| Mã | Khi nào |
|---|---|
| 400 | Thiếu ô, sai định dạng JSON, mật khẩu yếu, mật khẩu cũ sai |
| 401 | Chưa đăng nhập, token sai / hết hạn / đã đăng xuất, sai mật khẩu khi đăng nhập |
| 403 | Đúng mật khẩu nhưng tài khoản chờ duyệt / bị khóa; hoặc sai vai trò |
| 404 / 405 | Sai đường dẫn / sai phương thức |
| 503 | Không kết nối được MySQL |

Mọi lỗi có chung dạng JSON:
```json
{ "timestamp": "...", "status": 400, "error": "Bad Request",
  "message": "Dữ liệu không hợp lệ", "path": "/api/auth/login",
  "fieldErrors": { "username": "Vui lòng nhập tên đăng nhập" } }
```

## 3. Gọi thử bằng curl

```bash
# Đăng nhập, lấy token
curl -X POST localhost:8080/api/auth/login -H 'Content-Type: application/json' \
     -d '{"username":"chusan_level","password":"abc123"}'

# Dán token vào biến
TOKEN=eyJhbGciOi...

curl localhost:8080/api/users/me -H "Authorization: Bearer $TOKEN"

curl -X PUT localhost:8080/api/users/me/theme -H "Authorization: Bearer $TOKEN" \
     -H 'Content-Type: application/json' -d '{"theme":"DARK"}'

curl -X POST localhost:8080/api/auth/logout -H "Authorization: Bearer $TOKEN"
```

Hoặc dùng Postman / Bruno / file [requests.http](requests.http) (mở trong IntelliJ hoặc VS Code có extension REST Client).

## 4. Cấu trúc và thứ tự đọc code

Đọc theo thứ tự một request đi qua (số `[n]` khớp với sơ đồ luồng trong `SportsBookingApiApplication.java`):

| # | File | Vai trò |
|---|---|---|
| 1 | `SportsBookingApiApplication.java` | Khởi động, có sơ đồ luồng |
| 2 | `resources/application.yml` | Cấu hình CSDL, JWT |
| 3 | `config/WebConfig.java` | Đường dẫn nào phải kiểm tra token |
| 4 | `security/AuthInterceptor.java` | [2] Kiểm tra token trước khi vào controller |
| 5 | `controller/AuthController.java` | [3] Nhận request, `@Valid`, gọi service |
| 6 | `dto/LoginRequest.java`, `LoginResponse.java`, `UserResponse.java` | Hình dạng JSON vào / ra |
| 7 | `service/AuthService.java` | [4] **Nghiệp vụ**, file quan trọng nhất |
| 8 | `repository/UserRepository.java` | [5] SQL bằng JdbcTemplate |
| 9 | `model/User.java` | Dữ liệu một dòng trong bảng `users` |
| 10 | `security/JwtService.java`, `TokenBlacklist.java`, `AuthUser.java` | [6] Tạo / kiểm tra token, đăng xuất |
| 11 | `exception/ApiException.java`, `GlobalExceptionHandler.java` | Đổi lỗi thành JSON + mã HTTP |
| 12 | `controller/UserController.java`, `service/UserService.java` | Ôn tập: me, đổi mật khẩu, giao diện |

## 5. So với bài tập lớn (Swing)

| Bài tập lớn (desktop) | API này |
|---|---|
| `view/` Swing | `controller/` + `dto/` |
| `service/` | `service/` (logic gần như giữ nguyên) |
| `dao/` JDBC thuần, `try-with-resources` | `repository/` JdbcTemplate (tự đóng tài nguyên) |
| `ServiceException` (checked) | `ApiException` (unchecked, kèm mã HTTP) |
| `BackgroundTask` bắt lỗi, hiện hộp thoại | `GlobalExceptionHandler` trả JSON lỗi |
| `UserSession` (biến static, 1 người) | JWT token + `AuthUser` (nhiều người cùng lúc) |
| `new AuthService()` tự tạo | Spring tự tạo và truyền vào (Dependency Injection) |

## 6. Giới hạn (để học tiếp)
Lộ trình học theo playlist YouTube, bài nào áp dụng vào đâu: [docs/lo_trinh_khoa_hoc.md](docs/lo_trinh_khoa_hoc.md)

- Danh sách token đã đăng xuất nằm trong RAM, tắt server là mất. Dự án thật dùng Redis.
- Tự viết interceptor thay cho **Spring Security**: dễ hiểu hơn. Bước tiếp theo nên học Spring Security.
- Chưa có test tự động (JUnit + MockMvc).
