/*
 * main.c
 * CHƯƠNG TRÌNH QUẢN LÝ CHẤM CÔNG & TÍNH LƯƠNG NHÂN VIÊN
 *
 * Biên dịch: gcc -std=c99 -Wall -o chamcong *.c
 * Chạy:      ./chamcong   (Windows: chamcong.exe)
 *
 * CẤU TRÚC CHƯƠNG TRÌNH (chia module, mỗi module = 1 cặp .h/.c):
 *   kieudulieu.h  : hằng số + struct dùng chung
 *   tienich       : nhập liệu có kiểm tra, xử lý chuỗi, ngày tháng
 *   nhanvien      : quản lý nhân viên (MẢNG ĐỘNG)
 *   chamcong      : chấm công (DANH SÁCH LIÊN KẾT ĐƠN, sắp theo ngày)
 *   thongke       : các hàm ĐỆ QUY tính giờ công, số công
 *   luong         : tính lương
 *   tepdulieu     : lưu / đọc FILE VĂN BẢN, dữ liệu mẫu
 *   main.c        : menu điều khiển
 *
 * Lợi ích chia module: dễ đọc, dễ sửa, mỗi người trong nhóm làm 1 phần,
 * file .h là "giao diện", file .c là "cài đặt".
 *
 * Lệnh gcc *.c biên dịch TẤT CẢ file .c rồi LIÊN KẾT thành 1 file chạy.
 *   -std=c99 : dùng chuẩn C99;  -Wall : bật mọi cảnh báo.
 */
#include <stdio.h>
#include "kieudulieu.h"
#include "tienich.h"
#include "nhanvien.h"
#include "chamcong.h"
#include "luong.h"
#include "thongke.h"
#include "tepdulieu.h"

/*
 * Mọi menu đều dùng mẫu: do { in menu; nhập lựa chọn; switch } while (chon != 0)
 *   - do-while: menu luôn hiện ít nhất 1 lần trước khi kiểm tra điều kiện.
 *   - nhapSoNguyen(.., 0, N) đảm bảo lựa chọn hợp lệ nên switch không cần default.
 *   - Truyền con trỏ DanhSachNV *d (không truyền giá trị) để các hàm con
 *     sửa được danh sách GỐC và không phải copy cả struct.
 */

/* ================== 1. MENU NHÂN VIÊN ================== */
void menuNhanVien(DanhSachNV *d) {
    int chon;
    do {
        printf("\n========== QUAN LY NHAN VIEN ==========\n");
        printf("1. Them nhan vien\n");
        printf("2. Hien thi danh sach\n");
        printf("3. Sua thong tin nhan vien\n");
        printf("4. Xoa nhan vien\n");
        printf("0. Quay lai\n");
        chon = nhapSoNguyen("Chon: ", 0, 4);
        switch (chon) {
            case 1: themNV(d); break;
            case 2: hienThiDS(d); break;
            case 3: suaNV(d); break;
            case 4: xoaNV(d); break;
        }
        if (chon != 0) tamDung();
    } while (chon != 0);
}

/* ================== 3. MENU TÍNH LƯƠNG ================== */
void menuLuong(DanhSachNV *d) {
    int chon;
    do {
        printf("\n============== TINH LUONG =============\n");
        printf("1. Tinh luong 1 nhan vien\n");
        printf("2. Bang luong thang\n");
        printf("0. Quay lai\n");
        chon = nhapSoNguyen("Chon: ", 0, 2);
        switch (chon) {
            case 1: inLuongMotNV(d); break;
            case 2: inBangLuong(d); break;
        }
        if (chon != 0) tamDung();
    } while (chon != 0);
}

/* ================== 5. MENU FILE ================== */
void menuFile(DanhSachNV *d) {
    int chon, ketQua;
    do {
        printf("\n============= TEP DU LIEU =============\n");
        printf("1. Luu du lieu ra file %s\n", TEN_FILE);
        printf("2. Doc lai du lieu tu file %s\n", TEN_FILE);
        printf("3. Nap du lieu mau (15 nhan vien, thang 10/2026)\n");
        printf("0. Quay lai\n");
        chon = nhapSoNguyen("Chon: ", 0, 3);
        switch (chon) {
            case 1:
                if (luuTep(d, TEN_FILE)) printf("=> Da luu %d nhan vien vao file %s\n", d->soLuong, TEN_FILE);
                else printf("=> Loi: khong ghi duoc file %s!\n", TEN_FILE);
                break;
            case 2:
                /* Hỏi xác nhận vì đọc file sẽ GHI ĐÈ dữ liệu đang có trong RAM */
                if (!hoiCoKhong("Du lieu chua luu se bi mat. Tiep tuc? (y/n): ")) break;
                ketQua = docTep(d, TEN_FILE);
                if (ketQua == 1) printf("=> Da doc %d nhan vien tu file %s\n", d->soLuong, TEN_FILE);
                else if (ketQua == 0) printf("=> File %s khong ton tai!\n", TEN_FILE);
                else printf("=> File %s sai dinh dang!\n", TEN_FILE);
                break;
            case 3:
                if (!hoiCoKhong("Du lieu hien tai se bi thay the. Tiep tuc? (y/n): ")) break;
                napDuLieuMau(d);
                printf("=> Da nap %d nhan vien mau. Hay xem thong ke/luong cua thang 10/2026.\n", d->soLuong);
                break;
        }
        if (chon != 0) tamDung();
    } while (chon != 0);
}

/* ================== MENU CHÍNH ================== */
int main(void) {
    DanhSachNV d;          /* Biến cục bộ; bên trong có con trỏ tới mảng trên heap */
    int chon, ketQua;

    khoiTaoDS(&d);         /* Truyền địa chỉ &d để hàm khởi tạo được biến d */

    /* Tự động đọc dữ liệu khi khởi động */
    ketQua = docTep(&d, TEN_FILE);
    if (ketQua == 1) printf("Da doc %d nhan vien tu file %s\n", d.soLuong, TEN_FILE);
    else if (ketQua == 0) printf("Chua co file %s, bat dau voi danh sach rong.\n", TEN_FILE);
    else printf("File %s sai dinh dang, bat dau voi danh sach rong.\n", TEN_FILE);

    do {
        printf("\n=======================================\n");
        printf("  QUAN LY CHAM CONG & TINH LUONG\n");
        printf("=======================================\n");
        printf("1. Quan ly nhan vien\n");
        printf("2. Cham cong theo ngay\n");
        printf("3. Tinh luong\n");
        printf("4. Thong ke gio cong theo thang\n");
        printf("5. Tep du lieu\n");
        printf("0. Thoat\n");
        chon = nhapSoNguyen("Chon: ", 0, 5);
        switch (chon) {
            case 1: menuNhanVien(&d); break;
            case 2: chamCongTheoNgay(&d); tamDung(); break;
            case 3: menuLuong(&d); break;
            case 4: thongKeGioCong(&d); tamDung(); break;
            case 5: menuFile(&d); break;
        }
    } while (chon != 0);

    if (hoiCoKhong("Luu du lieu truoc khi thoat? (y/n): ")) {
        if (luuTep(&d, TEN_FILE)) printf("=> Da luu vao file %s\n", TEN_FILE);
        else printf("=> Loi: khong ghi duoc file!\n");
    }

    /* Giải phóng toàn bộ bộ nhớ đã cấp phát động (mảng + các danh sách
       liên kết) -> không bị rò rỉ bộ nhớ (memory leak) */
    giaiPhongDS(&d);
    printf("Tam biet!\n");
    return 0;
}
