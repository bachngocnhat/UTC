# ĐẶC TẢ YÊU CẦU PHẦN MỀM

**Đề tài:** Xây dựng phần mềm đặt lịch và quản lý sân thể thao
**Học phần:** Công nghệ Java · **Loại ứng dụng:** Desktop · **Phiên bản tài liệu:** 1.0

---

## 1. Giới thiệu

### 1.1. Mô tả bài toán
Nhu cầu chơi các môn thể thao như pickleball, cầu lông, bóng rổ tăng nhanh, kéo theo nhiều cụm sân cho thuê theo giờ. Hiện nay việc đặt sân chủ yếu qua điện thoại, tin nhắn hoặc ghi chép thủ công, nên dễ xảy ra **trùng lịch**, **sai giá**, khó theo dõi doanh thu, và người chơi không biết khung giờ nào còn trống.

Phần mềm xây dựng một **nền tảng đặt sân trên máy tính**, kết nối ba nhóm người dùng:
- **Người chơi** tìm cụm sân, xem bảng giá và khung giờ trống, đặt sân trực quan.
- **Chủ sân** quản lý cụm sân, sân, bảng giá, dịch vụ; duyệt lịch đặt và theo dõi doanh thu.
- **Quản trị hệ thống** quản lý danh mục môn thể thao, duyệt và kiểm soát các tài khoản.

Ý tưởng chức năng tham khảo từ các ứng dụng đặt sân phổ biến hiện nay, được điều chỉnh cho phù hợp với ứng dụng desktop.

### 1.2. Mục tiêu
- Đặt sân **trực quan** trên lưới *sân × khung giờ*, **không bao giờ trùng lịch**.
- **Tự động tính tiền** theo bảng giá của từng cụm sân.
- Phân quyền rõ ràng: mỗi vai trò chỉ thấy và thao tác trên dữ liệu thuộc phạm vi của mình.
- Cung cấp thống kê doanh thu, tỉ lệ sử dụng sân để chủ sân ra quyết định.

### 1.3. Phạm vi
| Trong phạm vi | Ngoài phạm vi |
|---|---|
| Nhiều cụm sân, mỗi cụm sân có nhiều sân, nhiều môn | Ứng dụng mobile, website |
| Đặt sân theo lưới khung giờ (30 hoặc 60 phút): **đặt vãng lai** (một lần) và **đặt cố định** (lặp lại hằng tuần, giá riêng) | Cổng thanh toán online (VNPay, MoMo...), tự động đối soát ngân hàng |
| **Thanh toán trước** bằng chuyển khoản vào tài khoản chủ sân; chủ sân xác nhận đã nhận tiền trên phần mềm; ghi nhận hoàn tiền khi hủy | Bản đồ, khoảng cách, chỉ đường |
| Thông báo trong ứng dụng | Chat, câu lạc bộ, mạng xã hội |
| Khóa khung giờ khi bảo trì, sự kiện riêng | Gói hội viên, khóa học, **mã giảm giá**, **giảm giá học sinh/sinh viên** |
| Đánh giá cụm sân | Bán vé lẻ theo người, ghép người chơi giao lưu |
| Thống kê và biểu đồ | Gửi email, SMS, đăng nhập bằng Google/Apple |

### 1.4. Thuật ngữ
| Thuật ngữ | Giải thích |
|---|---|
| **Cụm sân** (Venue) | Một địa điểm kinh doanh, ví dụ "Level Pickleball & Badminton", thuộc về một chủ sân |
| **Sân** (Court) | Một sân cụ thể trong cụm sân, ví dụ "C.Lông 1", "Pickleball 1"; mỗi sân thuộc một môn |
| **Khung giờ** (Slot) | Đơn vị thời gian nhỏ nhất khi đặt sân: 30 hoặc 60 phút, do chủ sân cài đặt |
| **Lịch đặt** (Booking) | Một lần đặt sân của người chơi, gồm một hoặc nhiều dòng chi tiết |
| **Lịch vãng lai** | Lịch đặt một lần cho một ngày, tính theo **giá vãng lai** |
| **Lịch cố định** | Đặt cùng sân, cùng khung giờ, **lặp lại hằng tuần** vào các thứ đã chọn trong 4–12 tuần, tính theo **giá cố định**, thanh toán trước một lần cho cả gói |
| **Buổi** | Một ngày chơi trong lịch cố định. Mỗi buổi có trạng thái riêng, hủy riêng được |
| **Dòng chi tiết lịch đặt** | Một sân trong một khoảng thời gian, ví dụ "C.Lông 1: 21:00–22:00" |
| **Khóa khung giờ** | Chủ sân chặn một sân trong một khoảng thời gian (bảo trì, việc riêng), không ai đặt được |

---

## 2. Công nghệ sử dụng
| Thành phần | Công nghệ |
|---|---|
| Ngôn ngữ | Java 17 |
| Giao diện | Java Swing + FlatLaf (giao diện hiện đại, sáng/tối) + MigLayout |
| Cơ sở dữ liệu | MySQL 8.4 |
| Kết nối CSDL | JDBC (MySQL Connector/J), `PreparedStatement` |
| Mã hóa mật khẩu | BCrypt (jBCrypt) |
| Biểu đồ | JFreeChart |
| Quản lý project | Maven |
| Kiến trúc mã nguồn | Phân lớp: `model` / `dao` / `service` / `view` / `util` |

---

## 3. Tác nhân và phân quyền

### 3.1. Các vai trò
| Vai trò | Đối tượng | Phạm vi dữ liệu |
|---|---|---|
| **ADMIN** | Quản trị hệ thống | Toàn bộ hệ thống |
| **OWNER** | Chủ sân (kể cả nhân viên đứng quầy dùng chung tài khoản) | Chỉ các cụm sân **do mình sở hữu** và dữ liệu liên quan |
| **USER** | Người chơi | Chỉ hồ sơ, lịch đặt, đánh giá, thông báo **của chính mình** |

