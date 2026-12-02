# THIẾT KẾ GIAO DIỆN

**Công nghệ:** Java Swing + FlatLaf + MigLayout · Dựa trên [Đặc tả yêu cầu](01_dac_ta_yeu_cau.md)

---

## 1. Bố cục chung

Sau khi đăng nhập, mọi vai trò dùng chung **một cửa sổ chính**. Chỉ menu bên trái thay đổi theo vai trò.

```
┌──────────────────────────────────────────────────────────────────────────┐
│ 🏸 Sports Booking         [Cụm sân: Level Pickleball ▼]   🔔 3   🌙   👤 An ▼│  ← Thanh trên
├────────────────┬─────────────────────────────────────────────────────────┤
│ ▣ Lịch sân     │                                                         │
│ ☰ Lịch đặt  (2)│                                                         │
│ ✕ Yêu cầu hủy(1)│              VÙNG NỘI DUNG                              │
│ 🏟 Cụm sân      │       (đổi màn hình khi bấm menu bên trái)               │
│ ★ Đánh giá     │                                                         │
│ 📊 Thống kê     │                                                         │
│                │                                                         │
├────────────────┴─────────────────────────────────────────────────────────┤
│ Đăng nhập: chusan_level (Chủ sân) · 02/12/2026 22:40 · Đã kết nối CSDL    │  ← Thanh trạng thái
└──────────────────────────────────────────────────────────────────────────┘
```

| Vùng | Nội dung | Swing |
|---|---|---|
| Thanh trên | Tên app; **chọn cụm sân** (chỉ chủ sân có nhiều cụm); chuông thông báo kèm số chưa đọc; nút sáng/tối; menu tài khoản (Hồ sơ, Đổi mật khẩu, Đăng xuất) | `JPanel` + `JComboBox`, `JButton`, `JPopupMenu` |
| Menu trái | Danh sách chức năng theo vai trò; số trong ngoặc là việc đang chờ xử lý | `JToggleButton` trong `ButtonGroup` |
| Vùng nội dung | Mỗi mục menu là một `JPanel` riêng | `CardLayout` |
| Thanh trạng thái | Người đăng nhập, vai trò, giờ, trạng thái CSDL | `JLabel` |

### Menu theo vai trò
| ADMIN | OWNER | USER |
|---|---|---|
| Môn thể thao | Lịch sân | Tìm sân |
| Duyệt chủ sân | Lịch đặt | Lịch của tôi |
| Tài khoản | Yêu cầu hủy | |
| Cụm sân | Cụm sân (gồm Sân, Bảng giá, Dịch vụ) | |
| Lịch đặt | Đánh giá | |
| Thống kê | Thống kê | |

---

## 2. Danh sách màn hình

Loại: **F** = cửa sổ (`JFrame`) · **P** = màn hình trong vùng nội dung (`JPanel`) · **D** = hộp thoại (`JDialog`)

