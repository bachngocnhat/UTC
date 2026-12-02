# THIẾT KẾ CƠ SỞ DỮ LIỆU

**Hệ quản trị:** MySQL 8.4 · **Bảng mã:** `utf8mb4` · **Engine:** InnoDB · **Số bảng:** 17
Thiết kế dựa trên [Đặc tả yêu cầu](01_dac_ta_yeu_cau.md).

---

## 1. Quy ước
- Tên bảng, tên cột: tiếng Anh, `snake_case`, bảng ở dạng số nhiều (`users`, `courts`).
- Mỗi bảng có khóa chính `id INT AUTO_INCREMENT`. Khóa ngoại đặt tên `<bảng>_id`, ví dụ `venue_id`.
- Tiền: `DECIMAL(15,2)`. Ngày: `DATE`. Giờ: `TIME`. Thời điểm: `DATETIME`.
- Trạng thái và loại: `ENUM` viết hoa tiếng Anh, giao diện tự đổi sang tiếng Việt.
- **Không xóa hẳn** dữ liệu đã phát sinh, chỉ đổi `status` (BR11).

---

## 2. Ý tưởng chính: Lịch đặt → Buổi → Dòng chi tiết

Để lịch **vãng lai** và lịch **cố định** dùng chung một cách lưu, mỗi lần đặt chia làm 3 tầng:

| Tầng | Bảng | Vãng lai | Cố định (ví dụ T3, T5 trong 4 tuần) |
|---|---|---|---|
| **Lịch đặt** (một lần thanh toán) | `bookings` | 1 dòng | 1 dòng (cả gói) |
| **Buổi** (một ngày chơi) | `booking_sessions` | 1 buổi | 8 buổi |
| **Dòng chi tiết** (một sân, một khoảng giờ) | `booking_items` | 1 hoặc nhiều | mỗi buổi 1 hoặc nhiều |

- **Thanh toán** gắn với **lịch đặt** (trả một lần cho cả gói).
- **Trạng thái** (Chờ xác nhận, Đã xác nhận, Hoàn thành, Đã hủy...) gắn với **buổi**. Nhờ vậy hủy riêng một buổi cố định được, và mọi logic hủy, tự hoàn thành dùng chung cho cả hai loại.
- **Kiểm tra trùng lịch** chỉ cần xem `booking_items` (sân + giờ) của các buổi còn hiệu lực trong cùng ngày.

---

## 3. Sơ đồ quan hệ (ERD)

```mermaid
erDiagram
    users ||--o{ user_sports : "chơi môn"
    sports ||--o{ user_sports : ""
    users ||--o{ venues : "sở hữu"
    venues ||--o{ courts : "có"
    sports ||--o{ courts : "thuộc môn"
    venues ||--o{ price_rules : "bảng giá"
    sports ||--o{ price_rules : ""
    venues ||--o{ services : "bán"
    courts ||--o{ slot_locks : "bị khóa"

    venues ||--o{ bookings : "nhận"
    users |o--o{ bookings : "đặt"
    bookings ||--|{ booking_sessions : "gồm buổi"
    booking_sessions ||--|{ booking_items : "gồm dòng"
    courts ||--o{ booking_items : "được đặt"

    bookings ||--o{ cancel_requests : "xin hủy"
    cancel_requests ||--|{ cancel_request_sessions : "hủy buổi"
    booking_sessions ||--o{ cancel_request_sessions : ""
    bookings ||--o{ payment_transactions : "thu / hoàn"
    booking_sessions ||--o{ service_sales : "dùng dịch vụ"
    services ||--o{ service_sales : ""
    bookings ||--o| reviews : "được đánh giá"
    users ||--o{ notifications : "nhận"
```

Ký hiệu: `||--o{` một – nhiều · `||--|{` một – nhiều (bắt buộc ít nhất 1) · `|o--o{` không bắt buộc – nhiều · `||--o|` một – không hoặc một.

### Sơ đồ chi tiết cột chính