Một tài khoản chỉ có **một** vai trò. Tài khoản ADMIN được tạo sẵn trong dữ liệu ban đầu, không đăng ký được từ giao diện.

### 3.2. Ma trận phân quyền
Ký hiệu: ✅ toàn quyền · 🔸 chỉ trong phạm vi dữ liệu của mình · 👁 chỉ xem · ❌ không được phép

| Chức năng | ADMIN | OWNER | USER |
|---|:---:|:---:|:---:|
| Đăng nhập, đăng xuất, đổi mật khẩu, hồ sơ cá nhân | ✅ | ✅ | ✅ |
| Quản lý môn thể thao | ✅ | 👁 | 👁 |
| Duyệt, khóa, mở khóa tài khoản | ✅ | ❌ | ❌ |
| Quản lý cụm sân | Khóa / mở khóa | 🔸 Thêm, sửa, ngừng hoạt động | 👁 |
| Quản lý sân, bảng giá, dịch vụ, khóa khung giờ | 👁 | 🔸 | 👁 (sân, bảng giá, dịch vụ) |
| Lưới đặt sân | 👁 | 🔸 Xem, đặt hộ, khóa khung giờ | ✅ Xem, đặt sân |
| Đặt lịch cố định | ❌ | 🔸 Đặt hộ khách | 🔸 Nếu cụm sân cho phép |
| Xác nhận, từ chối lịch đặt | ❌ | 🔸 | ❌ |
| Hủy lịch đặt | ✅ (xử lý khiếu nại) | 🔸 | 🔸 Chờ xác nhận: không tự hủy · Đã xác nhận: gửi yêu cầu hủy |
| Duyệt yêu cầu hủy | ❌ | 🔸 | ❌ |
| Xác nhận đã nhận tiền, ghi nhận hoàn tiền, bán dịch vụ | ❌ | 🔸 | ❌ |
| Thanh toán (chuyển khoản), bấm "Tôi đã chuyển tiền" | ❌ | ❌ | 🔸 |
| Đánh giá cụm sân | ❌ | 👁 Đánh giá cụm sân mình | 🔸 Sau khi đã chơi |
| Thống kê | ✅ Toàn hệ thống | 🔸 Cụm sân của mình | ❌ |
| Thông báo | ✅ | ✅ | ✅ |

---

## 4. Yêu cầu chức năng

Mức ưu tiên: **P1** = phải có (yêu cầu bắt buộc của đề) · **P2** = nên có (chức năng mở rộng đã chốt).

### 4.1. Chức năng chung

| Mã | Chức năng | Mô tả | Vai trò | Ưu tiên |
|---|---|---|---|:---:|
| F01 | Đăng nhập | Nhập tên đăng nhập và mật khẩu. Sai thì báo lỗi, đúng thì mở màn hình chính theo vai trò. Tài khoản chưa duyệt hoặc bị khóa không đăng nhập được và nhận thông báo lý do. | Tất cả | P1 |
| F02 | Đăng ký người chơi | Họ tên, tên đăng nhập, mật khẩu, nhập lại mật khẩu, SĐT, email. Tài khoản hoạt động ngay. | Khách | P1 |
| F03 | Đăng ký chủ sân | Như F02, thêm tên cơ sở kinh doanh. Tài khoản ở trạng thái **chờ duyệt** cho đến khi ADMIN duyệt. | Khách | P1 |
| F04 | Đăng xuất | Quay về màn hình đăng nhập | Tất cả | P1 |
| F05 | Đổi mật khẩu | Nhập mật khẩu cũ, mật khẩu mới, nhập lại | Tất cả | P1 |
| F06 | Hồ sơ cá nhân | Xem, sửa họ tên, SĐT, email, năm sinh, giới tính | Tất cả | P2 |
| F07 | Môn thể thao và trình độ | Người chơi khai báo các môn đang chơi kèm trình độ (Mới chơi / Trung bình / Khá / Giỏi) | USER | P2 |
| F08 | Thông báo | Biểu tượng chuông kèm số thông báo chưa đọc; xem danh sách, đánh dấu đã đọc | Tất cả | P2 |
| F09 | Giao diện sáng / tối | Đổi giao diện, ghi nhớ lựa chọn cho lần mở sau | Tất cả | P2 |
| F10 | Mã hóa mật khẩu | Mật khẩu lưu dạng băm BCrypt, không lưu mật khẩu gốc | Hệ thống | P2 |

### 4.2. Chức năng của ADMIN

| Mã | Chức năng | Mô tả | Ưu tiên |
|---|---|---|:---:|
| A01 | Quản lý môn thể thao | Thêm, sửa, ngừng sử dụng, tìm kiếm môn (tên, mô tả, trạng thái). Không xóa hẳn môn đã có sân sử dụng. | P1 |
| A02 | Duyệt chủ sân | Danh sách tài khoản chủ sân chờ duyệt; duyệt hoặc từ chối (kèm lý do) | P1 |
| A03 | Quản lý tài khoản | Danh sách mọi tài khoản; tìm theo tên, tên đăng nhập, SĐT, vai trò, trạng thái; **khóa / mở khóa** kèm lý do; đặt lại mật khẩu | P1 |
| A04 | Giám sát cụm sân | Xem mọi cụm sân; **khóa** cụm sân vi phạm (ẩn khỏi người chơi, không nhận lịch đặt mới); mở khóa | P1 |
| A05 | Xử lý lịch đặt | Tìm lịch đặt toàn hệ thống; hủy lịch đặt khi có khiếu nại (bắt buộc ghi lý do) | P1 |
| A06 | Thống kê hệ thống | Số người chơi, chủ sân, cụm sân; số lịch đặt và doanh thu toàn hệ thống theo tháng; top cụm sân nhiều lượt đặt; biểu đồ | P2 |

### 4.3. Chức năng của OWNER

