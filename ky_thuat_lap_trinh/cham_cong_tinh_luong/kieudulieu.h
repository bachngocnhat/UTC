/*
 * kieudulieu.h
 * ------------------------------------------------------------
 * File HEADER khai báo các HẰNG SỐ và KIỂU DỮ LIỆU dùng chung
 * cho toàn bộ chương trình.
 *
 * Vì sao tách ra file .h riêng?
 *   - Tránh lặp code: nhiều file .c cùng cần biết cấu trúc NhanVien,
 *     ChamCong, ... nên gom chung ở 1 nơi.
 *   - Các file khác chỉ cần #include "kieudulieu.h" là dùng được,
 *     khi muốn sửa cấu trúc thì chỉ sửa ở 1 chỗ duy nhất.
 * ------------------------------------------------------------
 */

/*
 * Cặp #ifndef ... #define ... #endif gọi là "include guard".
 * Mục đích: tránh lỗi KHAI BÁO LẠI (redefinition) khi 1 file .h
 * vô tình được #include nhiều lần (do include lồng nhau).
 *   - Lần đầu include: KIEUDULIEU_H chưa có -> định nghĩa và biên dịch.
 *   - Những lần sau: KIEUDULIEU_H đã có -> trình biên dịch BỎ QUA
 *     toàn bộ nội dung bên trong.
 */
#ifndef KIEUDULIEU_H
#define KIEUDULIEU_H

/* ---------- Hằng số (dùng #define của tiền xử lý) ----------
 *
 * Tại sao dùng #define mà không dùng biến?
 *   - #define là HẰNG SỐ compile-time: trước khi biên dịch, mọi nơi
 *     xuất hiện tên hằng sẽ bị thay thế bằng giá trị cụ thể.
 *   - Không chiếm bộ nhớ như biến, không ai có thể vô tình thay đổi.
 *   - Dễ CẤU HÌNH LẠI: sau này muốn đổi công chuẩn từ 26 -> 24
 *     thì chỉ cần sửa 1 dòng, không phải tìm khắp code.
 */
#define CONG_CHUAN    26    /* Số công chuẩn trong 1 tháng (ngày làm việc) */
#define GIO_CHUAN     8     /* Số giờ làm chuẩn trong 1 ngày               */
#define HE_SO_OT      1.5   /* Hệ số lương làm thêm giờ (OT = overtime)     */
#define GIO_OT_TOI_DA 16    /* Số giờ làm thêm tối đa cho phép trong 1 ngày */

#define TEN_FILE "dulieu.txt" /* Tên file văn bản dùng để lưu dữ liệu */

/* ---------- Các kiểu dữ liệu tự định nghĩa (struct) ---------- */

/*
 * Kiểu Ngay: gom 3 số nguyên ngay/thang/nam thành 1 "gói" duy nhất.
 *
 * Vì sao dùng struct?
 *   - Thay vì truyền 3 tham số (ngay, thang, nam) khắp nơi,
 *     ta truyền 1 biến kiểu Ngay -> code gọn, ít lỗi hơn.
 *   - typedef giúp sau này gọi "Ngay n;" thay vì "struct Ngay n;".
 */
typedef struct {
    int ngay;      /* Ngày trong tháng:  1..31  */
    int thang;     /* Tháng trong năm:   1..12  */
    int nam;       /* Năm (ví dụ 2026)         */
} Ngay;

/*
 * Kiểu ChamCong: MỘT NÚT của DANH SÁCH LIÊN KẾT ĐƠN (singly linked list).
 *
 * Vì sao dùng danh sách liên kết (không dùng mảng)?
 *   - Mỗi nhân viên có số ngày chấm công khác nhau, không biết trước ->
 *     dùng mảng sẽ rất lãng phí hoặc thiếu chỗ.
 *   - Danh sách liên kết cấp phát động từng nút khi cần (malloc),
 *     xoá nút nào thì giải phóng nút đó (free) -> tiết kiệm bộ nhớ.
 *   - Chèn / xoá 1 nút chỉ cần thay đổi vài con trỏ, không phải dịch
 *     hàng loạt phần tử như mảng.
 *
 * Chú ý: struct phải tự tham chiếu được chính nó qua CON TRỎ
 *        (struct ChamCong *next) nên BẮT BUỘC phải có tên "struct ChamCong"
 *        chứ không được chỉ có typedef (vì tại thời điểm đang khai báo,
 *        typedef ChamCong chưa tồn tại).
 */
typedef struct ChamCong {
    Ngay  ngay;              /* Ngày của bản ghi chấm công                */
    float gioLam;            /* Số giờ làm chính trong ngày (0.5 - 8)     */
    float gioThem;           /* Số giờ làm thêm giờ - OT (0 - 16)         */
    struct ChamCong *next;   /* Con trỏ tới NÚT KẾ TIẾP; NULL nếu hết DS  */
} ChamCong;

/*
 * Kiểu NhanVien: thông tin đầy đủ về 1 nhân viên.
 *
 * Trường dsChamCong là CON TRỎ đầu (head) của danh sách liên kết
 * chứa toàn bộ bản ghi chấm công của nhân viên đó.
 *   - NULL nghĩa là nhân viên chưa có bản ghi nào.
 */
typedef struct {
    char   maNV[10];         /* Mã nhân viên (VD: "NV001"), tối đa 9 ký tự */
    char   hoTen[50];        /* Họ tên đầy đủ                              */
    char   phongBan[30];     /* Tên phòng ban                              */
    char   chucVu[30];       /* Chức vụ                                    */
    double luongCoBan;       /* Lương cơ bản / tháng (VND) - dùng double
                                vì giá trị lớn, cần độ chính xác cao       */
    ChamCong *dsChamCong;    /* Con trỏ đầu danh sách chấm công            */
} NhanVien;

/*
 * Kiểu DanhSachNV: danh sách tất cả nhân viên, cài đặt bằng MẢNG ĐỘNG.
 *
 * Vì sao dùng mảng động chứ không dùng danh sách liên kết?
 *   - Mảng cho phép TRUY CẬP NGẪU NHIÊN d->ds[i] rất nhanh (O(1)) ->
 *     thuận tiện khi hiển thị danh sách, in bảng lương.
 *   - Số nhân viên không quá lớn, ít khi thêm/xoá giữa chừng.
 *
 * "Mảng động" = cấp phát bằng malloc, khi đầy thì realloc để tăng kích
 *               thước -> vừa linh hoạt vừa truy cập nhanh như mảng tĩnh.
 */
typedef struct {
    NhanVien *ds;            /* Con trỏ tới vùng nhớ chứa mảng nhân viên    */
    int soLuong;             /* Số nhân viên HIỆN CÓ trong mảng             */
    int sucChua;             /* Sức chứa TỐI ĐA hiện tại (số ô đã cấp phát) */
} DanhSachNV;

#endif /* KIEUDULIEU_H */