```mermaid
erDiagram
    users {
        int id PK
        varchar username UK
        char password_hash
        enum role
        enum status
    }
    venues {
        int id PK
        int owner_id FK
        time open_time
        time close_time
        tinyint slot_minutes
        enum cancel_policy
        boolean accept_recurring
        varchar bank_account_no
    }
    courts {
        int id PK
        int venue_id FK
        int sport_id FK
        varchar name
    }
    price_rules {
        int id PK
        int venue_id FK
        int sport_id FK
        enum day_group
        time start_time
        time end_time
        decimal walk_in_price
        decimal recurring_price
    }
    bookings {
        int id PK
        varchar code UK
        enum booking_type
        int venue_id FK
        int user_id FK
        decimal total_amount
        enum payment_status
    }
    booking_sessions {
        int id PK
        int booking_id FK
        date play_date
        enum status
        decimal amount
    }
    booking_items {
        int id PK
        int session_id FK
        int court_id FK
        time start_time
        time end_time
        decimal amount
    }
    users ||--o{ venues : ""
    venues ||--o{ courts : ""
    venues ||--o{ price_rules : ""
    venues ||--o{ bookings : ""
    users |o--o{ bookings : ""
    bookings ||--|{ booking_sessions : ""
    booking_sessions ||--|{ booking_items : ""
    courts ||--o{ booking_items : ""
```

---

## 4. Danh sách bảng

| # | Bảng | Ý nghĩa | Chức năng liên quan |
|---|---|---|---|
| 1 | `users` | Tài khoản (ADMIN, OWNER, USER) | F01–F06, A02, A03 |
| 2 | `sports` | Môn thể thao | A01 |
| 3 | `user_sports` | Môn người chơi đang chơi, kèm trình độ | F07 |
| 4 | `venues` | Cụm sân | O01, A04, U01, U02 |
| 5 | `courts` | Sân trong cụm | O02 |
| 6 | `price_rules` | Bảng giá | O03 |
| 7 | `services` | Dịch vụ (nước, thuê vợt...) | O04 |
| 8 | `slot_locks` | Khóa khung giờ | O07 |
| 9 | `bookings` | Lịch đặt / gói cố định | U03, U04, U08, O06, O08 |
| 10 | `booking_sessions` | Buổi chơi | O05, U05 |
| 11 | `booking_items` | Dòng chi tiết: sân + giờ + giá | O05, U03 |
| 12 | `cancel_requests` | Yêu cầu hủy | U06, O08a |
| 13 | `cancel_request_sessions` | Các buổi trong một yêu cầu hủy | U06, O08a |
| 14 | `payment_transactions` | Giao dịch thu / hoàn tiền | U04a, O08, O08b |
| 15 | `service_sales` | Phiếu bán dịch vụ | O10 |
| 16 | `reviews` | Đánh giá cụm sân | U07, O11 |
| 17 | `notifications` | Thông báo | F08 |

---

## 5. Chi tiết từng bảng

Ký hiệu: **PK** khóa chính · **FK** khóa ngoại · **UK** duy nhất · **NN** bắt buộc (NOT NULL). Cột không ghi NN là được để trống.

### 5.1. `users`: tài khoản
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| username | VARCHAR(30) | UK, NN | BR01 |
| password_hash | CHAR(60) | NN | Chuỗi băm BCrypt |
| full_name | VARCHAR(100) | NN | |
| phone | VARCHAR(10) | NN | |
| email | VARCHAR(100) | UK | |
| birth_year | SMALLINT | | |
| gender | ENUM('MALE','FEMALE','OTHER') | | |
| role | ENUM('ADMIN','OWNER','USER') | NN | |
| status | ENUM('PENDING','ACTIVE','REJECTED','LOCKED') | NN | Người chơi đăng ký: ACTIVE; chủ sân: PENDING |
| business_name | VARCHAR(150) | | Chỉ chủ sân |
| status_reason | VARCHAR(255) | | Lý do từ chối / khóa |
| ui_theme | ENUM('LIGHT','DARK') | NN, mặc định LIGHT | F09 |
| created_at, updated_at | DATETIME | NN | |

### 5.2. `sports`: môn thể thao
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| name | VARCHAR(50) | UK, NN | |
| description | VARCHAR(255) | | |
| status | ENUM('ACTIVE','INACTIVE') | NN | |

### 5.3. `user_sports`: môn và trình độ của người chơi
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| user_id | INT | PK, FK → users | Khóa chính gồm 2 cột |
| sport_id | INT | PK, FK → sports | |
| level | ENUM('BEGINNER','INTERMEDIATE','ADVANCED','EXPERT') | NN | Mới chơi / Trung bình / Khá / Giỏi |

