-- =============================================================
-- Dữ liệu mẫu: ứng dụng đặt lịch thể thao
-- Chạy sau 01_schema.sql.
-- Ngày của lịch đặt tính theo CURDATE() nên dữ liệu luôn "mới"
-- so với ngày tạo CSDL (có lịch hôm qua, ngày mai, tuần sau...).
--
-- MẬT KHẨU CỦA MỌI TÀI KHOẢN MẪU: abc123
-- =============================================================

SET NAMES utf8mb4;
USE sports_booking;

SET @pw = '$2a$10$lnwHerb4egoLoJchx4SzLeVXAyzAUpYRIIf92Pxco.eFz3bThhan6';  -- BCrypt của "abc123"
SET @d  = CURDATE();

-- -------------------------------------------------------------
-- Tài khoản
-- -------------------------------------------------------------
INSERT INTO users (id, username, password_hash, full_name, phone, email, birth_year, gender, role, status, business_name, status_reason) VALUES
(1, 'admin',           @pw, 'Quản trị hệ thống', '0900000001', 'admin@sportsbooking.vn', NULL, NULL,     'ADMIN', 'ACTIVE',  NULL, NULL),
(2, 'chusan_level',    @pw, 'Nguyễn Văn An',     '0912000002', 'an.nguyen@gmail.com',    1988, 'MALE',   'OWNER', 'ACTIVE',  'Level Sports', NULL),
(3, 'chusan_hoangmai', @pw, 'Trần Thị Bình',     '0912000003', 'binh.tran@gmail.com',    1990, 'FEMALE', 'OWNER', 'ACTIVE',  'Hoàng Mai Arena', NULL),
(4, 'chusan_moi',      @pw, 'Lê Văn Cường',      '0912000004', 'cuong.le@gmail.com',     1985, 'MALE',   'OWNER', 'PENDING', 'Sân Cường Đống Đa', NULL),
(5, 'nguoichoi1',      @pw, 'Phạm Minh Đức',     '0987000005', 'duc.pham@gmail.com',     2002, 'MALE',   'USER',  'ACTIVE',  NULL, NULL),
(6, 'nguoichoi2',      @pw, 'Hoàng Thu Hà',      '0987000006', 'ha.hoang@gmail.com',     2003, 'FEMALE', 'USER',  'ACTIVE',  NULL, NULL),
(7, 'nguoichoi3',      @pw, 'Vũ Quang Huy',      '0987000007', 'huy.vu@gmail.com',       2001, 'MALE',   'USER',  'ACTIVE',  NULL, NULL),
(8, 'nguoichoi_khoa',  @pw, 'Đỗ Văn Khoa',       '0987000008', NULL,                     1999, 'MALE',   'USER',  'LOCKED',  NULL, 'Đặt sân rồi không đến nhiều lần');

-- -------------------------------------------------------------
-- Môn thể thao
-- -------------------------------------------------------------
INSERT INTO sports (id, name, description, status) VALUES
(1, 'Cầu lông',     'Sân trong nhà, thảm PVC',            'ACTIVE'),
(2, 'Pickleball',   'Sân tiêu chuẩn 13,4 m x 6,1 m',      'ACTIVE'),
(3, 'Bóng rổ',      'Sân bóng rổ trong nhà và ngoài trời', 'ACTIVE'),
(4, 'Tennis',       'Sân cứng',                            'ACTIVE'),
(5, 'Bóng đá mini', 'Sân cỏ nhân tạo 5 và 7 người',        'ACTIVE'),
(6, 'Bóng chuyền',  'Tạm ngừng, chưa có sân',              'INACTIVE');

INSERT INTO user_sports (user_id, sport_id, level) VALUES
(5, 1, 'INTERMEDIATE'), (5, 2, 'BEGINNER'),
(6, 1, 'ADVANCED'),
(7, 2, 'INTERMEDIATE'), (7, 4, 'BEGINNER');