| Mã | Chức năng | Mô tả | Ưu tiên |
|---|---|---|:---:|
| O01 | Quản lý cụm sân | Thêm, sửa, ngừng hoạt động cụm sân: tên, địa chỉ, quận/huyện, tỉnh/thành, SĐT liên hệ, giờ mở cửa, giờ đóng cửa, **độ dài khung giờ (30/60 phút)**, **chính sách hủy** (xem BR21), **thông tin nhận tiền** (ngân hàng, số tài khoản, chủ tài khoản), **có nhận đặt lịch cố định không**, điều khoản và quy định | P1 |
| O02 | Quản lý sân | Thêm, sửa, ngừng hoạt động sân trong cụm: tên sân, môn, trạng thái (Hoạt động / Bảo trì / Ngừng hoạt động) | P1 |
| O03 | Quản lý bảng giá | Mỗi cụm sân có bảng giá theo **môn**, **nhóm ngày** (T2–T6 / T7–CN) và **khoảng giờ** (từ giờ – đến giờ), mỗi dòng có hai mức: **giá vãng lai** và **giá cố định**, đơn vị VNĐ/giờ. Ví dụ: Cầu lông, T2–T6, 17:00–22:00, vãng lai 120.000đ/giờ, cố định 100.000đ/giờ. | P1 |
| O04 | Quản lý dịch vụ | Thêm, sửa, ngừng bán dịch vụ: tên (nước uống, thuê vợt...), đơn vị tính, đơn giá, số lượng tồn | P1 |
| O05 | Lịch sân (lưới) | Lưới sân × khung giờ của cụm sân theo ngày, tô màu theo trạng thái; bấm vào ô để xem chi tiết lịch đặt | P1 |
| O06 | Đặt hộ khách | Từ lưới, chọn ô trống để tạo lịch đặt cho khách gọi điện hoặc đến quầy (nhập tên, SĐT khách). **Thu tiền ngay tại quầy** (tiền mặt hoặc chuyển khoản) rồi mới lưu; lịch đặt hộ ở trạng thái Đã xác nhận. | P1 |
| O06a | Đặt lịch cố định hộ khách | Như U08 nhưng do chủ sân nhập cho khách; thu tiền cả gói tại quầy rồi lưu, trạng thái Đã xác nhận | P2 |
| O07 | Khóa khung giờ | Chọn sân và khoảng thời gian để khóa (bảo trì, sự kiện riêng) kèm lý do; mở khóa | P1 |
| O08 | Quản lý lịch đặt | Danh sách lịch đặt của các cụm sân của mình; tìm theo ngày, SĐT, tên khách, sân, trạng thái, **loại lịch (vãng lai / cố định)**; lịch cố định xem được danh sách các buổi; lọc nhanh lịch **Chờ xác nhận** (khách đã báo chuyển tiền); **xác nhận đã nhận tiền / từ chối** (kèm lý do) / **hủy** | P1 |
| O08a | Duyệt yêu cầu hủy | Danh sách yêu cầu hủy đang chờ (nổi bật, sắp xếp theo giờ chơi gần nhất); xem lý do; **đồng ý** (nhập số tiền hoàn) hoặc **từ chối** kèm lý do | P1 |
| O08b | Ghi nhận hoàn tiền | Khi lịch đã thanh toán bị hủy: ghi nhận số tiền đã hoàn, phương thức, thời điểm. Việc chuyển tiền hoàn thực hiện ngoài phần mềm. | P1 |
| O10 | Bán dịch vụ | Bán dịch vụ cho khách tại sân, gắn với lịch đặt đã thanh toán; **thu tiền ngay khi bán** (tiền mặt / chuyển khoản); trừ tồn kho | P1 |
| O11 | Xem đánh giá | Danh sách đánh giá và điểm trung bình của từng cụm sân | P2 |
| O12 | Thống kê doanh thu | Doanh thu theo ngày, tháng, theo sân, theo môn, **theo loại lịch (vãng lai / cố định)**; tỉ lệ lấp đầy; khung giờ đông khách; biểu đồ cột và tròn | P2 |

### 4.4. Chức năng của USER

| Mã | Chức năng | Mô tả | Ưu tiên |
|---|---|---|:---:|
| U01 | Tìm cụm sân | Danh sách cụm sân đang hoạt động; lọc theo môn, tỉnh/thành, quận/huyện; tìm gần đúng theo tên hoặc địa chỉ; hiện giờ mở cửa và điểm đánh giá | P1 |
| U02 | Chi tiết cụm sân | Thông tin chung, danh sách sân, **bảng giá**, dịch vụ, điều khoản, đánh giá | P1 |
| U03 | Đặt sân vãng lai trên lưới | Chọn ngày (hôm nay đến 14 ngày tới), xem lưới sân × khung giờ; chọn **một hoặc nhiều ô** trên một hoặc nhiều sân; hiện tạm tính tổng giờ và tổng tiền theo **giá vãng lai** | P1 |
| U04 | Xác nhận đặt sân | Màn hình tóm tắt: cụm sân, ngày, từng sân và khung giờ kèm giá, tổng tiền; nhập tên, SĐT (tự điền từ hồ sơ), ghi chú cho chủ sân; **bắt buộc tick đồng ý điều khoản** (gồm chính sách thanh toán trước và chính sách hủy); bấm **"Tiếp tục thanh toán"** | P1 |
| U04a | Thanh toán | Hiện **thông tin ngân hàng** của chủ sân (ngân hàng, số tài khoản, chủ tài khoản), **số tiền** và **nội dung chuyển khoản** (mã đặt sân). Người chơi chuyển khoản bằng app ngân hàng của mình rồi bấm **"Tôi đã chuyển tiền"**: lúc này lịch đặt mới được lưu, ở trạng thái **Chờ xác nhận**. Bấm "Quay lại" thì không lưu gì. | P1 |
| U05 | Lịch đã đặt | Danh sách lịch đặt sắp tới và lịch sử, có **loại lịch**, trạng thái lịch đặt, **trạng thái thanh toán**, chi tiết, tổng tiền, số tiền được hoàn (nếu có) | P1 |
| U06 | Hủy lịch đặt | Lịch **Chờ xác nhận**: không tự hủy được (đã chuyển tiền), muốn hủy thì liên hệ chủ sân. Lịch **Đã xác nhận**: **gửi yêu cầu hủy** kèm lý do, chờ chủ sân duyệt (lịch cố định: chọn hủy **một buổi** hoặc **tất cả buổi còn lại**); chỉ gửi được nếu chính sách cụm sân cho phép và chưa quá hạn. Màn hình chi tiết lịch đặt hiện hạn gửi yêu cầu hủy và kết quả xử lý (kèm lý do nếu bị từ chối); không được gửi thì nút bị vô hiệu kèm lời giải thích. | P1 |
| U08 | Đặt lịch cố định | Chọn cụm sân, **một hoặc nhiều sân**, **các thứ trong tuần** (ví dụ T3 và T5), **giờ bắt đầu – kết thúc**, **ngày bắt đầu** và **số tuần** (4–12). Hệ thống liệt kê từng buổi kèm giá cố định, đánh dấu buổi **bị trùng** (đã có người đặt hoặc bị khóa); người chơi chọn **bỏ qua các buổi trùng** hoặc đổi lựa chọn. Hiện tổng số buổi, tổng tiền, rồi sang xác nhận (U04) và thanh toán (U04a) như đặt vãng lai. | P2 |
| U07 | Đánh giá cụm sân | Chấm 1–5 sao và viết nhận xét cho lịch đặt đã **hoàn thành** | P2 |

