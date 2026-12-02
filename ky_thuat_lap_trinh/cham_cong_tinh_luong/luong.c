/*
 * luong.c
 * ------------------------------------------------------------
 * Cài đặt các chức năng TÍNH LƯƠNG.
 *
 * CÔNG THỨC:
 *   donGiaNgay = luongCoBan / 26          (26 = CONG_CHUAN)
 *   donGiaGio  = donGiaNgay / 8           (8  = GIO_CHUAN)
 *   Luong      = donGiaNgay * soCong + donGiaGio * 1.5 * gioOT
 *
 * VÍ DỤ: lương cơ bản 7.800.000, đi làm 23 công, 10 giờ OT
 *   donGiaNgay = 7.800.000 / 26 = 300.000
 *   donGiaGio  = 300.000 / 8    = 37.500
 *   Luong      = 300.000 * 23 + 37.500 * 1.5 * 10
 *              = 6.900.000 + 562.500 = 7.462.500 VND
 *
 * Lưu ý: số công có thể là số lẻ (VD 20.5) vì làm nửa ngày = 0.5 công.
 * ------------------------------------------------------------
 */
#include <stdio.h>
#include "luong.h"
#include "nhanvien.h"
#include "thongke.h"     /* demCongThang, tongOTThang (đệ quy) */
#include "tienich.h"

/*
 * tinhLuong: tính lương thực nhận của 1 nhân viên trong tháng.
 *   - Dùng double cho tiền để giảm sai số làm tròn (float chỉ có
 *     ~7 chữ số có nghĩa, không đủ cho số tiền hàng triệu có lẻ).
 *   - Tách hàm riêng để TÁI SỬ DỤNG trong bảng lương (inBangLuong).
 */
double tinhLuong(NhanVien *nv, int thang, int nam) {
    double donGiaNgay = nv->luongCoBan / CONG_CHUAN;
    double donGiaGio = donGiaNgay / GIO_CHUAN;
    float soCong = demCongThang(nv->dsChamCong, thang, nam);
    float gioOT = tongOTThang(nv->dsChamCong, thang, nam);

    return donGiaNgay * soCong + donGiaGio * HE_SO_OT * gioOT;
}

/* ================== F3.1 LƯƠNG 1 NHÂN VIÊN ================== */
/*
 * In PHIẾU LƯƠNG chi tiết: hiển thị từng bước trung gian (đơn giá ngày,
 * đơn giá giờ, lương theo công, lương OT) để người xem kiểm tra được
 * cách tính. Vì cần các giá trị trung gian nên tính lại tại đây thay
 * vì chỉ gọi tinhLuong (hàm đó chỉ trả về tổng).
 */
void inLuongMotNV(DanhSachNV *d) {
    int viTri, thang, nam;
    NhanVien *nv;
    double donGiaNgay, donGiaGio, luongCong, luongOT;
    float soCong, gioOT;

    printf("\n----- TINH LUONG 1 NHAN VIEN -----\n");
    viTri = chonNV(d);
    if (viTri == -1) return;
    nv = &d->ds[viTri];
    nhapThangNam(&thang, &nam);   /* Truyền địa chỉ để hàm ghi kết quả vào */

    donGiaNgay = nv->luongCoBan / CONG_CHUAN;
    donGiaGio = donGiaNgay / GIO_CHUAN;
    soCong = demCongThang(nv->dsChamCong, thang, nam);
    gioOT = tongOTThang(nv->dsChamCong, thang, nam);
    luongCong = donGiaNgay * soCong;
    luongOT = donGiaGio * HE_SO_OT * gioOT;

    /* %02d: in số nguyên đủ 2 chữ số, thiếu thì thêm 0 phía trước (VD 05) */
    printf("\nPHIEU LUONG THANG %02d/%04d\n", thang, nam);
    printf("Nhan vien        : %s - %s\n", nv->maNV, nv->hoTen);
    printf("Phong ban        : %s\n", nv->phongBan);
    printf("Chuc vu          : %s\n", nv->chucVu);
    printf("----------------------------------------\n");
    printf("Luong co ban     : %15.0f VND\n", nv->luongCoBan);
    printf("Don gia ngay     : %15.0f VND (= LCB / %d)\n", donGiaNgay, CONG_CHUAN);
    printf("Don gia gio      : %15.0f VND (= don gia ngay / %d)\n", donGiaGio, GIO_CHUAN);
    printf("So cong          : %15.2f\n", soCong);
    printf("Gio lam them     : %15.2f\n", gioOT);
    printf("----------------------------------------\n");
    printf("Luong theo cong  : %15.0f VND\n", luongCong);
    printf("Luong lam them   : %15.0f VND (he so %.1f)\n", luongOT, HE_SO_OT);
    printf("----------------------------------------\n");
    printf("THUC NHAN        : %15.0f VND\n", luongCong + luongOT);
}

/* ================== F3.2 BẢNG LƯƠNG THÁNG ================== */
/*
 * Duyệt toàn bộ mảng nhân viên, với mỗi người:
 *   - Gọi tinhLuong để lấy lương thực nhận.
 *   - Cộng dồn vào biến tong để in TỔNG QUỸ LƯƠNG cuối bảng.
 * Nhân viên không có chấm công trong tháng sẽ có lương = 0.
 */
void inBangLuong(DanhSachNV *d) {
    int thang, nam, i;
    NhanVien *nv;
    double luong, tong = 0;

    printf("\n----- BANG LUONG THANG -----\n");
    if (d->soLuong == 0) {
        printf("=> Danh sach nhan vien dang rong!\n");
        return;
    }
    nhapThangNam(&thang, &nam);

    printf("\nBANG LUONG THANG %02d/%04d\n", thang, nam);
    printf("%-8s %-25s %8s %8s %12s %14s\n",
           "Ma NV", "Ho ten", "So cong", "Gio OT", "Luong CB", "Thuc nhan");
    printf("--------------------------------------------------------------------------------\n");
    for (i = 0; i < d->soLuong; i++) {
        nv = &d->ds[i];
        luong = tinhLuong(nv, thang, nam);
        tong += luong;
        printf("%-8s %-25s %8.2f %8.2f %12.0f %14.0f\n",
               nv->maNV, nv->hoTen,
               demCongThang(nv->dsChamCong, thang, nam),
               tongOTThang(nv->dsChamCong, thang, nam),
               nv->luongCoBan, luong);
    }
    printf("--------------------------------------------------------------------------------\n");
    printf("%-66s %14.0f\n", "TONG CONG", tong);
}
