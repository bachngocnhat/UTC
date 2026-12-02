-- =============================================================
-- Lược đồ CSDL: ứng dụng đặt lịch thể thao (17 bảng)
-- Thiết kế chi tiết: docs/02_thiet_ke_csdl.md
-- Tự chạy khi container MySQL được tạo lần đầu.
-- Chạy lại bằng tay (DBeaver) sẽ XÓA SẠCH dữ liệu cũ.
-- =============================================================

-- Bắt buộc: đọc file theo UTF-8, nếu không tiếng Việt sẽ bị lỗi font
SET NAMES utf8mb4;

USE sports_booking;

-- Xóa bảng cũ (bảng con trước, bảng cha sau)
DROP TABLE IF EXISTS setup_check;
DROP TABLE IF EXISTS notifications;
DROP TABLE IF EXISTS reviews;
DROP TABLE IF EXISTS service_sales;
DROP TABLE IF EXISTS payment_transactions;
DROP TABLE IF EXISTS cancel_request_sessions;
DROP TABLE IF EXISTS cancel_requests;
DROP TABLE IF EXISTS booking_items;
DROP TABLE IF EXISTS booking_sessions;
DROP TABLE IF EXISTS bookings;
DROP TABLE IF EXISTS slot_locks;
DROP TABLE IF EXISTS services;
DROP TABLE IF EXISTS price_rules;
DROP TABLE IF EXISTS courts;
DROP TABLE IF EXISTS venues;
DROP TABLE IF EXISTS user_sports;
DROP TABLE IF EXISTS sports;
DROP TABLE IF EXISTS users;