-- -------------------------------------------------------------
-- Cụm sân
-- -------------------------------------------------------------
INSERT INTO venues (id, owner_id, name, address, district, province, phone, open_time, close_time, slot_minutes,
                    cancel_policy, cancel_before_hours, accept_recurring, bank_name, bank_account_no, bank_account_holder, terms, status) VALUES
(1, 2, 'Level Pickleball & Badminton', '25 Trần Thái Tông', 'Cầu Giấy', 'Hà Nội', '0912000002', '06:00', '22:00', 30,
    'BEFORE_HOURS', 24, TRUE, 'Vietcombank', '0011004567890', 'NGUYEN VAN AN',
    'Mang giày chuyên dụng. Không hút thuốc trong sân. Đến đúng giờ, quá giờ không được bù.', 'ACTIVE'),
(2, 2, 'Level Sports Thanh Xuân', '120 Nguyễn Trãi', 'Thanh Xuân', 'Hà Nội', '0912000002', '05:00', '23:00', 60,
    'NO_CANCEL', NULL, FALSE, 'Vietcombank', '0011004567890', 'NGUYEN VAN AN',
    'Đã đặt sân thì không hủy qua ứng dụng, vui lòng liên hệ trực tiếp.', 'ACTIVE'),
(3, 3, 'Hoàng Mai Arena', '88 Tam Trinh', 'Hoàng Mai', 'Hà Nội', '0912000003', '06:00', '22:00', 60,
    'BEFORE_HOURS', 12, TRUE, 'Techcombank', '19033445566012', 'TRAN THI BINH',
    'Giữ gìn vệ sinh chung. Trẻ em dưới 12 tuổi cần người lớn đi kèm.', 'ACTIVE');

-- -------------------------------------------------------------
-- Sân
-- -------------------------------------------------------------
INSERT INTO courts (id, venue_id, sport_id, name, status) VALUES
(1,  1, 1, 'C.Lông 1',     'ACTIVE'),
(2,  1, 1, 'C.Lông 2',     'ACTIVE'),
(3,  1, 1, 'C.Lông 3',     'ACTIVE'),
(4,  1, 1, 'C.Lông 4',     'MAINTENANCE'),
(5,  1, 2, 'Pickleball 1', 'ACTIVE'),
(6,  1, 2, 'Pickleball 2', 'ACTIVE'),
(7,  2, 1, 'C.Lông 1',     'ACTIVE'),
(8,  2, 1, 'C.Lông 2',     'ACTIVE'),
(9,  2, 5, 'Sân bóng 1',   'ACTIVE'),
(10, 3, 3, 'Bóng rổ 1',    'ACTIVE'),
(11, 3, 4, 'Tennis 1',     'ACTIVE'),
(12, 3, 4, 'Tennis 2',     'ACTIVE');

-- -------------------------------------------------------------
-- Bảng giá: phủ kín giờ mở cửa, không chồng nhau (BR09)
-- -------------------------------------------------------------
INSERT INTO price_rules (venue_id, sport_id, day_group, start_time, end_time, walk_in_price, recurring_price) VALUES
-- Cụm 1, cầu lông
(1, 1, 'WEEKDAY', '06:00', '17:00',  80000,  70000),
(1, 1, 'WEEKDAY', '17:00', '22:00', 120000, 100000),
(1, 1, 'WEEKEND', '06:00', '22:00', 120000, 100000),
-- Cụm 1, pickleball
(1, 2, 'WEEKDAY', '06:00', '17:00', 100000,  90000),
(1, 2, 'WEEKDAY', '17:00', '22:00', 150000, 130000),
(1, 2, 'WEEKEND', '06:00', '22:00', 150000, 130000),
-- Cụm 2, cầu lông
(2, 1, 'WEEKDAY', '05:00', '17:00',  70000,  60000),
(2, 1, 'WEEKDAY', '17:00', '23:00', 110000,  90000),
(2, 1, 'WEEKEND', '05:00', '23:00', 110000,  90000),
-- Cụm 2, bóng đá mini
(2, 5, 'WEEKDAY', '05:00', '17:00', 300000, 250000),
(2, 5, 'WEEKDAY', '17:00', '23:00', 500000, 450000),
(2, 5, 'WEEKEND', '05:00', '23:00', 500000, 450000),
-- Cụm 3, bóng rổ
(3, 3, 'WEEKDAY', '06:00', '22:00', 200000, 180000),
(3, 3, 'WEEKEND', '06:00', '22:00', 250000, 220000),
-- Cụm 3, tennis
(3, 4, 'WEEKDAY', '06:00', '17:00', 150000, 130000),
(3, 4, 'WEEKDAY', '17:00', '22:00', 200000, 180000),
(3, 4, 'WEEKEND', '06:00', '22:00', 200000, 180000);

