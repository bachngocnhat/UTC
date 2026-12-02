/*
 * nhanvien.c
 * ------------------------------------------------------------
 * Cài đặt các chức năng QUẢN LÝ NHÂN VIÊN trên mảng động.
 *
 * Các chức năng chính:
 *   F1.1 themNV     - Thêm nhân viên mới (kiểm tra trùng mã)
 *   F1.2 hienThiDS  - Hiển thị danh sách dạng bảng
 *   F1.3 suaNV      - Sửa từng trường thông tin
 *   F1.4 xoaNV      - Xoá nhân viên và dồn mảng
 * ------------------------------------------------------------
 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include "nhanvien.h"
#include "chamcong.h"      /* Cần giaiPhongCC khi xoá nhân viên       */
#include "tienich.h"

/* ================== KHỞI TẠO / GIẢI PHÓNG ================== */

/*
 * khoiTaoDS: khởi tạo danh sách rỗng, cấp phát bộ nhớ ban đầu 10 ô.
 *
 * Giải thích malloc:
 *   - malloc(n * sizeof(T)) xin cấp n ô kiểu T liên tiếp trên HEAP.
 *   - Trả về CON TRỎ void* -> ép kiểu về (NhanVien *).
 *   - Trả về NULL nếu hết bộ nhớ -> PHẢI kiểm tra, không thì chương
 *     trình sẽ bị crash khi truy cập.
 */
void khoiTaoDS(DanhSachNV *d) {
    d->soLuong = 0;
    d->sucChua = 10;
    d->ds = (NhanVien *)malloc(d->sucChua * sizeof(NhanVien));
    if (d->ds == NULL) {
        printf("Loi: khong du bo nho!\n");
        exit(1);                        /* Thoát với mã lỗi */
    }
}

/*
 * xoaHetNV: xoá nội dung danh sách (các nhân viên) nhưng GIỮ lại
 *           mảng động -> dùng khi "nạp dữ liệu mới" (đọc file, nạp mẫu).
 *
 * Quan trọng: mỗi nhân viên có 1 danh sách liên kết chấm công riêng,
 * phải giải phóng trước bằng giaiPhongCC, nếu không sẽ BỊ RÒ BỘ NHỚ
 * (memory leak) - các nút chấm công vẫn chiếm chỗ trên heap.
 */
void xoaHetNV(DanhSachNV *d) {
    int i;
    for (i = 0; i < d->soLuong; i++) {
        giaiPhongCC(d->ds[i].dsChamCong);   /* Giải phóng DS liên kết */
        d->ds[i].dsChamCong = NULL;         /* Tránh con trỏ "treo"   */
    }
    d->soLuong = 0;
}

/*
 * giaiPhongDS: giải phóng TOÀN BỘ bộ nhớ khi chương trình thoát.
 *   - Giải phóng nội dung từng nhân viên (xoaHetNV).
 *   - Giải phóng bản thân mảng động (free(d->ds)).
 *   - Gán NULL để tránh dùng lại con trỏ đã giải phóng (dangling pointer).
 */
void giaiPhongDS(DanhSachNV *d) {
    xoaHetNV(d);
    free(d->ds);
    d->ds = NULL;
    d->sucChua = 0;
}

/* ================== HÀM CƠ BẢN ================== */

/*
 * timViTriNV: tìm KIẾM TUẦN TỰ theo mã nhân viên.
 *   - Trả về chỉ số nếu tìm thấy, -1 nếu không.
 *   - strcmp trả về 0 khi 2 chuỗi GIỐNG HỆT NHAU.
 *   - Độ phức tạp O(n) - đủ nhanh cho vài trăm nhân viên.
 */
int timViTriNV(DanhSachNV *d, const char *ma) {
    int i;
    for (i = 0; i < d->soLuong; i++) {
        if (strcmp(d->ds[i].maNV, ma) == 0) {
            return i;
        }
    }
    return -1;
}

/*
 * themNVVaoDS: thêm 1 nhân viên vào CUỐI mảng. Chiến thuật tăng dung
 *              lượng khi đầy = GẤP ĐÔI (doubling).
 *
 * Vì sao gấp đôi mà không tăng 1 ô?
 *   - Nếu tăng từng ô -> mỗi lần realloc đều copy toàn bộ mảng,
 *     tốn O(n^2) khi thêm n phần tử.
 *   - Gấp đôi -> trung bình O(1) cho mỗi lần thêm (amortized),
 *     tổng công việc chỉ ~2n.
 *
 * realloc hoạt động như sau:
 *   - Thử MỞ RỘNG vùng nhớ cũ nếu có chỗ trống phía sau.
 *   - Nếu không được: cấp phát vùng NHỚ MỚI lớn hơn, COPY dữ liệu cũ,
 *     rồi giải phóng vùng cũ.
 *   - Trả về NULL nếu hết bộ nhớ -> vùng cũ KHÔNG bị mất
 *     -> phải dùng biến tạm (mangMoi) để không đè mất d->ds.
 */