| Mã | Màn hình | Loại | Vai trò | Chức năng (đặc tả) | Lớp Java |
|---|---|:---:|---|---|---|
| **Chung** |||||
| S01 | Đăng nhập | F | Tất cả | F01 | `LoginFrame` |
| S02 | Đăng ký (người chơi / chủ sân) | D | Khách | F02, F03 | `RegisterDialog` |
| S03 | Cửa sổ chính | F | Tất cả | F04, F09 | `MainFrame` |
| S04 | Hồ sơ cá nhân (kèm môn và trình độ) | D | Tất cả | F06, F07 | `ProfileDialog` |
| S05 | Đổi mật khẩu | D | Tất cả | F05 | `ChangePasswordDialog` |
| S06 | Thông báo | D | Tất cả | F08 | `NotificationDialog` |
| **ADMIN** |||||
| S10 | Môn thể thao | P | ADMIN | A01 | `SportPanel` |
| S11 | Duyệt chủ sân | P | ADMIN | A02 | `OwnerApprovalPanel` |
| S12 | Tài khoản | P | ADMIN | A03 | `UserManagementPanel` |
| S13 | Cụm sân (giám sát) | P | ADMIN | A04 | `VenueMonitorPanel` |
| S14 | Lịch đặt toàn hệ thống | P | ADMIN | A05 | dùng lại `BookingListPanel` |
| S15 | Thống kê hệ thống | P | ADMIN | A06 | `SystemStatsPanel` |
| **OWNER** |||||
| S20 | Lịch sân (lưới) | P | OWNER | O05, O06, O07 | `CourtSchedulePanel` |
| S21 | Đặt hộ khách | D | OWNER | O06 | `CounterBookingDialog` |
| S22 | Đặt lịch cố định | D | OWNER, USER | O06a, U08 | `RecurringBookingDialog` |
| S23 | Khóa khung giờ | D | OWNER | O07 | `SlotLockDialog` |
| S24 | Danh sách lịch đặt | P | OWNER, ADMIN | O08 | `BookingListPanel` |
| S25 | Chi tiết lịch đặt | D | Tất cả | O08, O08b, U05, U06 | `BookingDetailDialog` |
| S26 | Yêu cầu hủy | P | OWNER | O08a | `CancelRequestPanel` |
| S27 | Bán dịch vụ | D | OWNER | O10 | `ServiceSaleDialog` |
| S28 | Cụm sân (tab Thông tin / Sân / Bảng giá / Dịch vụ) | P | OWNER | O01–O04 | `VenueManagementPanel` |
| S29 | Đánh giá | P | OWNER | O11 | `ReviewListPanel` |
| S30 | Thống kê doanh thu | P | OWNER | O12 | `RevenueStatsPanel` |
| **USER** |||||
| S40 | Tìm sân | P | USER | U01 | `VenueSearchPanel` |
| S41 | Chi tiết cụm sân (tab Thông tin / Bảng giá / Dịch vụ / Đánh giá) | P | USER | U02 | `VenueDetailPanel` |
| S42 | Đặt sân trên lưới | P | USER | U03 | dùng lại lưới của `CourtSchedulePanel` |
| S43 | Xác nhận đặt sân | D | USER | U04 | `BookingConfirmDialog` |
| S44 | Thanh toán | D | USER | U04a | `PaymentDialog` |
| S45 | Lịch của tôi | P | USER | U05 | `MyBookingPanel` |
| S46 | Gửi yêu cầu hủy | D | USER | U06 | `CancelRequestDialog` |
| S47 | Đánh giá cụm sân | D | USER | U07 | `ReviewDialog` |

Tổng cộng **31 màn hình**: 2 cửa sổ (S01, S03), 16 màn hình trong vùng nội dung, 13 hộp thoại.

---

## 3. Luồng màn hình

```mermaid
flowchart LR
    S01[Đăng nhập] -->|Đăng ký| S02[Đăng ký]
    S01 -->|Đúng| S03[Cửa sổ chính]
    S03 --> A[Menu ADMIN]
    S03 --> O[Menu OWNER]
    S03 --> U[Menu USER]

    U --> S40[Tìm sân] --> S41[Chi tiết cụm sân]
    S41 -->|Đặt sân| S42[Lưới đặt sân] --> S43[Xác nhận] --> S44[Thanh toán]
    S41 -->|Đặt cố định| S22[Đặt lịch cố định] --> S43
    S44 -->|Tôi đã chuyển tiền| S45[Lịch của tôi]
    S45 --> S25[Chi tiết lịch đặt]
    S25 --> S46[Gửi yêu cầu hủy]
    S25 --> S47[Đánh giá]

    O --> S20[Lịch sân] -->|Ô trống| S21[Đặt hộ]
    S20 -->|Ô đã đặt| S25
    S20 --> S23[Khóa khung giờ]
    O --> S24[Lịch đặt] --> S25
    S25 -->|Xác nhận tiền / Từ chối / Hủy| S25
    S25 --> S27[Bán dịch vụ]
    O --> S26[Yêu cầu hủy] --> S25
```

---

## 4. Mẫu màn hình quản lý (CRUD)

