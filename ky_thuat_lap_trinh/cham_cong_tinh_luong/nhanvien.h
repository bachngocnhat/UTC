/*
 * nhanvien.h
 * ------------------------------------------------------------
 * Khai báo các hàm QUẢN LÝ DANH SÁCH NHÂN VIÊN.
 *
 * Danh sách cài đặt bằng MẢNG ĐỘNG (xem DanhSachNV trong kieudulieu.h):
 *   - Khi đầy, dung lượng được GẤP ĐÔI bằng realloc -> amortized O(1)
 *     cho thao tác thêm phần tử ở cuối.
 * ------------------------------------------------------------
 */
#ifndef NHANVIEN_H
#define NHANVIEN_H

#include "kieudulieu.h"

/* ---------- Khởi tạo / giải phóng bộ nhớ ---------- */
void khoiTaoDS(DanhSachNV *d);       /* Cấp phát mảng ban đầu            */
void giaiPhongDS(DanhSachNV *d);     /* Giải phóng toàn bộ khi thoát     */
void xoaHetNV(DanhSachNV *d);        /* Xoá nội dung, giữ lại mảng       */

/* ---------- Hàm cơ bản dùng chung cho nhiều chức năng ---------- */
int  timViTriNV(DanhSachNV *d, const char *ma); /* Trả về chỉ số hoặc -1 */
int  themNVVaoDS(DanhSachNV *d, NhanVien nv);   /* 1 = OK, 0 = trùng mã  */
int  chonNV(DanhSachNV *d);          /* Hỏi mã & trả về vị trí trong DS  */
void inTieuDeNV(void);               /* In tiêu đề bảng                  */
void inMotNV(int stt, NhanVien *nv); /* In 1 dòng thông tin nhân viên    */

/* ---------- Các chức năng trên menu "Quản lý nhân viên" ---------- */
void themNV(DanhSachNV *d);       /* F1.1 Thêm nhân viên mới             */
void hienThiDS(DanhSachNV *d);    /* F1.2 Hiển thị toàn bộ danh sách     */
void suaNV(DanhSachNV *d);        /* F1.3 Sửa thông tin                  */
void xoaNV(DanhSachNV *d);        /* F1.4 Xoá nhân viên                  */

#endif