---

## 5. Quy tắc nghiệp vụ

### 5.1. Tài khoản
| Mã | Quy tắc |
|---|---|
| BR01 | Tên đăng nhập là duy nhất, 4–30 ký tự, chỉ gồm chữ không dấu, số và dấu gạch dưới |
| BR02 | Mật khẩu tối thiểu 6 ký tự, có cả chữ và số; lưu dạng băm BCrypt |
| BR03 | Chỉ tài khoản ở trạng thái **Hoạt động** mới đăng nhập được |
| BR04 | ADMIN không tự khóa được chính mình. Hệ thống luôn có ít nhất một ADMIN hoạt động. |
| BR05 | Khóa tài khoản chủ sân thì các cụm sân của chủ sân đó **ngừng nhận lịch đặt mới**; các lịch đặt đã xác nhận vẫn giữ nguyên |

### 5.2. Cụm sân, sân, bảng giá
| Mã | Quy tắc |
|---|---|
| BR06 | Giờ mở cửa phải trước giờ đóng cửa; cả hai phải là mốc chia hết cho độ dài khung giờ |
| BR07 | Chỉ được đổi **độ dài khung giờ** hoặc **giờ mở/đóng cửa** khi cụm sân **không còn lịch đặt sắp tới** ở trạng thái chờ xác nhận hoặc đã xác nhận |
| BR08 | Tên sân là duy nhất trong cùng một cụm sân |
| BR09 | Trong cùng cụm sân, môn và nhóm ngày, các khoảng giờ trong bảng giá **không được chồng lên nhau**, và phải **phủ kín** từ giờ mở cửa đến giờ đóng cửa. Nếu chưa phủ kín, cụm sân chưa được mở cho người chơi đặt. |
| BR10 | Giá phải lớn hơn 0. **Giá cố định không được lớn hơn giá vãng lai** của cùng dòng bảng giá. |
| BR11 | **Không xóa hẳn** cụm sân, sân, môn, dịch vụ đã phát sinh dữ liệu; chỉ chuyển sang trạng thái ngừng hoạt động để giữ lịch sử và doanh thu |