Dùng chung cho Môn thể thao, Tài khoản, Sân, Bảng giá, Dịch vụ. Học một lần, làm lại 5 lần.

```
┌─ Môn thể thao ───────────────────────────────────────────────────────────┐
│ Tìm: [ cầu         ]  Trạng thái: [Tất cả ▼]  [🔍 Tìm]  [⟳ Làm mới (F5)] │
├──────────────────────────────────────────────┬───────────────────────────┤
│  #  │ Tên môn       │ Mô tả            │ TT  │ Tên môn *                 │
│─────┼───────────────┼──────────────────┼─────│ [ Cầu lông             ]  │
│  1  │ Cầu lông      │ Sân trong nhà    │ ●   │ Mô tả                     │
│  2  │ Pickleball    │ Sân tiêu chuẩn   │ ●   │ [ Sân trong nhà        ]  │
│  6  │ Bóng chuyền   │ Tạm ngừng        │ ○   │ Trạng thái                │
│     │               │                  │     │ (●) Hoạt động ( ) Ngừng   │
│     │               │                  │     │                           │
│     │               │                  │     │ [＋ Mới] [💾 Lưu] [⊘ Ngừng]│
├──────────────────────────────────────────────┴───────────────────────────┤
│ 6 môn                                                                     │
└──────────────────────────────────────────────────────────────────────────┘
```

- Trái: `JTable`, bấm một dòng thì dữ liệu hiện sang form bên phải.
- Phải: form nhập. **Mới** (Ctrl+N) xóa trắng form, **Lưu** (Ctrl+S) thêm mới hoặc cập nhật, **Ngừng** hỏi xác nhận trước (BR11: không xóa hẳn).
- Lỗi nhập hiện chữ đỏ ngay dưới ô sai.

---

## 5. Wireframe các màn hình chính

### S01. Đăng nhập
```
┌──────────────────────────────────────┐
│            🏸 SPORTS BOOKING           │
│       Đặt sân thể thao dễ dàng        │
│                                      │
│  Tên đăng nhập                       │
│  [ chusan_level                   ]  │
│  Mật khẩu                            │
│  [ ••••••                       👁 ]  │
│  ⚠ Sai tên đăng nhập hoặc mật khẩu    │
│                                      │
│  [          ĐĂNG NHẬP            ]   │
│  Chưa có tài khoản? Đăng ký           │
└──────────────────────────────────────┘
```
Enter để đăng nhập. Tài khoản chờ duyệt hoặc bị khóa thì báo kèm lý do.

### S20 / S42. Lưới đặt sân (màn hình quan trọng nhất)
```
┌─ Lịch sân ───────────────────────────────────────────────────────────────┐
│ [◀] Thứ Năm 03/12/2026 [▶] [📅]   Môn: [Tất cả ▼]   [🔒 Khóa khung giờ]   │
├────────────┬──────┬──────┬──────┬──────┬──────┬──────┬──────┬──────┬─────┤
│ Sân        │17:00 │17:30 │18:00 │18:30 │19:00 │19:30 │20:00 │20:30 │ ... │
├────────────┼──────┼──────┼──────┼──────┼──────┼──────┼──────┼──────┼─────┤
│ C.Lông 1   │      │      │██ Đức ██████████│      │▓CĐ▓▓▓▓▓▓▓▓▓▓│     │
│ C.Lông 2   │      │      │      │      │      │      │      │      │     │
│ C.Lông 3   │      │      │      │      │      │      │      │      │     │
│ C.Lông 4   │░░░░░░ Bảo trì ░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░░│     │
│ Pickleball1│      │      │      │      │ [✓]  │ [✓]  │      │      │     │
│ Pickleball2│█Tuấn█│      │      │      │      │      │      │      │     │
├────────────┴──────┴──────┴──────┴──────┴──────┴──────┴──────┴──────┴─────┤
│ □ Trống  ■ Chờ xác nhận(vàng)  ■ Đã xác nhận(đỏ)  ■ Chờ duyệt hủy(cam)    │
│ ■ Khóa(xám)  ▨ Đã qua                                                     │
│ Đang chọn: Pickleball 1, 19:00–20:00 · 1 giờ · 150.000 đ    [Đặt sân ➜]   │
└──────────────────────────────────────────────────────────────────────────┘
```
- Dùng `JTable`: mỗi dòng là một sân, mỗi cột là một khung giờ; tô màu bằng `TableCellRenderer` tự viết.
- Bấm ô trống để chọn hoặc bỏ chọn (được chọn nhiều ô, nhiều sân). Thanh dưới tính tiền ngay.
- Bấm ô đã đặt: chủ sân mở **Chi tiết lịch đặt** (S25); người chơi chỉ thấy "Đã có người đặt".
- Chủ sân bấm **Đặt sân** thì mở Đặt hộ (S21); người chơi thì mở Xác nhận (S43).
- Cùng một lưới dùng cho cả chủ sân và người chơi, chỉ khác quyền bấm.

