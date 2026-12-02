/*
 * luong.h
 * ------------------------------------------------------------
 * Khai báo các hàm TÍNH LƯƠNG nhân viên theo tháng.
 * Số công và giờ OT được lấy từ các hàm đệ quy trong thongke.h.
 * ------------------------------------------------------------
 */
#ifndef LUONG_H
#define LUONG_H

#include "kieudulieu.h"

/* Trả về lương thực nhận của nhân viên nv trong tháng/năm cho trước */
double tinhLuong(NhanVien *nv, int thang, int nam);

/* ---------- Chức năng trên menu ---------- */
void inLuongMotNV(DanhSachNV *d);       /* F3.1 In phiếu lương 1 nhân viên */
void inBangLuong(DanhSachNV *d);        /* F3.2 In bảng lương cả công ty   */

#endif