### 5.4. `venues`: cụm sân
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| owner_id | INT | FK → users, NN | Chủ sân |
| name | VARCHAR(150) | NN | |
| address | VARCHAR(255) | NN | |
| district, province | VARCHAR(100) | NN | Quận/huyện, tỉnh/thành |
| phone | VARCHAR(10) | NN | |
| open_time, close_time | TIME | NN | CHECK open < close (BR06) |
| slot_minutes | TINYINT | NN, CHECK IN (30, 60) | Độ dài khung giờ |
| cancel_policy | ENUM('NO_CANCEL','BEFORE_HOURS') | NN | BR21b |
| cancel_before_hours | TINYINT | | 1–72, chỉ dùng khi BEFORE_HOURS |
| accept_recurring | BOOLEAN | NN, mặc định FALSE | Nhận đặt lịch cố định (BR28) |
| bank_name | VARCHAR(100) | | Thông tin nhận tiền |
| bank_account_no | VARCHAR(20) | | |
| bank_account_holder | VARCHAR(100) | | |
| terms | TEXT | | Điều khoản, quy định |
| status | ENUM('ACTIVE','INACTIVE','LOCKED') | NN | |
| lock_reason | VARCHAR(255) | | ADMIN khóa |
| created_at, updated_at | DATETIME | NN | |

### 5.5. `courts`: sân
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| venue_id | INT | FK → venues, NN | |
| sport_id | INT | FK → sports, NN | |
| name | VARCHAR(50) | NN | UK (venue_id, name), BR08 |
| status | ENUM('ACTIVE','MAINTENANCE','INACTIVE') | NN | |

### 5.6. `price_rules`: bảng giá
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| venue_id | INT | FK → venues, NN | |
| sport_id | INT | FK → sports, NN | |
| day_group | ENUM('WEEKDAY','WEEKEND') | NN | T2–T6 / T7–CN |
| start_time, end_time | TIME | NN | CHECK start < end |
| walk_in_price | DECIMAL(15,2) | NN, CHECK > 0 | Giá vãng lai, VNĐ/giờ |
| recurring_price | DECIMAL(15,2) | NN, CHECK > 0 | Giá cố định, CHECK ≤ walk_in_price |

Quy tắc "không chồng nhau, phủ kín giờ mở cửa" (BR09) kiểm tra ở tầng service.

### 5.7. `services`: dịch vụ
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| venue_id | INT | FK → venues, NN | |
| name | VARCHAR(100) | NN | UK (venue_id, name) |
| unit | VARCHAR(20) | NN | chai, lon, giờ... |
| price | DECIMAL(15,2) | NN, CHECK > 0 | |
| stock_quantity | INT | NN, CHECK ≥ 0 | |
| status | ENUM('ACTIVE','INACTIVE') | NN | |

### 5.8. `slot_locks`: khóa khung giờ
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| court_id | INT | FK → courts, NN | |
| lock_date | DATE | NN | |
| start_time, end_time | TIME | NN | CHECK start < end |
| reason | VARCHAR(255) | NN | |
| created_by | INT | FK → users, NN | |
| created_at | DATETIME | NN | |

Mở khóa = xóa dòng (khóa khung giờ không phải dữ liệu doanh thu).

### 5.9. `bookings`: lịch đặt (một lần thanh toán)
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| code | VARCHAR(10) | UK, NN | Mã đặt sân = nội dung chuyển khoản, ví dụ `SB7K2Q9M` |
| booking_type | ENUM('WALK_IN','RECURRING') | NN | Vãng lai / Cố định |
| venue_id | INT | FK → venues, NN | |
| user_id | INT | FK → users | Để trống khi chủ sân đặt hộ khách không có tài khoản |
| customer_name | VARCHAR(100) | NN | |
| customer_phone | VARCHAR(10) | NN | |
| note | VARCHAR(500) | | Ghi chú cho chủ sân |
| repeat_days | SET('MON','TUE','WED','THU','FRI','SAT','SUN') | | Chỉ lịch cố định |
| repeat_weeks | TINYINT | | Chỉ lịch cố định, 4–12 |
| total_amount | DECIMAL(15,2) | NN | Tổng tiền phải trả trước |
| payment_status | ENUM('REPORTED','PAID','PARTIALLY_REFUNDED','REFUNDED') | NN | BR24a |
| cancel_policy | ENUM('NO_CANCEL','BEFORE_HOURS') | NN | **Lưu lại** chính sách lúc đặt (BR21e) |
| cancel_before_hours | TINYINT | | Lưu lại lúc đặt |
| created_by | INT | FK → users, NN | Người chơi hoặc chủ sân đặt hộ |
| created_at | DATETIME | NN | |
| confirmed_by | INT | FK → users | Chủ sân xác nhận đã nhận tiền |
| confirmed_at | DATETIME | | |

