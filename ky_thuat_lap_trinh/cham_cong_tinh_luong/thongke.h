/*
 * thongke.h
 * ------------------------------------------------------------
 * Khai báo các hàm ĐỆ QUY tính giờ công và chức năng thống kê
 * giờ công theo tháng.
 *
 * Cả 3 hàm đệ quy đều nhận con trỏ p tới 1 nút của danh sách liên
 * kết chấm công, và chỉ cộng những nút thuộc đúng tháng/năm cần tính.
 * ------------------------------------------------------------
 */
#ifndef THONGKE_H
#define THONGKE_H

#include "kieudulieu.h"

/* ---------- Hàm đệ quy duyệt danh sách liên kết chấm công ---------- */
float tongGioThang(ChamCong *p, int thang, int nam);  /* Giờ làm + giờ OT */
float tongOTThang(ChamCong *p, int thang, int nam);   /* Chỉ giờ OT       */
float demCongThang(ChamCong *p, int thang, int nam);  /* Số công (gioLam/8) */

/* ---------- Chức năng trên menu ---------- */
void thongKeGioCong(DanhSachNV *d);   /* F4.1 Thống kê giờ công cả công ty */

#endif