-- -------------------------------------------------------------
-- Dịch vụ
-- -------------------------------------------------------------
INSERT INTO services (id, venue_id, name, unit, price, stock_quantity, status) VALUES
(1, 1, 'Nước suối',             'chai',  10000, 96, 'ACTIVE'),
(2, 1, 'Revive',                'chai',  15000, 48, 'ACTIVE'),
(3, 1, 'Thuê vợt cầu lông',     'cái',   30000, 10, 'ACTIVE'),
(4, 1, 'Quả cầu lông',          'quả',   25000, 198, 'ACTIVE'),
(5, 1, 'Thuê vợt pickleball',   'cái',   40000,  6, 'ACTIVE'),
(6, 2, 'Nước suối',             'chai',  10000, 80, 'ACTIVE'),
(7, 2, 'Thuê giày',             'đôi',   20000, 15, 'ACTIVE'),
(8, 3, 'Nước suối',             'chai',  10000, 60, 'ACTIVE'),
(9, 3, 'Thuê bóng rổ',          'quả',   30000,  0, 'INACTIVE');

-- -------------------------------------------------------------
-- Khóa khung giờ
-- -------------------------------------------------------------
INSERT INTO slot_locks (court_id, lock_date, start_time, end_time, reason, created_by) VALUES
(1, @d + INTERVAL 2 DAY, '06:00', '08:00', 'Bảo trì, lau mặt sân', 2),
(9, @d + INTERVAL 5 DAY, '17:00', '20:00', 'Giải đấu nội bộ công ty', 2);

-- -------------------------------------------------------------
-- Lịch đặt
-- Giờ chơi chọn trong khung tối, nơi giá T2–T6 và T7–CN bằng nhau,
-- để số tiền đúng dù CSDL được tạo vào ngày nào trong tuần.
-- -------------------------------------------------------------
INSERT INTO bookings (id, code, booking_type, venue_id, user_id, customer_name, customer_phone, note,
                      repeat_days, repeat_weeks, total_amount, payment_status, cancel_policy, cancel_before_hours,
                      created_by, created_at, confirmed_by, confirmed_at) VALUES
-- 1. Vãng lai, ngày mai, đã xác nhận
(1, 'SB0A1B2C', 'WALK_IN', 1, 5, 'Phạm Minh Đức', '0987000005', 'Cho mình mượn thêm 2 vợt',
    NULL, NULL, 240000, 'PAID', 'BEFORE_HOURS', 24, 5, NOW() - INTERVAL 1 DAY, 2, NOW() - INTERVAL 20 HOUR),
-- 2. Vãng lai, chờ chủ sân xác nhận tiền
(2, 'SB3D4E5F', 'WALK_IN', 1, 6, 'Hoàng Thu Hà', '0987000006', NULL,
    NULL, NULL, 225000, 'REPORTED', 'BEFORE_HOURS', 24, 6, NOW() - INTERVAL 30 MINUTE, NULL, NULL),
-- 3. Vãng lai, 3 ngày trước, hoàn thành, có dùng dịch vụ, đã đánh giá
(3, 'SB6G7H8K', 'WALK_IN', 1, 7, 'Vũ Quang Huy', '0987000007', NULL,
    NULL, NULL, 360000, 'PAID', 'BEFORE_HOURS', 24, 7, NOW() - INTERVAL 5 DAY, 2, NOW() - INTERVAL 5 DAY),