### 5.10. `booking_sessions`: buổi chơi
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| booking_id | INT | FK → bookings, NN | |
| play_date | DATE | NN | |
| status | ENUM('PENDING','CONFIRMED','CANCEL_REQUESTED','COMPLETED','REJECTED','CANCELLED') | NN | Vòng đời ở mục 6.3 đặc tả |
| amount | DECIMAL(15,2) | NN | Tiền sân của buổi = tổng các dòng chi tiết |
| refunded_amount | DECIMAL(15,2) | NN, mặc định 0 | Số đã hoàn cho buổi này |
| status_reason | VARCHAR(255) | | Lý do từ chối / hủy |
| cancelled_by | INT | FK → users | |
| cancelled_at | DATETIME | | |

### 5.11. `booking_items`: dòng chi tiết
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| session_id | INT | FK → booking_sessions, NN | |
| court_id | INT | FK → courts, NN | |
| start_time, end_time | TIME | NN | CHECK start < end |
| amount | DECIMAL(15,2) | NN | Giá **lưu cố định** lúc đặt (BR17) |

### 5.12. `cancel_requests`: yêu cầu hủy
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| booking_id | INT | FK → bookings, NN | |
| reason | VARCHAR(255) | NN | |
| status | ENUM('PENDING','APPROVED','REJECTED','EXPIRED') | NN | EXPIRED: chủ sân không xử lý trước giờ chơi (BR21d) |
| reject_reason | VARCHAR(255) | | |
| refund_amount | DECIMAL(15,2) | | Chủ sân nhập khi đồng ý |
| requested_at | DATETIME | NN | |
| handled_by | INT | FK → users | |
| handled_at | DATETIME | | |

### 5.13. `cancel_request_sessions`: buổi được xin hủy
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| cancel_request_id | INT | PK, FK → cancel_requests | |
| session_id | INT | PK, FK → booking_sessions | |

Lịch vãng lai: 1 dòng. Cố định "hủy tất cả buổi còn lại": nhiều dòng. Số lần đã gửi của một buổi (tối đa 2, BR21c) = số dòng của buổi đó trong bảng này.

### 5.14. `payment_transactions`: giao dịch thu / hoàn
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| booking_id | INT | FK → bookings, NN | |
| type | ENUM('PAYMENT','REFUND') | NN | Thu / Hoàn |
| amount | DECIMAL(15,2) | NN, CHECK > 0 | |
| method | ENUM('CASH','BANK_TRANSFER') | NN | |
| cancel_request_id | INT | FK → cancel_requests | Hoàn tiền theo yêu cầu hủy nào |
| note | VARCHAR(255) | | |
| recorded_by | INT | FK → users, NN | |
| recorded_at | DATETIME | NN | |

### 5.15. `service_sales`: bán dịch vụ
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| session_id | INT | FK → booking_sessions, NN | Bán cho buổi nào |
| service_id | INT | FK → services, NN | |
| quantity | INT | NN, CHECK > 0 | |
| unit_price | DECIMAL(15,2) | NN | Lưu giá lúc bán |
| amount | DECIMAL(15,2) | NN | = quantity × unit_price |
| method | ENUM('CASH','BANK_TRANSFER') | NN | Thu tiền ngay |
| status | ENUM('ACTIVE','VOIDED') | NN | VOIDED: hủy phiếu bán nhầm (BR23) |
| sold_by | INT | FK → users, NN | |
| sold_at | DATETIME | NN | |

### 5.16. `reviews`: đánh giá
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| booking_id | INT | FK → bookings, **UK**, NN | Mỗi lịch đặt / gói đánh giá 1 lần |
| venue_id | INT | FK → venues, NN | Lưu sẵn để tính điểm trung bình nhanh |
| user_id | INT | FK → users, NN | |
| rating | TINYINT | NN, CHECK 1–5 | |
| comment | VARCHAR(500) | | |
| created_at | DATETIME | NN | |

### 5.17. `notifications`: thông báo
| Cột | Kiểu | Ràng buộc | Ghi chú |
|---|---|---|---|
| id | INT | PK | |
| user_id | INT | FK → users, NN | Người nhận |
| title | VARCHAR(150) | NN | |
| content | VARCHAR(500) | NN | |
| booking_id | INT | FK → bookings | Bấm vào thì mở lịch đặt |
| is_read | BOOLEAN | NN, mặc định FALSE | |
| created_at | DATETIME | NN | |

---

## 6. Index