### 5.3. Đặt sân
| Mã | Quy tắc |
|---|---|
| BR12 | **Không trùng lịch:** tại một thời điểm, một sân chỉ thuộc tối đa **một** lịch đặt đang có hiệu lực (Chờ xác nhận, Đã xác nhận, Chờ duyệt hủy) **hoặc** một khung giờ bị khóa. Quy tắc được kiểm tra lại ngay trước khi lưu, trong một **transaction**, để hai người đặt cùng lúc không bị trùng. |
| BR13 | Chỉ đặt được: ngày từ hôm nay đến **14 ngày** tới; khung giờ chưa bắt đầu; trong giờ mở cửa; sân đang **Hoạt động**; cụm sân **Hoạt động** và chủ sân không bị khóa |
| BR14 | Giờ bắt đầu và kết thúc phải khớp mốc khung giờ của cụm sân. Mỗi dòng chi tiết dài tối thiểu một khung. |
| BR15 | Các ô liền nhau trên cùng một sân được **gộp** thành một dòng chi tiết. Ví dụ 21:00–21:30 và 21:30–22:00 thành 21:00–22:00. |
| BR16 | **Tính tiền sân** = tổng theo từng khung giờ của (giá/giờ của khoảng giờ chứa khung đó × độ dài khung tính theo giờ). Đặt vắt qua hai khoảng giá thì mỗi phần tính theo giá của khoảng đó. |
| BR17 | Giá được **lưu cố định vào lịch đặt** tại thời điểm đặt. Chủ sân đổi bảng giá sau đó không làm thay đổi các lịch đặt đã có. |
| BR18 | **Bắt buộc thanh toán trước 100% tiền sân.** Quy trình đặt sân của người chơi: chọn khung giờ → xác nhận thông tin (U04) → màn hình thanh toán hiện thông tin ngân hàng chủ sân (U04a) → người chơi chuyển khoản và bấm **"Tôi đã chuyển tiền"** → lịch đặt được lưu ở trạng thái **Chờ xác nhận** và giữ sân → chủ sân kiểm tra tài khoản, bấm **xác nhận đã nhận tiền** → lịch chuyển **Đã xác nhận**, tức là **đặt sân thành công**. |
| BR18a | Trước khi người chơi bấm "Tôi đã chuyển tiền", hệ thống **chưa lưu gì và chưa giữ sân**. Khi bấm, hệ thống kiểm tra lại trùng lịch (BR12) trong transaction. Nếu khung giờ vừa bị người khác đặt mất, hệ thống báo lỗi, **không lưu lịch**, và hiện SĐT chủ sân để người chơi liên hệ nhận lại tiền nếu đã chuyển. |
| BR18b | **Nội dung chuyển khoản** là mã đặt sân duy nhất gồm "SB" và 6 ký tự ngẫu nhiên (ví dụ `SB7K2Q9M`), được tạo khi mở màn hình thanh toán và dùng luôn làm mã của lịch đặt. Chủ sân đối chiếu mã và số tiền với tài khoản ngân hàng: nhận **đủ tiền** thì xác nhận; **không nhận được hoặc nhận thiếu** thì **từ chối kèm lý do**, lịch chuyển **Bị từ chối**, và nếu đã nhận một phần thì ghi nhận hoàn tiền (BR24c). |
| BR18c | Lịch do chủ sân **đặt hộ** phải thu tiền ngay tại quầy (tiền mặt / chuyển khoản) nên tạo thẳng ở trạng thái **Đã xác nhận**. |
| BR19 | Lịch **Chờ xác nhận** mà đến **giờ bắt đầu** chủ sân vẫn chưa xác nhận thì tự chuyển **Đã hủy** (lý do: chủ sân chưa xác nhận thanh toán), trả lại sân. Chủ sân nhận thông báo, phải kiểm tra và **hoàn tiền** nếu đã nhận (BR24c). |
| BR19a | **Không nhận sân, không trả sân:** đến giờ chơi, người chơi tự vào sân; phần mềm không ghi nhận việc khách đến hay rời sân. Lịch **Đã xác nhận** tự chuyển **Hoàn thành** khi qua giờ kết thúc muộn nhất của lịch đặt. |
| BR19b | **Khách không đến thì coi như bỏ sân:** hệ thống không theo dõi, không ghi nhận và không xử phạt việc khách không đến. Lịch vẫn tự chuyển Hoàn thành theo BR19a và **không hoàn tiền**, vì tiền sân đã được thanh toán trước. |
| BR20 | Một lịch vãng lai chỉ thuộc **một cụm sân**, nhưng có thể gồm nhiều sân và nhiều khoảng giờ trong **cùng một ngày**. Lịch vãng lai tính theo **giá vãng lai**. |

### 5.3a. Lịch cố định
| Mã | Quy tắc |
|---|---|
| BR28 | Chỉ đặt được lịch cố định khi cụm sân **bật "Nhận đặt lịch cố định"**. Chủ sân tắt chức năng này thì không nhận lịch cố định mới; các lịch đã có vẫn giữ nguyên. |
| BR29 | Lịch cố định lặp **hằng tuần** vào **một hoặc nhiều thứ** đã chọn, cùng các sân và cùng khoảng giờ. **Ngày bắt đầu** theo BR13 (trong 14 ngày tới); **số tuần** từ 4 đến 12; các buổi sau được phép vượt quá 14 ngày. Sau khi bỏ qua buổi trùng phải còn **ít nhất 4 buổi**. |
| BR30 | Mỗi buổi được kiểm tra trùng như BR12. Khi bấm "Tôi đã chuyển tiền", hệ thống kiểm tra lại **tất cả các buổi** trong một transaction: có buổi vừa bị đặt mất thì báo lỗi, **không lưu gì**, áp dụng như BR18a. |
| BR31 | Tiền mỗi buổi tính như BR16 nhưng dùng **giá cố định**, theo nhóm ngày của chính buổi đó. **Tổng tiền gói** = tổng tiền các buổi, **thanh toán trước 100% một lần** với một mã chuyển khoản. Giá từng buổi được lưu cố định như BR17. |
| BR32 | Chủ sân xác nhận đã nhận tiền thì **mọi buổi** chuyển Đã xác nhận; từ chối thì cả gói Bị từ chối. Gói Chờ xác nhận mà đến giờ bắt đầu **buổi đầu tiên** chưa được xác nhận thì cả gói tự hủy (như BR19). |
| BR33 | Sau khi xác nhận, **mỗi buổi có vòng đời riêng** như một lịch vãng lai: tự Hoàn thành theo BR19a; gửi yêu cầu hủy, hạn hủy, số lần gửi (BR21a–BR21d) tính **theo từng buổi**. Người chơi có thể gửi một yêu cầu hủy cho **tất cả buổi còn lại**; buổi nào đã quá hạn hủy thì không nằm trong yêu cầu. Chủ sân đồng ý thì nhập số tiền hoàn (BR24b). |
| BR34 | Chủ sân cần dùng sân vào ngày có buổi cố định (bảo trì, sự kiện) thì phải **hủy buổi đó** theo BR22, **hoàn 100%** tiền buổi đó, rồi mới khóa khung giờ được. |
| BR35 | Trạng thái chung của gói cố định được suy ra từ các buổi: còn buổi sắp tới thì **Đang hiệu lực**; mọi buổi đã Hoàn thành hoặc Đã hủy thì **Kết thúc**. |