### S22. Đặt lịch cố định
```
┌─ Đặt lịch cố định · Level Pickleball & Badminton ────────────────────┐
│ Sân:       [☑ C.Lông 1] [☐ C.Lông 2] [☐ C.Lông 3]                    │
│ Thứ:       [☐T2] [☐T3] [☑T4] [☐T5] [☐T6] [☐T7] [☐CN]                 │
│ Giờ:       [20:00 ▼] – [21:00 ▼]                                     │
│ Bắt đầu:   [09/12/2026 📅]     Số tuần: [ 4 ▲▼]   [Xem các buổi]      │
├──────────────────────────────────────────────────────────────────────┤
│ Buổi │ Ngày             │ Sân       │ Giờ          │ Giá     │ TT    │
│  1   │ T4 09/12/2026    │ C.Lông 1  │ 20:00–21:00  │ 100.000 │ ✓     │
│  2   │ T4 16/12/2026    │ C.Lông 1  │ 20:00–21:00  │ 100.000 │ ✓     │
│  3   │ T4 23/12/2026    │ C.Lông 1  │ 20:00–21:00  │ 100.000 │ ⚠ Trùng│
│  4   │ T4 30/12/2026    │ C.Lông 1  │ 20:00–21:00  │ 100.000 │ ✓     │
├──────────────────────────────────────────────────────────────────────┤
│ ☑ Bỏ qua các buổi bị trùng      3 buổi · Tổng: 300.000 đ              │
│ ⚠ Lịch cố định phải có ít nhất 4 buổi                                 │
│                                         [Hủy]  [Tiếp tục ➜] (mờ)      │
└──────────────────────────────────────────────────────────────────────┘
```

### S44. Thanh toán
```
┌─ Thanh toán ─────────────────────────────────────────┐
│  Vui lòng chuyển khoản theo thông tin dưới đây        │
│                                                       │
│  Ngân hàng       Vietcombank                          │
│  Số tài khoản    0011004567890            [📋 Chép]   │
│  Chủ tài khoản   NGUYEN VAN AN                        │
│  Số tiền         150.000 đ                [📋 Chép]   │
│  Nội dung CK     SB7K2Q9M                 [📋 Chép]   │
│                                                       │
│  ⓘ Ghi đúng nội dung chuyển khoản để chủ sân đối chiếu.│
│    Lịch chỉ được lưu khi bạn bấm "Tôi đã chuyển tiền". │
│                                                       │
│        [◀ Quay lại]      [✔ Tôi đã chuyển tiền]       │
└───────────────────────────────────────────────────────┘
```
Bấm "Tôi đã chuyển tiền": hỏi xác nhận → lưu → báo "Đã gửi, chờ chủ sân xác nhận" → mở Lịch của tôi.