-- 4. Vãng lai, 5 ngày trước, hoàn thành, đã đánh giá
(4, 'SB9M2N3P', 'WALK_IN', 1, 6, 'Hoàng Thu Hà', '0987000006', NULL,
    NULL, NULL, 120000, 'PAID', 'BEFORE_HOURS', 24, 6, NOW() - INTERVAL 7 DAY, 2, NOW() - INTERVAL 7 DAY),
-- 5. Vãng lai, người chơi xin hủy, chủ sân đồng ý, hoàn 100.000/120.000
(5, 'SB4Q5R6S', 'WALK_IN', 1, 5, 'Phạm Minh Đức', '0987000005', NULL,
    NULL, NULL, 120000, 'PARTIALLY_REFUNDED', 'BEFORE_HOURS', 24, 5, NOW() - INTERVAL 2 DAY, 2, NOW() - INTERVAL 2 DAY),
-- 6. Vãng lai, đang chờ chủ sân duyệt yêu cầu hủy
(6, 'SB7T8U9V', 'WALK_IN', 1, 7, 'Vũ Quang Huy', '0987000007', NULL,
    NULL, NULL, 180000, 'PAID', 'BEFORE_HOURS', 24, 7, NOW() - INTERVAL 3 DAY, 2, NOW() - INTERVAL 3 DAY),
-- 7. Chủ sân đặt hộ khách gọi điện, thu tiền mặt
(7, 'SB2W3X4Y', 'WALK_IN', 1, NULL, 'Anh Tuấn', '0987654321', 'Khách gọi điện đặt',
    NULL, NULL, 150000, 'PAID', 'BEFORE_HOURS', 24, 2, NOW() - INTERVAL 4 HOUR, 2, NOW() - INTERVAL 4 HOUR),
-- 8. Lịch cố định 4 tuần, mỗi tuần 1 buổi, bắt đầu từ tuần sau
(8, 'SB5Z6A7B', 'RECURRING', 1, 5, 'Phạm Minh Đức', '0987000005', 'Nhóm cầu lông công ty',
    ELT(WEEKDAY(@d + INTERVAL 7 DAY) + 1, 'MON','TUE','WED','THU','FRI','SAT','SUN'), 4,
    400000, 'PAID', 'BEFORE_HOURS', 24, 5, NOW() - INTERVAL 1 DAY, 2, NOW() - INTERVAL 1 DAY),
-- 9. Vãng lai ở cụm 3, chờ xác nhận
(9, 'SB8C9D2E', 'WALK_IN', 3, 6, 'Hoàng Thu Hà', '0987000006', NULL,
    NULL, NULL, 400000, 'REPORTED', 'BEFORE_HOURS', 12, 6, NOW() - INTERVAL 1 HOUR, NULL, NULL),
-- 10. Vãng lai ở cụm 2, bị từ chối vì chưa nhận được tiền
(10, 'SB3F4G5H', 'WALK_IN', 2, 7, 'Vũ Quang Huy', '0987000007', NULL,
    NULL, NULL, 110000, 'REPORTED', 'NO_CANCEL', NULL, 7, NOW() - INTERVAL 2 DAY, NULL, NULL);