### 5.4. Hủy lịch, hoàn tiền, dịch vụ
| Mã | Quy tắc |
|---|---|
| BR21 | **Lịch Chờ xác nhận:** người chơi **không tự hủy được**, vì đã báo chuyển tiền; muốn hủy thì liên hệ chủ sân, chủ sân hủy theo BR22 và hoàn tiền. |
| BR21a | **Hủy lịch Đã xác nhận phải được chủ sân phê duyệt.** Người chơi không hủy trực tiếp mà gửi **yêu cầu hủy** (bắt buộc ghi lý do). Lịch đặt chuyển sang **Chờ duyệt hủy** và **vẫn giữ sân**. Chủ sân **đồng ý** thì lịch chuyển **Đã hủy**; **từ chối** (bắt buộc ghi lý do) thì lịch trở lại **Đã xác nhận** và người chơi **không được hủy**. |
| BR21b | **Chính sách hủy** của mỗi cụm sân quyết định người chơi có được **gửi yêu cầu hủy** hay không:<br>• **Không nhận yêu cầu hủy:** sau khi thanh toán, người chơi không gửi được yêu cầu hủy; muốn hủy phải liên hệ trực tiếp, chủ sân tự hủy theo BR22.<br>• **Nhận yêu cầu hủy trước N giờ:** chỉ gửi được khi còn cách giờ bắt đầu **ít nhất N giờ** (N từ 1 đến 72, mặc định 24). **Hạn gửi yêu cầu hủy** = giờ bắt đầu sớm nhất của lịch đặt − N giờ.<br>Dù gửi trong hạn, yêu cầu vẫn phải được chủ sân duyệt theo BR21a. |
| BR21c | Mỗi lịch đặt chỉ có **một yêu cầu hủy đang chờ** tại một thời điểm. Bị từ chối thì người chơi được gửi lại nếu vẫn còn trong hạn, **tối đa 2 lần** cho mỗi lịch đặt. |
| BR21d | Yêu cầu hủy mà chủ sân **chưa xử lý khi đến giờ bắt đầu** thì hệ thống coi như **bị từ chối**: lịch trở lại Đã xác nhận, lý do "Chủ sân không phản hồi trước giờ chơi". Người chơi và chủ sân đều nhận thông báo. |
| BR21e | Chính sách hủy và hạn gửi yêu cầu hủy được **hiện rõ ở màn hình xác nhận đặt sân** (người chơi phải đồng ý trước khi gửi) và ở chi tiết lịch đặt. Hệ thống **lưu lại chính sách tại thời điểm đặt** vào lịch đặt, nên chủ sân đổi chính sách sau đó không ảnh hưởng tới các lịch đã đặt. |
| BR21f | Mọi quy tắc hủy được kiểm tra ở **tầng service** ngay trước khi lưu, không chỉ dựa vào việc ẩn nút trên giao diện. Hệ thống lưu lịch sử từng yêu cầu hủy: lý do, người xử lý, kết quả, lý do từ chối, thời điểm gửi và thời điểm xử lý. |
| BR22 | Chủ sân và ADMIN hủy được lịch Chờ xác nhận, Đã xác nhận, Chờ duyệt hủy bất cứ lúc nào trước giờ kết thúc, **bắt buộc nhập lý do**; người chơi nhận thông báo. Lịch mà khách đã chuyển tiền bị **chủ sân hoặc ADMIN chủ động hủy** thì phải **hoàn 100%** số tiền đã nhận. |
| BR23 | **Dịch vụ bán tại sân, thu tiền ngay khi bán** (tiền mặt / chuyển khoản), không gộp vào tiền sân đã trả trước. Chỉ bán cho lịch **Đã xác nhận** hoặc **Hoàn thành** trong ngày chơi; số lượng phải > 0 và không vượt quá tồn kho; bán thì trừ tồn kho. Bán nhầm thì chủ sân **hủy phiếu bán** trong ngày, cộng lại tồn kho. |
| BR24 | **Số tiền phải trả trước** = tổng tiền sân của lịch đặt (BR16); với lịch cố định là tổng tiền cả gói (BR31). |
| BR24a | **Trạng thái thanh toán** tách riêng khỏi trạng thái lịch đặt: **Khách báo đã chuyển** (lịch Chờ xác nhận) → **Đã thanh toán** (chủ sân xác nhận) → **Đã hoàn tiền một phần / Đã hoàn tiền toàn bộ**. Mỗi lần chủ sân xác nhận nhận tiền hoặc ghi nhận hoàn tiền được lưu thành một giao dịch: loại (thu / hoàn), số tiền, phương thức, thời điểm, người ghi nhận. |
| BR24b | **Hoàn tiền khi chủ sân đồng ý yêu cầu hủy:** chủ sân nhập số tiền hoàn, từ 0 đến số tiền khách đã trả, mặc định bằng số đã trả. Số tiền hoàn hiện cho người chơi trong chi tiết lịch đặt và thông báo. |
| BR24c | Lịch bị hủy hoặc bị từ chối mà khách **đã chuyển tiền** thì chủ sân phải **ghi nhận hoàn tiền**. Việc chuyển tiền hoàn thực hiện ngoài phần mềm. |
| BR25 | **Doanh thu** = tiền sân đã thu − tiền đã hoàn + tiền dịch vụ đã bán, tính theo **ngày chơi**. Lịch Chờ xác nhận chưa được tính. |

### 5.5. Đánh giá, thông báo
| Mã | Quy tắc |
|---|---|
| BR26 | Chỉ đánh giá được lịch đặt **Hoàn thành** của chính mình, trong vòng 7 ngày sau giờ chơi; mỗi lịch đặt đánh giá **một lần** (lịch cố định: đánh giá một lần cho cả gói, sau khi có ít nhất một buổi Hoàn thành); điểm từ 1 đến 5; nhận xét tối đa 500 ký tự |
| BR27 | Hệ thống tự tạo thông báo khi: có lịch đặt mới (vãng lai hoặc cố định) chờ xác nhận thanh toán (gửi chủ sân); chủ sân **xác nhận đã nhận tiền**, lịch bị từ chối, bị hủy, **tự hủy do chủ sân chưa xác nhận**, một buổi cố định bị chủ sân hủy, **được hoàn tiền** (gửi người chơi); người chơi **gửi yêu cầu hủy** (gửi chủ sân); yêu cầu hủy được **đồng ý / bị từ chối / hết hạn xử lý** (gửi người chơi); tài khoản chủ sân được duyệt hoặc bị từ chối; có đánh giá mới (gửi chủ sân) |

---

## 6. Vòng đời trạng thái