| Bảng | Index | Dùng cho |
|---|---|---|
| `booking_sessions` | (play_date, status) | Lưới sân theo ngày, tự hủy / tự hoàn thành |
| `booking_sessions` | (booking_id) | Lấy các buổi của một lịch |
| `booking_items` | (court_id, session_id) | Kiểm tra trùng lịch |
| `slot_locks` | (court_id, lock_date) | Kiểm tra trùng với khóa khung giờ |
| `bookings` | (venue_id, created_at), (user_id) | Danh sách lịch của chủ sân, của người chơi |
| `bookings` | (customer_phone) | Tìm theo SĐT |
| `venues` | (province, district, status) | Tìm cụm sân |
| `price_rules` | (venue_id, sport_id, day_group) | Tính giá |
| `notifications` | (user_id, is_read) | Đếm thông báo chưa đọc |

Các cột UK và FK đã được MySQL tự tạo index.

---

## 7. Các xử lý quan trọng

### 7.1. Kiểm tra trùng lịch (BR12)
Hai khoảng giờ **chồng nhau** khi `start_mới < end_cũ AND end_mới > start_cũ`.

```sql
SELECT COUNT(*) FROM booking_items i
JOIN booking_sessions s ON s.id = i.session_id
WHERE i.court_id = ? AND s.play_date = ?
  AND s.status IN ('PENDING','CONFIRMED','CANCEL_REQUESTED')
  AND i.start_time < ? AND i.end_time > ?;
-- Làm tương tự với slot_locks. Kết quả > 0 là trùng.
```

### 7.2. Lưu lịch đặt trong một transaction
Khi người chơi bấm "Tôi đã chuyển tiền":
1. `BEGIN`
2. `SELECT ... FROM courts WHERE id IN (...) FOR UPDATE`: khóa các sân liên quan, để người khác đặt cùng sân phải chờ.
3. Kiểm tra trùng (7.1) cho từng dòng chi tiết. Có trùng thì `ROLLBACK` và báo lỗi.
4. `INSERT` vào `bookings` → `booking_sessions` → `booking_items`.
5. `INSERT` thông báo cho chủ sân.
6. `COMMIT`

### 7.3. Chủ sân xác nhận đã nhận tiền
Trong một transaction: thêm `payment_transactions` (PAYMENT) → `bookings.payment_status = 'PAID'` → mọi buổi `PENDING` thành `CONFIRMED` → thông báo cho người chơi.

### 7.4. Đồng ý yêu cầu hủy
Trong một transaction: `cancel_requests.status = 'APPROVED'` → các buổi trong yêu cầu thành `CANCELLED` → chia `refund_amount` cho các buổi theo tỉ lệ tiền từng buổi, ghi vào `refunded_amount` → thêm `payment_transactions` (REFUND) → cập nhật `payment_status` → thông báo.

### 7.5. Doanh thu theo ngày chơi (BR25)
```
Doanh thu ngày D = Σ (amount − refunded_amount) của các buổi ngày D
                   có status CONFIRMED / CANCEL_REQUESTED / COMPLETED / CANCELLED
                   và lịch đặt đã thanh toán
                 + Σ amount phiếu bán dịch vụ ACTIVE của các buổi ngày D
```
Buổi đã hủy mà hoàn đủ thì `amount − refunded_amount = 0`, nên tự nhiên không được tính.

### 7.6. Cập nhật theo thời gian (giả định 7 trong đặc tả)
Mỗi khi tải lưới hoặc danh sách lịch, chạy các câu `UPDATE`:
- Buổi `PENDING` đã tới giờ bắt đầu → `CANCELLED` (BR19, BR32).
- Buổi `CONFIRMED` đã qua giờ kết thúc → `COMPLETED` (BR19a).
- Yêu cầu hủy `PENDING` đã tới giờ chơi → `EXPIRED`, buổi trở lại `CONFIRMED` (BR21d).

---

## 8. Ràng buộc nào kiểm tra ở đâu

| Kiểm tra bằng CSDL | Kiểm tra ở tầng service (Java) |
|---|---|
| Khóa chính, khóa ngoại, UK | Trùng lịch (cần so khoảng giờ) |
| NOT NULL, giá trị ENUM | Bảng giá không chồng nhau, phủ kín (BR09) |
| CHECK: giá > 0, giá cố định ≤ giá vãng lai, giờ bắt đầu < kết thúc, điểm 1–5, tồn kho ≥ 0 | Hạn hủy, số lần gửi yêu cầu hủy |
| | Phân quyền: chủ sân chỉ sửa cụm sân của mình |