INSERT INTO booking_sessions (id, booking_id, play_date, status, amount, refunded_amount, status_reason, cancelled_by, cancelled_at) VALUES
(1,  1,  @d + INTERVAL 1 DAY,  'CONFIRMED',        240000, 0,      NULL, NULL, NULL),
(2,  2,  @d + INTERVAL 2 DAY,  'PENDING',          225000, 0,      NULL, NULL, NULL),
(3,  3,  @d - INTERVAL 3 DAY,  'COMPLETED',        360000, 0,      NULL, NULL, NULL),
(4,  4,  @d - INTERVAL 5 DAY,  'COMPLETED',        120000, 0,      NULL, NULL, NULL),
(5,  5,  @d + INTERVAL 3 DAY,  'CANCELLED',        120000, 100000, 'Người chơi xin hủy, chủ sân đồng ý', 2, NOW() - INTERVAL 1 DAY),
(6,  6,  @d + INTERVAL 4 DAY,  'CANCEL_REQUESTED', 180000, 0,      NULL, NULL, NULL),
(7,  7,  @d + INTERVAL 1 DAY,  'CONFIRMED',        150000, 0,      NULL, NULL, NULL),
(8,  8,  @d + INTERVAL 7 DAY,  'CONFIRMED',        100000, 0,      NULL, NULL, NULL),
(9,  8,  @d + INTERVAL 14 DAY, 'CONFIRMED',        100000, 0,      NULL, NULL, NULL),
(10, 8,  @d + INTERVAL 21 DAY, 'CONFIRMED',        100000, 0,      NULL, NULL, NULL),
(11, 8,  @d + INTERVAL 28 DAY, 'CONFIRMED',        100000, 0,      NULL, NULL, NULL),
(12, 9,  @d + INTERVAL 1 DAY,  'PENDING',          400000, 0,      NULL, NULL, NULL),
(13, 10, @d - INTERVAL 1 DAY,  'REJECTED',         110000, 0,      'Chưa nhận được tiền chuyển khoản', 2, NOW() - INTERVAL 2 DAY);

-- Giá = giá/giờ x số giờ, theo bảng giá ở trên
INSERT INTO booking_items (session_id, court_id, start_time, end_time, amount) VALUES
(1,  1,  '18:00', '20:00', 240000),   -- 2 giờ x 120.000
(2,  5,  '19:00', '20:30', 225000),   -- 1,5 giờ x 150.000
(3,  2,  '17:00', '19:00', 240000),
(3,  3,  '17:00', '18:00', 120000),   -- 1 lịch đặt gồm 2 sân
(4,  1,  '20:00', '21:00', 120000),
(5,  2,  '19:00', '20:00', 120000),
(6,  3,  '20:00', '21:30', 180000),
(7,  6,  '17:00', '18:00', 150000),
(8,  1,  '20:00', '21:00', 100000),   -- giá cố định 100.000
(9,  1,  '20:00', '21:00', 100000),
(10, 1,  '20:00', '21:00', 100000),
(11, 1,  '20:00', '21:00', 100000),
(12, 11, '18:00', '20:00', 400000),   -- tennis 2 giờ x 200.000
(13, 7,  '18:00', '19:00', 110000);

-- -------------------------------------------------------------
-- Yêu cầu hủy
-- -------------------------------------------------------------
INSERT INTO cancel_requests (id, booking_id, reason, status, reject_reason, refund_amount, requested_at, handled_by, handled_at) VALUES
(1, 5, 'Bận việc đột xuất ở công ty', 'APPROVED', NULL, 100000, NOW() - INTERVAL 30 HOUR, 2, NOW() - INTERVAL 1 DAY),
(2, 6, 'Có việc gia đình, không đi được', 'PENDING', NULL, NULL, NOW() - INTERVAL 2 HOUR, NULL, NULL);

INSERT INTO cancel_request_sessions (cancel_request_id, session_id) VALUES
(1, 5),
(2, 6);