### 6.1. Tài khoản
```mermaid
stateDiagram-v2
    [*] --> PENDING: Chủ sân đăng ký
    [*] --> ACTIVE: Người chơi đăng ký
    PENDING --> ACTIVE: ADMIN duyệt
    PENDING --> REJECTED: ADMIN từ chối
    ACTIVE --> LOCKED: ADMIN khóa
    LOCKED --> ACTIVE: ADMIN mở khóa
```

### 6.2. Cụm sân và sân
| Đối tượng | Trạng thái | Ý nghĩa |
|---|---|---|
| Cụm sân | ACTIVE / INACTIVE / LOCKED | Hoạt động / Chủ sân cho ngừng hoạt động / ADMIN khóa |
| Sân | ACTIVE / MAINTENANCE / INACTIVE | Hoạt động / Đang bảo trì (tạm không cho đặt) / Ngừng hoạt động |

### 6.3. Lịch đặt
```mermaid
stateDiagram-v2
    [*] --> PENDING: Người chơi bấm "Tôi đã chuyển tiền"
    [*] --> CONFIRMED: Chủ sân đặt hộ, thu tiền ngay
    PENDING --> CONFIRMED: Chủ sân xác nhận đã nhận đủ tiền
    PENDING --> REJECTED: Chủ sân từ chối, không nhận được / thiếu tiền
    PENDING --> CANCELLED: Chủ sân, ADMIN hủy / đến giờ chơi chưa xác nhận
    CONFIRMED --> CANCEL_REQUESTED: Người chơi gửi yêu cầu hủy (trong hạn)
    CANCEL_REQUESTED --> CANCELLED: Chủ sân đồng ý hủy, ghi nhận hoàn tiền
    CANCEL_REQUESTED --> CONFIRMED: Chủ sân từ chối / không xử lý trước giờ chơi
    CONFIRMED --> CANCELLED: Chủ sân, ADMIN hủy kèm lý do, hoàn 100%
    CONFIRMED --> COMPLETED: Tự động khi qua giờ kết thúc
    COMPLETED --> [*]
```

Sơ đồ áp dụng cho lịch vãng lai và cho **từng buổi** của lịch cố định; riêng bước PENDING → CONFIRMED / REJECTED của lịch cố định áp dụng cho **cả gói cùng lúc** (BR32).

Trạng thái **thanh toán** (Khách báo đã chuyển / Đã thanh toán / Đã hoàn tiền một phần / Đã hoàn tiền toàn bộ) được quản lý riêng, không nằm trong sơ đồ này (BR24a).

| Trạng thái | Hiển thị | Màu trên lưới | Chiếm sân? |
|---|---|---|:---:|
| PENDING | Chờ xác nhận | Vàng | Có |
| CONFIRMED | Đã xác nhận (đặt thành công) | Đỏ; buổi cố định có thêm nhãn **"CĐ"** | Có |
| CANCEL_REQUESTED | Chờ duyệt hủy | Cam | Có |
| COMPLETED | Hoàn thành | (khung giờ đã qua, gạch chéo) | |
| REJECTED / CANCELLED | Bị từ chối / Đã hủy | (không hiển thị, ô trở lại Trống) | Không |
| (khóa khung giờ) | Khóa | Xám | Có |
| (đã qua hoặc ngoài giờ mở cửa) | Không thể đặt | Gạch chéo | |
| (còn trống) | Trống | Trắng | |

---

## 7. Yêu cầu kiểm tra dữ liệu
| Dữ liệu | Ràng buộc | Thông báo khi sai (ví dụ) |
|---|---|---|
| Trường bắt buộc | Không để trống, không chỉ có khoảng trắng | "Vui lòng nhập họ tên" |
| Số điện thoại | 10 chữ số, bắt đầu bằng 0 | "Số điện thoại không hợp lệ" |
| Email | Đúng định dạng email, duy nhất | "Email đã được sử dụng" |
| Tên đăng nhập, mật khẩu | Theo BR01, BR02 | "Mật khẩu phải có ít nhất 6 ký tự, gồm chữ và số" |
| Năm sinh | Từ 1930 đến năm hiện tại − 5 | |
| Giá, đơn giá dịch vụ | Số nguyên dương, tối đa 100.000.000 | "Giá phải lớn hơn 0" |
| Số lượng, tồn kho | Số nguyên ≥ 0 (bán: > 0 và ≤ tồn kho) | "Chỉ còn 5 chai trong kho" |
| Số giờ gửi yêu cầu hủy trước (N) | Số nguyên 1–72, chỉ bắt buộc khi chọn chính sách "Nhận yêu cầu hủy trước N giờ" | |
| Lý do hủy / lý do từ chối | Bắt buộc, 5–255 ký tự | "Vui lòng nhập lý do" |
| Số tài khoản ngân hàng | 6–20 chữ số; bắt buộc trước khi cụm sân nhận lịch đặt | "Cụm sân chưa có thông tin nhận tiền" |
| Lịch cố định | Chọn ít nhất 1 thứ trong tuần; số tuần 4–12; còn ≥ 4 buổi sau khi bỏ buổi trùng | "Lịch cố định phải có ít nhất 4 buổi" |
| Giá cố định | Như giá, và không lớn hơn giá vãng lai | "Giá cố định không được cao hơn giá vãng lai" |
| Số tiền hoàn | Từ 0 đến số tiền khách đã trả | "Số tiền hoàn vượt quá số tiền đã thanh toán" |
| Giờ | Định dạng HH:mm, khớp mốc khung giờ | |
| Độ dài chuỗi | Họ tên ≤ 100, tên cụm sân ≤ 150, địa chỉ ≤ 255, ghi chú ≤ 500 ký tự | |
| Khóa trùng | Tên đăng nhập, email, tên môn, tên sân trong cụm | "Tên sân đã tồn tại trong cụm sân này" |

Mọi lỗi được báo bằng hộp thoại (`JOptionPane`) hoặc dòng chữ đỏ ngay dưới ô nhập, chỉ rõ trường sai và cách sửa.

