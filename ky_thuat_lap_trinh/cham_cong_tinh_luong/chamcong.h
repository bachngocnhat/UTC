/*
 * chamcong.h
 * ------------------------------------------------------------
 * Khai báo các thao tác trên DANH SÁCH LIÊN KẾT ĐƠN chứa dữ liệu
 * chấm công của từng nhân viên.
 *
 * Đặc điểm quan trọng:
 *   - Danh sách chấm công của mỗi nhân viên luôn được SẮP TĂNG DẦN
 *     theo ngày -> khi in ra, các ngày tự động theo thứ tự từ sớm
 *     đến muộn, không cần sắp lại.
 * ------------------------------------------------------------
 */
#ifndef CHAMCONG_H
#define CHAMCONG_H

#include "kieudulieu.h"

/* ---------- Thao tác trên danh sách liên kết ---------- */
ChamCong *taoChamCong(Ngay n, float gioLam, float gioThem); /* Cấp phát 1 nút */
ChamCong *timChamCong(ChamCong *head, Ngay n);              /* Tìm theo ngày  */
void      chenChamCong(ChamCong **head, ChamCong *moi);     /* Chèn giữ sắp   */
void      giaiPhongCC(ChamCong *head);                      /* Giải phóng DS  */
int       demBanGhi(ChamCong *head);                        /* Đếm số nút     */

/* ---------- Chức năng trên menu ---------- */
void chamCongTheoNgay(DanhSachNV *d);   /* F2.1 Chấm công cho 1 nhân viên */

#endif