-- -------------------------------------------------------------
-- Giao dịch thu / hoàn tiền
-- -------------------------------------------------------------
INSERT INTO payment_transactions (booking_id, type, amount, method, cancel_request_id, note, recorded_by, recorded_at) VALUES
(1, 'PAYMENT', 240000, 'BANK_TRANSFER', NULL, NULL, 2, NOW() - INTERVAL 20 HOUR),
(3, 'PAYMENT', 360000, 'BANK_TRANSFER', NULL, NULL, 2, NOW() - INTERVAL 5 DAY),
(4, 'PAYMENT', 120000, 'BANK_TRANSFER', NULL, NULL, 2, NOW() - INTERVAL 7 DAY),
(5, 'PAYMENT', 120000, 'BANK_TRANSFER', NULL, NULL, 2, NOW() - INTERVAL 2 DAY),
(5, 'REFUND',  100000, 'BANK_TRANSFER', 1,    'Giữ lại 20.000đ phí hủy', 2, NOW() - INTERVAL 1 DAY),
(6, 'PAYMENT', 180000, 'BANK_TRANSFER', NULL, NULL, 2, NOW() - INTERVAL 3 DAY),
(7, 'PAYMENT', 150000, 'CASH',          NULL, 'Thu tại quầy', 2, NOW() - INTERVAL 4 HOUR),
(8, 'PAYMENT', 400000, 'BANK_TRANSFER', NULL, 'Thanh toán cả gói 4 buổi', 2, NOW() - INTERVAL 1 DAY);

-- -------------------------------------------------------------
-- Bán dịch vụ (cho buổi 3 ngày trước)
-- -------------------------------------------------------------
INSERT INTO service_sales (session_id, service_id, quantity, unit_price, amount, method, status, sold_by, sold_at) VALUES
(3, 1, 4, 10000, 40000, 'CASH',          'ACTIVE', 2, (@d - INTERVAL 3 DAY) + INTERVAL 17 HOUR),
(3, 4, 2, 25000, 50000, 'BANK_TRANSFER', 'ACTIVE', 2, (@d - INTERVAL 3 DAY) + INTERVAL 17 HOUR),
(3, 2, 1, 15000, 15000, 'CASH',          'VOIDED', 2, (@d - INTERVAL 3 DAY) + INTERVAL 18 HOUR);

-- -------------------------------------------------------------
-- Đánh giá
-- -------------------------------------------------------------
INSERT INTO reviews (booking_id, venue_id, user_id, rating, comment, created_at) VALUES
(3, 1, 7, 5, 'Sân đẹp, thoáng mát, nhân viên nhiệt tình.', NOW() - INTERVAL 2 DAY),
(4, 1, 6, 4, 'Sân tốt nhưng hơi khó tìm chỗ gửi xe.',      NOW() - INTERVAL 4 DAY);

-- -------------------------------------------------------------
-- Thông báo
-- -------------------------------------------------------------
INSERT INTO notifications (user_id, title, content, booking_id, is_read, created_at) VALUES
(2, 'Lịch đặt mới',          'Hoàng Thu Hà đã chuyển tiền cho lịch SB3D4E5F, vui lòng kiểm tra.', 2, FALSE, NOW() - INTERVAL 30 MINUTE),
(2, 'Yêu cầu hủy',           'Vũ Quang Huy xin hủy lịch SB7T8U9V: Có việc gia đình, không đi được.', 6, FALSE, NOW() - INTERVAL 2 HOUR),
(2, 'Đánh giá mới',          'Vũ Quang Huy đánh giá 5 sao cho Level Pickleball & Badminton.', 3, TRUE, NOW() - INTERVAL 2 DAY),
(3, 'Lịch đặt mới',          'Hoàng Thu Hà đã chuyển tiền cho lịch SB8C9D2E, vui lòng kiểm tra.', 9, FALSE, NOW() - INTERVAL 1 HOUR),
(5, 'Đặt sân thành công',    'Chủ sân đã xác nhận thanh toán lịch SB0A1B2C.', 1, TRUE, NOW() - INTERVAL 20 HOUR),
(5, 'Yêu cầu hủy được đồng ý', 'Lịch SB4Q5R6S đã hủy. Số tiền được hoàn: 100.000đ.', 5, FALSE, NOW() - INTERVAL 1 DAY),
(5, 'Đặt lịch cố định thành công', 'Chủ sân đã xác nhận thanh toán gói 4 buổi SB5Z6A7B.', 8, FALSE, NOW() - INTERVAL 1 DAY),
(7, 'Lịch đặt bị từ chối',   'Lịch SB3F4G5H bị từ chối: Chưa nhận được tiền chuyển khoản.', 10, FALSE, NOW() - INTERVAL 2 DAY);
