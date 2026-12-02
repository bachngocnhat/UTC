/*
 * tienich.h
 * ------------------------------------------------------------
 * KHAI BÁO các hàm TIỆN ÍCH dùng chung cho cả chương trình:
 *   - Xử lý chuỗi (xoá ký tự xuống dòng, chuyển chữ HOA).
 *   - Nhập dữ liệu từ bàn phím CÓ KIỂM TRA (chống nhập sai).
 *   - Xử lý ngày tháng (hợp lệ, so sánh, năm nhuận).
 *
 * Vì sao tách ra riêng?
 *   - Đây là các thao tác LẶP ĐI LẶP LẠI trong nhiều module khác
 *     (nhanvien, chamcong, luong...). Gom lại 1 nơi để TÁI SỬ DỤNG
 *     và dễ bảo trì.
 * ------------------------------------------------------------
 */
#ifndef TIENICH_H
#define TIENICH_H

#include "kieudulieu.h"   /* Cần kiểu Ngay */

/* ---------- Xử lý chuỗi ---------- */
void xoaXuongDong(char *s);     /* Xoá ký tự '\n' / '\r' ở cuối chuỗi    */
void chuHoa(char *s);           /* Đổi toàn bộ chuỗi sang chữ HOA        */

/* ---------- Nhập dữ liệu từ bàn phím (có xác thực) ---------- */
void   docDong(char *s, int kichThuoc);                  /* Đọc 1 dòng    */
void   nhapChuoi(const char *loiNhac, char *s, int kichThuoc);
int    nhapSoNguyen(const char *loiNhac, int min, int max);
double nhapSoThuc(const char *loiNhac, double min, double max);
int    hoiCoKhong(const char *loiNhac);                  /* y/n -> 1/0    */
void   tamDung(void);                                    /* Chờ Enter     */

/* ---------- Ngày tháng ---------- */
int  laNamNhuan(int nam);                /* 1 nếu là năm nhuận, 0 nếu không  */
int  soNgayTrongThang(int thang, int nam);
int  ngayHopLe(Ngay n);                  /* 1 nếu ngày tồn tại thật          */
int  soSanhNgay(Ngay a, Ngay b);         /* -1 / 0 / 1                       */
Ngay nhapNgay(const char *loiNhac);      /* Nhập dd/mm/yyyy, lặp đến khi OK  */
void nhapThangNam(int *thang, int *nam); /* Nhập cặp (tháng, năm)            */

#endif
