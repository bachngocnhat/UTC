/*
 * tepdulieu.h
 * ------------------------------------------------------------
 * Khai báo các hàm LƯU / ĐỌC dữ liệu ra FILE VĂN BẢN và nạp dữ liệu mẫu.
 *
 * Vì sao cần file?  Dữ liệu trong RAM (mảng động, danh sách liên kết)
 * sẽ MẤT khi chương trình kết thúc. Ghi ra file để lần chạy sau đọc lại.
 * ------------------------------------------------------------
 */
#ifndef TEPDULIEU_H
#define TEPDULIEU_H

#include "kieudulieu.h"

int  luuTep(DanhSachNV *d, const char *tenFile);   /* F5.1: 1 = OK, 0 = lỗi             */
int  docTep(DanhSachNV *d, const char *tenFile);   /* F5.2: 1 = OK, 0 = không có file,
                                                            -1 = sai định dạng         */
void napDuLieuMau(DanhSachNV *d);                  /* F5.3: 15 NV mẫu tháng 10/2026     */

#endif