int themNVVaoDS(DanhSachNV *d, NhanVien nv) {
    if (timViTriNV(d, nv.maNV) != -1) {
        return 0;                       /* Đã tồn tại mã -> không thêm */
    }
    if (d->soLuong == d->sucChua) {     /* Mảng đã đầy -> phải mở rộng */
        int sucChuaMoi = d->sucChua * 2;
        NhanVien *mangMoi = (NhanVien *)realloc(d->ds,
                                                sucChuaMoi * sizeof(NhanVien));
        if (mangMoi == NULL) {
            printf("Loi: khong du bo nho!\n");
            return 0;
        }
        d->ds = mangMoi;
        d->sucChua = sucChuaMoi;
    }
    d->ds[d->soLuong] = nv;             /* Gán giá trị -> COPY STRUCT */
    d->soLuong++;
    return 1;
}

/*
 * chonNV: giao diện "hỏi mã -> trả về vị trí".
 * Dùng chung cho các chức năng: sửa, xoá, chấm công, tính lương...
 *
 * chuHoa(ma): chuẩn hoá mã về chữ HOA để người dùng gõ "nv001" hay
 *             "NV001" đều tìm được.
 */
int chonNV(DanhSachNV *d) {
    char ma[10];
    int viTri;
    if (d->soLuong == 0) {
        printf("=> Danh sach nhan vien dang rong!\n");
        return -1;
    }
    nhapChuoi("Nhap ma nhan vien: ", ma, sizeof(ma));
    chuHoa(ma);
    viTri = timViTriNV(d, ma);
    if (viTri == -1) {
        printf("=> Khong tim thay nhan vien co ma %s!\n", ma);
    }
    return viTri;
}

/*
 * In tiêu đề và 1 dòng dữ liệu của bảng NHÂN VIÊN.
 *
 * Giải thích printf("%-4s %-8s ...", ...):
 *   - %-4s  : in chuỗi, CĂN TRÁI trong 4 ký tự (nếu ngắn hơn thì thêm
 *             dấu cách phía sau).
 *   - %12.0f: in số thực, CĂN PHẢI trong 12 ký tự, không có số lẻ sau
 *             dấu chấm.
 * Mục đích: các cột thẳng hàng cho dễ nhìn.
 */
void inTieuDeNV(void) {
    printf("%-4s %-8s %-25s %-15s %-15s %12s\n",
           "STT", "Ma NV", "Ho ten", "Phong ban", "Chuc vu", "Luong CB");
    printf("-------------------------------------------------------------------------------------\n");
}

void inMotNV(int stt, NhanVien *nv) {
    printf("%-4d %-8s %-25s %-15s %-15s %12.0f\n",
           stt, nv->maNV, nv->hoTen, nv->phongBan, nv->chucVu, nv->luongCoBan);
}

/* ================== F1.1 THÊM NHÂN VIÊN ================== */
/*
 * Quy trình:
 *   1) Nhập mã NV, lặp lại nếu trùng mã đã có.
 *   2) Nhập các trường còn lại (họ tên, phòng ban, chức vụ, lương).
 *   3) Gán dsChamCong = NULL (chưa có chấm công nào).
 *   4) Gọi themNVVaoDS để bổ sung vào mảng.
 */
void themNV(DanhSachNV *d) {
    NhanVien nv;
    printf("\n----- THEM NHAN VIEN -----\n");

    /* Vòng lặp nhập mã đến khi KHÔNG trùng */
    while (1) {
        nhapChuoi("Ma nhan vien (VD: NV001): ", nv.maNV, sizeof(nv.maNV));
        chuHoa(nv.maNV);
        if (timViTriNV(d, nv.maNV) != -1) {
            printf("  -> Ma nhan vien da ton tai!\n");
        } else {
            break;
        }
    }
    nhapChuoi("Ho ten: ", nv.hoTen, sizeof(nv.hoTen));
    nhapChuoi("Phong ban: ", nv.phongBan, sizeof(nv.phongBan));
    nhapChuoi("Chuc vu: ", nv.chucVu, sizeof(nv.chucVu));
    nv.luongCoBan = nhapSoThuc("Luong co ban (VND): ", 1, 1000000000);
    nv.dsChamCong = NULL;   /* Nhân viên mới chưa có chấm công */

    if (themNVVaoDS(d, nv)) {
        printf("=> Them nhan vien thanh cong!\n");
    }
}