-- -------------------------------------------------------------
-- 1. Tài khoản
-- -------------------------------------------------------------
CREATE TABLE users (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    username       VARCHAR(30)  NOT NULL,
    password_hash  CHAR(60)     NOT NULL,                 -- BCrypt
    full_name      VARCHAR(100) NOT NULL,
    phone          VARCHAR(10)  NOT NULL,
    email          VARCHAR(100) NULL,
    birth_year     SMALLINT     NULL,
    gender         ENUM('MALE','FEMALE','OTHER') NULL,
    role           ENUM('ADMIN','OWNER','USER') NOT NULL,
    status         ENUM('PENDING','ACTIVE','REJECTED','LOCKED') NOT NULL DEFAULT 'ACTIVE',
    business_name  VARCHAR(150) NULL,                     -- chỉ chủ sân
    status_reason  VARCHAR(255) NULL,                     -- lý do từ chối / khóa
    ui_theme       ENUM('LIGHT','DARK') NOT NULL DEFAULT 'LIGHT',
    created_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email    UNIQUE (email)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 2. Môn thể thao
-- -------------------------------------------------------------
CREATE TABLE sports (
    id           INT AUTO_INCREMENT PRIMARY KEY,
    name         VARCHAR(50)  NOT NULL,
    description  VARCHAR(255) NULL,
    status       ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_sports_name UNIQUE (name)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 3. Môn và trình độ của người chơi
-- -------------------------------------------------------------
CREATE TABLE user_sports (
    user_id   INT NOT NULL,
    sport_id  INT NOT NULL,
    level     ENUM('BEGINNER','INTERMEDIATE','ADVANCED','EXPERT') NOT NULL,
    PRIMARY KEY (user_id, sport_id),
    CONSTRAINT fk_user_sports_user  FOREIGN KEY (user_id)  REFERENCES users (id),
    CONSTRAINT fk_user_sports_sport FOREIGN KEY (sport_id) REFERENCES sports (id)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 4. Cụm sân
-- -------------------------------------------------------------
CREATE TABLE venues (
    id                   INT AUTO_INCREMENT PRIMARY KEY,
    owner_id             INT          NOT NULL,
    name                 VARCHAR(150) NOT NULL,
    address              VARCHAR(255) NOT NULL,
    district             VARCHAR(100) NOT NULL,
    province             VARCHAR(100) NOT NULL,
    phone                VARCHAR(10)  NOT NULL,
    open_time            TIME         NOT NULL,
    close_time           TIME         NOT NULL,
    slot_minutes         TINYINT      NOT NULL DEFAULT 60,
    cancel_policy        ENUM('NO_CANCEL','BEFORE_HOURS') NOT NULL DEFAULT 'BEFORE_HOURS',
    cancel_before_hours  TINYINT      NULL DEFAULT 24,
    accept_recurring     BOOLEAN      NOT NULL DEFAULT FALSE,
    bank_name            VARCHAR(100) NULL,
    bank_account_no      VARCHAR(20)  NULL,
    bank_account_holder  VARCHAR(100) NULL,
    terms                TEXT         NULL,
    status               ENUM('ACTIVE','INACTIVE','LOCKED') NOT NULL DEFAULT 'ACTIVE',
    lock_reason          VARCHAR(255) NULL,
    created_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_venues_owner FOREIGN KEY (owner_id) REFERENCES users (id),
    CONSTRAINT ck_venues_time  CHECK (open_time < close_time),
    CONSTRAINT ck_venues_slot  CHECK (slot_minutes IN (30, 60)),
    CONSTRAINT ck_venues_cancel_hours CHECK (cancel_before_hours IS NULL OR cancel_before_hours BETWEEN 1 AND 72),
    INDEX idx_venues_search (province, district, status)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 5. Sân
-- -------------------------------------------------------------
CREATE TABLE courts (
    id        INT AUTO_INCREMENT PRIMARY KEY,
    venue_id  INT         NOT NULL,
    sport_id  INT         NOT NULL,
    name      VARCHAR(50) NOT NULL,
    status    ENUM('ACTIVE','MAINTENANCE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_courts_venue_name UNIQUE (venue_id, name),
    CONSTRAINT fk_courts_venue FOREIGN KEY (venue_id) REFERENCES venues (id),
    CONSTRAINT fk_courts_sport FOREIGN KEY (sport_id) REFERENCES sports (id)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 6. Bảng giá (VNĐ/giờ)
-- -------------------------------------------------------------
CREATE TABLE price_rules (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    venue_id         INT  NOT NULL,
    sport_id         INT  NOT NULL,
    day_group        ENUM('WEEKDAY','WEEKEND') NOT NULL,   -- T2–T6 / T7–CN
    start_time       TIME NOT NULL,
    end_time         TIME NOT NULL,
    walk_in_price    DECIMAL(15,2) NOT NULL,               -- giá vãng lai
    recurring_price  DECIMAL(15,2) NOT NULL,               -- giá cố định
    CONSTRAINT fk_price_rules_venue FOREIGN KEY (venue_id) REFERENCES venues (id),
    CONSTRAINT fk_price_rules_sport FOREIGN KEY (sport_id) REFERENCES sports (id),
    CONSTRAINT ck_price_rules_time  CHECK (start_time < end_time),
    CONSTRAINT ck_price_rules_price CHECK (walk_in_price > 0 AND recurring_price > 0
                                           AND recurring_price <= walk_in_price),
    INDEX idx_price_rules_lookup (venue_id, sport_id, day_group)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 7. Dịch vụ
-- -------------------------------------------------------------
CREATE TABLE services (
    id              INT AUTO_INCREMENT PRIMARY KEY,
    venue_id        INT           NOT NULL,
    name            VARCHAR(100)  NOT NULL,
    unit            VARCHAR(20)   NOT NULL,
    price           DECIMAL(15,2) NOT NULL,
    stock_quantity  INT           NOT NULL DEFAULT 0,
    status          ENUM('ACTIVE','INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    CONSTRAINT uk_services_venue_name UNIQUE (venue_id, name),
    CONSTRAINT fk_services_venue FOREIGN KEY (venue_id) REFERENCES venues (id),
    CONSTRAINT ck_services_price CHECK (price > 0),
    CONSTRAINT ck_services_stock CHECK (stock_quantity >= 0)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 8. Khóa khung giờ
-- -------------------------------------------------------------
CREATE TABLE slot_locks (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    court_id    INT          NOT NULL,
    lock_date   DATE         NOT NULL,
    start_time  TIME         NOT NULL,
    end_time    TIME         NOT NULL,
    reason      VARCHAR(255) NOT NULL,
    created_by  INT          NOT NULL,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_slot_locks_court   FOREIGN KEY (court_id)   REFERENCES courts (id),
    CONSTRAINT fk_slot_locks_creator FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT ck_slot_locks_time    CHECK (start_time < end_time),
    INDEX idx_slot_locks_court_date (court_id, lock_date)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 9. Lịch đặt (một lần thanh toán; vãng lai hoặc gói cố định)
-- -------------------------------------------------------------
CREATE TABLE bookings (
    id                   INT AUTO_INCREMENT PRIMARY KEY,
    code                 VARCHAR(10)  NOT NULL,             -- mã đặt sân = nội dung chuyển khoản
    booking_type         ENUM('WALK_IN','RECURRING') NOT NULL,
    venue_id             INT          NOT NULL,
    user_id              INT          NULL,                 -- trống khi chủ sân đặt hộ khách không có tài khoản
    customer_name        VARCHAR(100) NOT NULL,
    customer_phone       VARCHAR(10)  NOT NULL,
    note                 VARCHAR(500) NULL,
    repeat_days          SET('MON','TUE','WED','THU','FRI','SAT','SUN') NULL,  -- chỉ lịch cố định
    repeat_weeks         TINYINT      NULL,                                    -- chỉ lịch cố định
    total_amount         DECIMAL(15,2) NOT NULL,
    payment_status       ENUM('REPORTED','PAID','PARTIALLY_REFUNDED','REFUNDED') NOT NULL DEFAULT 'REPORTED',
    cancel_policy        ENUM('NO_CANCEL','BEFORE_HOURS') NOT NULL,             -- lưu lại lúc đặt
    cancel_before_hours  TINYINT      NULL,
    created_by           INT          NOT NULL,
    created_at           DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    confirmed_by         INT          NULL,
    confirmed_at         DATETIME     NULL,
    CONSTRAINT uk_bookings_code UNIQUE (code),
    CONSTRAINT fk_bookings_venue     FOREIGN KEY (venue_id)     REFERENCES venues (id),
    CONSTRAINT fk_bookings_user      FOREIGN KEY (user_id)      REFERENCES users (id),
    CONSTRAINT fk_bookings_creator   FOREIGN KEY (created_by)   REFERENCES users (id),
    CONSTRAINT fk_bookings_confirmer FOREIGN KEY (confirmed_by) REFERENCES users (id),
    CONSTRAINT ck_bookings_amount    CHECK (total_amount > 0),
    CONSTRAINT ck_bookings_recurring CHECK (
        (booking_type = 'WALK_IN'   AND repeat_days IS NULL AND repeat_weeks IS NULL) OR
        (booking_type = 'RECURRING' AND repeat_days IS NOT NULL AND repeat_weeks BETWEEN 4 AND 12)),
    INDEX idx_bookings_venue_created (venue_id, created_at),
    INDEX idx_bookings_phone (customer_phone)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 10. Buổi chơi (vãng lai: 1 buổi; cố định: nhiều buổi)
-- -------------------------------------------------------------
CREATE TABLE booking_sessions (
    id               INT AUTO_INCREMENT PRIMARY KEY,
    booking_id       INT  NOT NULL,
    play_date        DATE NOT NULL,
    status           ENUM('PENDING','CONFIRMED','CANCEL_REQUESTED','COMPLETED','REJECTED','CANCELLED')
                     NOT NULL DEFAULT 'PENDING',
    amount           DECIMAL(15,2) NOT NULL,
    refunded_amount  DECIMAL(15,2) NOT NULL DEFAULT 0,
    status_reason    VARCHAR(255)  NULL,
    cancelled_by     INT           NULL,
    cancelled_at     DATETIME      NULL,
    CONSTRAINT fk_sessions_booking   FOREIGN KEY (booking_id)   REFERENCES bookings (id),
    CONSTRAINT fk_sessions_canceller FOREIGN KEY (cancelled_by) REFERENCES users (id),
    CONSTRAINT ck_sessions_amount    CHECK (amount > 0 AND refunded_amount BETWEEN 0 AND amount),
    INDEX idx_sessions_date_status (play_date, status)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 11. Dòng chi tiết: một sân trong một khoảng giờ
-- -------------------------------------------------------------
CREATE TABLE booking_items (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    session_id  INT  NOT NULL,
    court_id    INT  NOT NULL,
    start_time  TIME NOT NULL,
    end_time    TIME NOT NULL,
    amount      DECIMAL(15,2) NOT NULL,                     -- giá lưu cố định lúc đặt
    CONSTRAINT fk_items_session FOREIGN KEY (session_id) REFERENCES booking_sessions (id),
    CONSTRAINT fk_items_court   FOREIGN KEY (court_id)   REFERENCES courts (id),
    CONSTRAINT ck_items_time    CHECK (start_time < end_time),
    CONSTRAINT ck_items_amount  CHECK (amount > 0),
    INDEX idx_items_court_session (court_id, session_id)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 12. Yêu cầu hủy
-- -------------------------------------------------------------
CREATE TABLE cancel_requests (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    booking_id     INT          NOT NULL,
    reason         VARCHAR(255) NOT NULL,
    status         ENUM('PENDING','APPROVED','REJECTED','EXPIRED') NOT NULL DEFAULT 'PENDING',
    reject_reason  VARCHAR(255) NULL,
    refund_amount  DECIMAL(15,2) NULL,
    requested_at   DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    handled_by     INT      NULL,
    handled_at     DATETIME NULL,
    CONSTRAINT fk_cancel_requests_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_cancel_requests_handler FOREIGN KEY (handled_by) REFERENCES users (id),
    CONSTRAINT ck_cancel_requests_refund  CHECK (refund_amount IS NULL OR refund_amount >= 0)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 13. Các buổi trong một yêu cầu hủy
-- -------------------------------------------------------------
CREATE TABLE cancel_request_sessions (
    cancel_request_id  INT NOT NULL,
    session_id         INT NOT NULL,
    PRIMARY KEY (cancel_request_id, session_id),
    CONSTRAINT fk_crs_request FOREIGN KEY (cancel_request_id) REFERENCES cancel_requests (id),
    CONSTRAINT fk_crs_session FOREIGN KEY (session_id)        REFERENCES booking_sessions (id)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 14. Giao dịch thu / hoàn tiền
-- -------------------------------------------------------------
CREATE TABLE payment_transactions (
    id                 INT AUTO_INCREMENT PRIMARY KEY,
    booking_id         INT NOT NULL,
    type               ENUM('PAYMENT','REFUND') NOT NULL,
    amount             DECIMAL(15,2) NOT NULL,
    method             ENUM('CASH','BANK_TRANSFER') NOT NULL,
    cancel_request_id  INT NULL,
    note               VARCHAR(255) NULL,
    recorded_by        INT NOT NULL,
    recorded_at        DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_payments_booking  FOREIGN KEY (booking_id)        REFERENCES bookings (id),
    CONSTRAINT fk_payments_request  FOREIGN KEY (cancel_request_id) REFERENCES cancel_requests (id),
    CONSTRAINT fk_payments_recorder FOREIGN KEY (recorded_by)       REFERENCES users (id),
    CONSTRAINT ck_payments_amount   CHECK (amount > 0)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 15. Bán dịch vụ
-- -------------------------------------------------------------
CREATE TABLE service_sales (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    session_id  INT NOT NULL,
    service_id  INT NOT NULL,
    quantity    INT NOT NULL,
    unit_price  DECIMAL(15,2) NOT NULL,                     -- giá lúc bán
    amount      DECIMAL(15,2) NOT NULL,
    method      ENUM('CASH','BANK_TRANSFER') NOT NULL,
    status      ENUM('ACTIVE','VOIDED') NOT NULL DEFAULT 'ACTIVE',
    sold_by     INT NOT NULL,
    sold_at     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sales_session FOREIGN KEY (session_id) REFERENCES booking_sessions (id),
    CONSTRAINT fk_sales_service FOREIGN KEY (service_id) REFERENCES services (id),
    CONSTRAINT fk_sales_seller  FOREIGN KEY (sold_by)    REFERENCES users (id),
    CONSTRAINT ck_sales_quantity CHECK (quantity > 0),
    CONSTRAINT ck_sales_amount   CHECK (amount = quantity * unit_price)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 16. Đánh giá
-- -------------------------------------------------------------
CREATE TABLE reviews (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    booking_id  INT NOT NULL,
    venue_id    INT NOT NULL,
    user_id     INT NOT NULL,
    rating      TINYINT NOT NULL,
    comment     VARCHAR(500) NULL,
    created_at  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_reviews_booking UNIQUE (booking_id),      -- mỗi lịch đặt đánh giá 1 lần
    CONSTRAINT fk_reviews_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    CONSTRAINT fk_reviews_venue   FOREIGN KEY (venue_id)   REFERENCES venues (id),
    CONSTRAINT fk_reviews_user    FOREIGN KEY (user_id)    REFERENCES users (id),
    CONSTRAINT ck_reviews_rating  CHECK (rating BETWEEN 1 AND 5)
) ENGINE = InnoDB;

-- -------------------------------------------------------------
-- 17. Thông báo
-- -------------------------------------------------------------
CREATE TABLE notifications (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    user_id     INT          NOT NULL,
    title       VARCHAR(150) NOT NULL,
    content     VARCHAR(500) NOT NULL,
    booking_id  INT          NULL,
    is_read     BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notifications_user    FOREIGN KEY (user_id)    REFERENCES users (id),
    CONSTRAINT fk_notifications_booking FOREIGN KEY (booking_id) REFERENCES bookings (id),
    INDEX idx_notifications_unread (user_id, is_read)
) ENGINE = InnoDB;