### S24. Danh sách lịch đặt (chủ sân)
```
┌─ Lịch đặt ───────────────────────────────────────────────────────────────┐
│ Ngày: [01/12 📅]–[31/12 📅]  Trạng thái: [Tất cả ▼]  Loại: [Tất cả ▼]     │
│ Tìm tên / SĐT / mã: [            ]  [🔍 Tìm]   [⚡ Chờ xác nhận (2)]        │
├──────────┬───────┬──────────────┬────────────┬───────────────┬─────────┬─────────────┤
│ Mã       │ Loại  │ Khách        │ Ngày chơi  │ Sân / giờ     │ Tiền    │ Trạng thái  │
├──────────┼───────┼──────────────┼────────────┼───────────────┼─────────┼─────────────┤
│ SB3D4E5F │ VL    │ Hoàng Thu Hà │ 04/12/2026 │ PB1 19:00–20:30│ 225.000│ 🟡 Chờ xác nhận│
│ SB5Z6A7B │ CĐ    │ Phạm Minh Đức│ 09/12 (4 buổi)│ CL1 20:00–21:00│ 400.000│ 🔴 Đã xác nhận │
│ SB7T8U9V │ VL    │ Vũ Quang Huy │ 06/12/2026 │ CL3 20:00–21:30│ 180.000│ 🟠 Chờ duyệt hủy│
└──────────┴───────┴──────────────┴────────────┴───────────────┴─────────┴─────────────┘
  Nhấp đúp một dòng để mở chi tiết.
```

### S25. Chi tiết lịch đặt (chủ sân)
```
┌─ Lịch đặt SB3D4E5F ──────────────────────────────────────────────┐
│ Khách: Hoàng Thu Hà · 0987000006       Loại: Vãng lai             │
│ Cụm sân: Level Pickleball & Badminton  Đặt lúc: 02/12/2026 22:10  │
│ Trạng thái: 🟡 Chờ xác nhận            Thanh toán: Khách báo đã chuyển│
├──────────────────────────────────────────────────────────────────┤
│ Ngày       │ Sân          │ Giờ          │ Tiền                  │
│ 04/12/2026 │ Pickleball 1 │ 19:00–20:30  │ 225.000               │
├──────────────────────────────────────────────────────────────────┤
│ Tổng: 225.000 đ     Đã thu: 0 đ     Đã hoàn: 0 đ                  │
│ Ghi chú: (không có)                                               │
│ Chính sách hủy: Nhận yêu cầu hủy trước 24 giờ                     │
├──────────────────────────────────────────────────────────────────┤
│ Lịch sử giao dịch / yêu cầu hủy (bảng nhỏ)                        │
├──────────────────────────────────────────────────────────────────┤
│ [✔ Xác nhận đã nhận tiền] [✕ Từ chối] [🗑 Hủy lịch] [🧃 Bán dịch vụ]│
└──────────────────────────────────────────────────────────────────┘
```
- Các nút **chỉ hiện khi hợp lệ** với trạng thái hiện tại. Ví dụ "Xác nhận đã nhận tiền" chỉ hiện khi Chờ xác nhận, "Bán dịch vụ" chỉ hiện khi Đã xác nhận.
- Từ chối / Hủy: hộp thoại nhập lý do (bắt buộc) và số tiền hoàn.
- Người chơi mở cùng hộp thoại này, nhưng chỉ thấy nút **Gửi yêu cầu hủy** (kèm hạn hủy) và **Đánh giá**.
- Lịch cố định: bảng giữa liệt kê từng buổi kèm trạng thái, chọn buổi để hủy riêng.

### S40. Tìm sân (người chơi)
```
┌─ Tìm sân ────────────────────────────────────────────────────────────────┐
│ [ Tên hoặc địa chỉ...     ]  Môn: [Cầu lông ▼]  Tỉnh: [Hà Nội ▼]         │
│ Quận: [Tất cả ▼]   [🔍 Tìm]                                              │
├──────────────────────────────────────────────────────────────────────────┤
│ ┌────────────────────────────────────────────────────────────────────┐   │
│ │ Level Pickleball & Badminton                    ★ 4,5 (2 đánh giá) │   │
│ │ 25 Trần Thái Tông, Cầu Giấy · 06:00–22:00 · Cầu lông, Pickleball   │   │
│ │ Từ 80.000 đ/giờ · Nhận đặt cố định    [Xem chi tiết] [Đặt sân ➜]   │   │
│ └────────────────────────────────────────────────────────────────────┘   │
│ ┌────────────────────────────────────────────────────────────────────┐   │
│ │ Level Sports Thanh Xuân ...                                        │   │
└──────────────────────────────────────────────────────────────────────────┘
```
Danh sách dạng thẻ: mỗi cụm sân là một `JPanel` nhỏ, xếp dọc trong `JScrollPane`.