/* ================== F1.2 HIỂN THỊ DANH SÁCH ================== */
/*
 * Chỉ in thông tin cơ bản (không in chấm công) -> gọn và nhanh.
 * Để xem chấm công cụ thể, có menu Thống kê & Lương riêng.
 */
void hienThiDS(DanhSachNV *d) {
    int i;
    printf("\n----- DANH SACH NHAN VIEN (%d nguoi) -----\n", d->soLuong);
    if (d->soLuong == 0) {
        printf("Danh sach rong.\n");
        return;
    }
    inTieuDeNV();
    for (i = 0; i < d->soLuong; i++) {
        inMotNV(i + 1, &d->ds[i]);          /* i + 1: hiển thị STT từ 1 */
    }
}

/* ================== F1.3 SỬA THÔNG TIN ================== */
/*
 * Cho phép sửa TỪNG trường một. Không cho sửa Mã NV vì mã là KHOÁ
 * định danh - nếu đổi mã sẽ phá quan hệ với dữ liệu chấm công.
 *
 * nv = &d->ds[viTri]  -> con trỏ tới nhân viên trong mảng.
 *     Sửa qua con trỏ -> thay đổi TRỰC TIẾP dữ liệu, không cần copy.
 */
void suaNV(DanhSachNV *d) {
    int viTri, chon;
    NhanVien *nv;

    printf("\n----- SUA THONG TIN NHAN VIEN -----\n");
    viTri = chonNV(d);
    if (viTri == -1) return;                /* Không tìm thấy -> thoát */
    nv = &d->ds[viTri];

    do {
        printf("\nThong tin hien tai:\n");
        inTieuDeNV();
        inMotNV(viTri + 1, nv);
        printf("\n1. Sua ho ten\n");
        printf("2. Sua phong ban\n");
        printf("3. Sua chuc vu\n");
        printf("4. Sua luong co ban\n");
        printf("0. Xong\n");
        chon = nhapSoNguyen("Chon: ", 0, 4);
        switch (chon) {
            case 1: nhapChuoi("Ho ten moi: ",    nv->hoTen,    sizeof(nv->hoTen));    break;
            case 2: nhapChuoi("Phong ban moi: ", nv->phongBan, sizeof(nv->phongBan)); break;
            case 3: nhapChuoi("Chuc vu moi: ",   nv->chucVu,   sizeof(nv->chucVu));   break;
            case 4: nv->luongCoBan = nhapSoThuc("Luong co ban moi: ", 1, 1000000000); break;
        }
        if (chon != 0) printf("=> Da cap nhat!\n");
    } while (chon != 0);
}

/* ================== F1.4 XOÁ NHÂN VIÊN ================== */
/*
 * Thuật toán xoá phần tử trong mảng:
 *   1) Giải phóng danh sách chấm công của nhân viên đó.
 *   2) DỒN các phần tử phía sau LÊN 1 vị trí (bắt đầu từ viTri
 *      đến soLuong - 1): ds[i] = ds[i+1].
 *   3) Giảm soLuong đi 1. Phần tử cuối không cần xoá (coi như rác).
 *
 * Độ phức tạp O(n) - chấp nhận được vì số nhân viên không quá lớn.
 *
 * KHÔNG dùng realloc để co lại -> tránh lãng phí (cấp phát/giải phóng
 * liên tục) và giảm phân mảnh bộ nhớ.
 */
void xoaNV(DanhSachNV *d) {
    int viTri, i;

    printf("\n----- XOA NHAN VIEN -----\n");
    viTri = chonNV(d);
    if (viTri == -1) return;

    inTieuDeNV();
    inMotNV(viTri + 1, &d->ds[viTri]);
    if (!hoiCoKhong("Ban chac chan muon xoa nhan vien nay? (y/n): ")) {
        printf("=> Da huy.\n");
        return;
    }

    /* Bước 1: giải phóng danh sách chấm công (tránh memory leak) */
    giaiPhongCC(d->ds[viTri].dsChamCong);

    /* Bước 2: dồn mảng */
    for (i = viTri; i < d->soLuong - 1; i++) {
        d->ds[i] = d->ds[i + 1];        /* Copy toàn bộ struct */
    }
    d->soLuong--;                       /* Bước 3: giảm số lượng */
    printf("=> Da xoa nhan vien!\n");
}