---

## 8. Yêu cầu phi chức năng
| Nhóm | Yêu cầu |
|---|---|
| **Giao diện** | Thống nhất màu sắc, font, khoảng cách; có tiêu đề và biểu tượng chương trình; có menu hoặc thanh điều hướng; nút có biểu tượng; phím tắt cho thao tác chính (Ctrl+N thêm mới, Ctrl+S lưu, F5 làm mới, Delete xóa); co giãn theo kích thước cửa sổ; hỗ trợ sáng/tối |
| **Bảng dữ liệu** | `JTable` có tiêu đề cột, căn số sang phải, định dạng tiền `120.000 đ` và ngày `dd/MM/yyyy`; chọn một dòng để sửa hoặc xóa; tự làm mới sau khi thêm, sửa, xóa |
| **Xác nhận** | Hộp thoại xác nhận trước mọi thao tác xóa, ngừng hoạt động, khóa, hủy |
| **Bảo mật** | Mật khẩu băm BCrypt; mọi câu SQL có tham số dùng `PreparedStatement` (chống SQL Injection); kiểm tra quyền ở **tầng service**, không chỉ ẩn nút trên giao diện |
| **Toàn vẹn dữ liệu** | Khóa chính, khóa ngoại, ràng buộc duy nhất trong CSDL; thao tác ghi nhiều bảng (đặt sân, đặt lịch cố định nhiều buổi, xác nhận thanh toán, hủy kèm hoàn tiền, bán dịch vụ) dùng **transaction** |
| **Xử lý lỗi** | Không kết nối được CSDL, dữ liệu sai, trùng khóa, không tìm thấy, lỗi truy vấn: hiện thông báo dễ hiểu, ghi log, chương trình **không bị thoát đột ngột** |
| **Tài nguyên** | Đóng `Connection`, `PreparedStatement`, `ResultSet` bằng `try-with-resources` |
| **Hiệu năng** | Truy vấn thường dùng có index; tác vụ CSDL lâu chạy ngoài luồng giao diện (`SwingWorker`) để giao diện không bị đơ |
| **Mã nguồn** | Lớp `PascalCase`, biến/phương thức `camelCase`, bảng/cột `snake_case` tiếng Anh; không viết SQL trong lớp giao diện; chú thích ở các đoạn quan trọng |
| **Triển khai** | Chạy được bằng một file `.jar` sau khi tạo CSDL từ file `.sql`; cấu hình kết nối trong `db.properties` |

---

## 9. Đối chiếu với yêu cầu của đề bài
| Yêu cầu của đề | Đáp ứng |
|---|---|
| Java, Swing, MySQL, JDBC | Mục 2 |
| Ứng dụng desktop chạy độc lập, dữ liệu lưu trong CSDL | Mục 8, Triển khai |
| Cửa sổ chính, tiêu đề, icon, menu/toolbar, nút rõ ràng, vùng nhập, JTable, JOptionPane, xác nhận xóa | Mục 8 |
| Khuyến khích: màu sắc hài hòa, icon cho nút, phím tắt, co giãn | Mục 8, F09 |
| ≥ 4 bảng, khóa chính, khóa ngoại, dữ liệu mẫu | [Thiết kế CSDL](02_thiet_ke_csdl.md): 17 bảng |
| Đăng nhập: kiểm tra tài khoản, báo sai, chỉ vào khi đúng | F01 |
| Khuyến khích: phân quyền, đổi mật khẩu, hiện người đăng nhập | Mục 3, F05, thanh trạng thái |
| CRUD đầy đủ + làm mới biểu mẫu | A01, A03, O01–O04, O08, O10 |
| Tìm kiếm ≥ 1 tiêu chí (khuyến khích: kết hợp, gần đúng) | A03, A05, O08, U01: nhiều điều kiện, tìm gần đúng |
| Kiểm tra dữ liệu | Mục 5, Mục 7 |
| PreparedStatement, đóng tài nguyên | Mục 8 |
| Xử lý ngoại lệ | Mục 8 |
| Tổ chức mã nguồn phân lớp, không viết SQL trong giao diện | Mục 2, Mục 8 |
| Chức năng mở rộng | Phân quyền 3 vai trò, mã hóa mật khẩu, thống kê + biểu đồ, đánh giá, thông báo, giao diện sáng/tối, đặt lịch cố định |

---

## 10. Giả định
1. Mỗi cụm sân có **cùng giờ mở/đóng cửa cho mọi ngày** trong tuần.
2. Bảng giá chia **hai nhóm ngày**: T2–T6 và T7–CN. Ngày lễ tính như ngày thường.
3. Lịch cố định chỉ được hưởng **giá cố định** trong bảng giá, không có giảm giá nào khác. Người chơi không chuyển được lịch vãng lai thành lịch cố định và ngược lại.
4. Người chơi **không tự đổi giờ** lịch đã đặt; muốn đổi thì hủy (lịch đã xác nhận phải được chủ sân duyệt) rồi đặt lại.
5. Chủ sân và nhân viên đứng quầy **dùng chung** tài khoản OWNER.
6. Phần mềm không gửi email hay SMS; mọi thông báo hiển thị trong ứng dụng.
7. Phần mềm không có tiến trình chạy ngầm. Các thay đổi theo thời gian (BR19 hết giờ mà chưa xác nhận, BR19a tự hoàn thành, BR21d yêu cầu hủy hết hạn xử lý) được hệ thống kiểm tra và cập nhật **mỗi khi tải danh sách lịch đặt hoặc lưới sân**, và định kỳ khi ứng dụng đang mở.
8. Phần mềm **không kết nối ngân hàng**. Chủ sân tự kiểm tra tài khoản ngân hàng (app ngân hàng, sao kê) rồi bấm xác nhận đã nhận tiền; tiền hoàn cũng do chủ sân tự chuyển rồi ghi nhận lại.
