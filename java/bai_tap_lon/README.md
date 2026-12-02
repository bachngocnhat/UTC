# Bài tập lớn Công nghệ Java: Ứng dụng đặt lịch thể thao

Ứng dụng desktop: **Java 17 + Swing (FlatLaf, MigLayout) + JDBC + MySQL 8.4**, quản lý bằng Maven.

## Tài liệu
| # | Tài liệu | Nội dung |
|---|---|---|
| 01 | [Đặc tả yêu cầu](docs/01_dac_ta_yeu_cau.md) | Phạm vi, phân quyền, chức năng, quy tắc nghiệp vụ, vòng đời trạng thái |
| 02 | [Thiết kế CSDL](docs/02_thiet_ke_csdl.md) | Sơ đồ ERD, 17 bảng, khóa, ràng buộc, index, các xử lý quan trọng |
| 03 | [Thiết kế giao diện](docs/03_thiet_ke_giao_dien.md) | Bố cục, 31 màn hình, luồng màn hình, wireframe, quy ước giao diện |

## 1. Công cụ cần có

| Công cụ | Vai trò | Cài đặt |
|---|---|---|
| JDK 17 | Biên dịch, chạy Java | Đã có (Zulu 17) |
| Maven | Quản lý thư viện, build `.jar` (giống npm) | `brew install maven` |
| Docker Desktop | Chạy MySQL trong container | Đã có |
| MySQL 8.4 | Cơ sở dữ liệu | Chạy bằng `docker compose` (bên dưới) |
| DBeaver Community | Xem bảng, chạy SQL, vẽ sơ đồ ERD | `brew install --cask dbeaver-community` |
| IntelliJ IDEA | IDE viết code | Đã có |
| Git | Quản lý phiên bản | Đã có |

## 2. Khởi động cơ sở dữ liệu

```bash
docker compose up -d        # Bật MySQL (chạy nền)
docker compose ps           # Kiểm tra: STATUS phải là "healthy"
docker compose stop         # Tắt MySQL (dữ liệu vẫn giữ)
```

Thông tin kết nối (chỉ dùng trên máy cá nhân):

| Mục | Giá trị |
|---|---|
| Host / Port | `localhost` / `3306` |
| Database | `sports_booking` |
| User ứng dụng | `app` / `app123` |
| User quản trị | `root` / `root123` |

Các file `.sql` trong thư mục `database/` **tự chạy khi CSDL được tạo lần đầu**. Muốn xóa sạch và tạo lại từ các file `.sql` (mất toàn bộ dữ liệu):
```bash
docker compose down -v && docker compose up -d
```

> Mỗi file `.sql` có tiếng Việt phải có dòng `SET NAMES utf8mb4;` ở đầu, nếu không dữ liệu sẽ bị lỗi font.

| File | Nội dung |
|---|---|
| `database/01_schema.sql` | Tạo 17 bảng (xóa bảng cũ trước nếu có) |
| `database/02_seed.sql` | Dữ liệu mẫu; ngày lịch đặt tính theo ngày tạo CSDL |

Chạy lại bằng tay trong DBeaver: mở file → **Execute SQL Script** (Alt+X), chạy `01` rồi `02`.

### Tài khoản mẫu (mật khẩu đều là `abc123`)
| Tên đăng nhập | Vai trò | Ghi chú |
|---|---|---|
| `admin` | ADMIN | |
| `chusan_level` | OWNER | 2 cụm sân, có lịch chờ xác nhận và yêu cầu hủy đang chờ |
| `chusan_hoangmai` | OWNER | 1 cụm sân |
| `chusan_moi` | OWNER | Chờ ADMIN duyệt, chưa đăng nhập được |
| `nguoichoi1`, `nguoichoi2`, `nguoichoi3` | USER | Có lịch vãng lai, lịch cố định, lịch đã hủy, đã đánh giá |
| `nguoichoi_khoa` | USER | Bị khóa |

## 3. Chạy chương trình

```bash
mvn compile exec:java                           # Mở giao diện
mvn -q compile exec:java -Dexec.args="--check"  # Kiểm tra kết nối CSDL trong terminal
mvn package                                     # Build ra target/sports-booking.jar
java -jar target/sports-booking.jar             # Chạy file .jar
```

Trong IntelliJ: **File → Open →** chọn thư mục này (IntelliJ tự nhận Maven), rồi chạy class `com.sportsbooking.App`.

Đăng nhập thử bằng các tài khoản mẫu ở mục 2 (mật khẩu `abc123`). Mỗi vai trò có menu riêng; các màn hình chưa làm hiện chữ "đang được xây dựng".

**Luồng xử lý một thao tác** (ví dụ đăng nhập): `LoginFrame` (giao diện) → `BackgroundTask` (chạy nền) → `AuthService` (kiểm tra nghiệp vụ) → `UserDao` (SQL) → MySQL. Lỗi được ném lên dưới dạng `ServiceException` với thông báo tiếng Việt.

## 4. Kết nối DBeaver
**New Database Connection → MySQL**, nhập thông tin ở bảng trên.
Nếu báo lỗi *Public Key Retrieval is not allowed*: vào tab **Driver properties**, đặt `allowPublicKeyRetrieval = true`.

## 5. Cấu trúc project

```
bai_tap_lon/
├── docker-compose.yml        Cấu hình MySQL
├── database/                 Script SQL: tạo bảng, dữ liệu mẫu
├── pom.xml                   Khai báo thư viện (giống package.json)
└── src/main/
    ├── java/com/sportsbooking/
    │   ├── App.java                  Điểm khởi chạy (mở màn hình đăng nhập)
    │   ├── model/                    Lớp dữ liệu: User, Role, UserStatus, Theme
    │   ├── dao/                      Truy vấn SQL bằng JDBC: UserDao (không có SQL ở nơi khác)
    │   ├── service/                  Nghiệp vụ, phân quyền: AuthService, UserSession, ServiceException
    │   ├── view/                     Giao diện Swing: LoginFrame, MainFrame, ChangePasswordDialog, ThemeManager
    │   │   └── common/               Dùng chung: BackgroundTask (SwingWorker), Dialogs, UiStyles, PlaceholderPanel
    │   └── util/                     DatabaseConnection, Validator, Formatters
    └── resources/
        └── db.properties     Cấu hình kết nối CSDL
```

## 6. Quy ước
- Code, tên lớp, biến, bảng, cột: **tiếng Anh**. Giao diện hiển thị: tiếng Việt.
- Lớp `PascalCase`, biến/method `camelCase`, bảng/cột `snake_case`.
- Tiền: `DECIMAL(15,2)` trong MySQL, `BigDecimal` trong Java.
- Mọi câu SQL có tham số dùng `PreparedStatement`, đóng tài nguyên bằng `try-with-resources`.