### S30. Thống kê doanh thu
```
┌─ Thống kê ───────────────────────────────────────────────────────────────┐
│ Từ [01/12/2026] đến [31/12/2026]   Cụm sân: [Tất cả ▼]   [Xem]            │
├────────────────┬────────────────┬────────────────┬───────────────────────┤
│ Doanh thu      │ Số lịch đặt    │ Tỉ lệ lấp đầy  │ Đang chờ xác nhận     │
│ 1.240.000 đ    │ 8              │ 12%            │ 2                     │
├────────────────┴────────────────┴────────────────┴───────────────────────┤
│  Doanh thu theo ngày (biểu đồ cột)  │  Theo môn / theo loại (biểu đồ tròn)│
│  ▇                                   │        ◔                            │
│  ▇ ▃   ▅                             │   Cầu lông 60%                      │
│  ▇ ▇ ▂ ▇ ▃                           │   Pickleball 40%                    │
├──────────────────────────────────────┴───────────────────────────────────┤
│ Khung giờ đông khách (bảng)                                              │
└──────────────────────────────────────────────────────────────────────────┘
```
Biểu đồ dùng JFreeChart (`ChartPanel`).

---

## 6. Quy ước giao diện

| Mục | Quy ước |
|---|---|
| Giao diện | FlatLaf sáng (`FlatLightLaf`) / tối (`FlatDarkLaf`), đổi bằng nút 🌙 |
| Font | Mặc định FlatLaf; tiêu đề màn hình in đậm cỡ 18 |
| Màu trạng thái | Chờ xác nhận **vàng** · Đã xác nhận **đỏ** · Chờ duyệt hủy **cam** · Khóa **xám** · Trống **trắng** · Hoàn thành **xanh lá** (trong danh sách) · Đã hủy / từ chối **chữ xám** |
| Định dạng | Tiền `120.000 đ` · Ngày `dd/MM/yyyy` · Giờ `HH:mm` · Cột số căn phải |
| Bố cục | `MigLayout` cho form; vùng nội dung co giãn theo cửa sổ; cửa sổ chính tối thiểu 1200 × 720 |
| Phím tắt | Ctrl+N mới · Ctrl+S lưu · F5 làm mới · Delete ngừng/xóa · Enter trong form = Lưu · Esc đóng hộp thoại |
| Xác nhận | `JOptionPane` trước mọi thao tác ngừng, khóa, hủy, từ chối |
| Thông báo lỗi | Lỗi nhập: chữ đỏ dưới ô. Lỗi hệ thống (mất kết nối CSDL...): `JOptionPane` dễ hiểu, không hiện mã lỗi Java |
| Chờ tải | Thao tác CSDL chạy bằng `SwingWorker`; con trỏ chuột chuyển sang dạng chờ |
| Icon | Bộ icon SVG của FlatLaf Extras (`FlatSVGIcon`) |

---

## 7. Thứ tự làm giao diện (gợi ý)
1. S01 Đăng nhập → S03 Cửa sổ chính (menu theo vai trò): có khung để gắn các màn hình sau.
2. S10 Môn thể thao: màn hình CRUD mẫu đầu tiên.
3. S28 Cụm sân (Sân, Bảng giá, Dịch vụ): dùng lại mẫu CRUD.
4. S20 Lưới đặt sân → S43 → S44: luồng đặt sân, phần khó nhất.
5. S24, S25, S26: chủ sân xử lý lịch đặt.
6. S45, S46, S47: người chơi xem, hủy, đánh giá.
7. S22 Đặt lịch cố định.
8. Các màn hình ADMIN, thống kê, thông báo.
