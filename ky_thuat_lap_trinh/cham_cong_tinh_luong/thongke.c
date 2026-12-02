/*
 * thongke.c
 * ------------------------------------------------------------
 * Cài đặt các hàm ĐỆ QUY và chức năng thống kê giờ công theo tháng.
 *
 * ĐỆ QUY là gì?  Hàm TỰ GỌI LẠI CHÍNH NÓ với bài toán nhỏ hơn.
 * Mỗi hàm đệ quy luôn có 2 phần:
 *   - ĐIỀU KIỆN DỪNG: p == NULL (hết danh sách) -> trả về 0.
 *     Nếu thiếu, hàm gọi mãi không dừng -> tràn stack (stack overflow).
 *   - BƯỚC ĐỆ QUY: giá trị của nút p + kết quả của phần còn lại (p->next).
 *
 * Vì sao danh sách liên kết hợp với đệ quy?
 *   Danh sách liên kết có định nghĩa đệ quy tự nhiên:
 *     "danh sách = rỗng (NULL)  HOẶC  1 nút + 1 danh sách con (next)".
 *
 * MINH HOẠ tongOTThang với danh sách 3 nút tháng 10, OT = 2, 0, 3:
 *   tongOTThang(n1) = 2 + tongOTThang(n2)
 *                       = 2 + (0 + tongOTThang(n3))
 *                       = 2 + (0 + (3 + tongOTThang(NULL)))
 *                       = 2 + (0 + (3 + 0)) = 5
 *
 * Nhược điểm: mỗi lần gọi tốn 1 khung stack, danh sách quá dài
 * (hàng trăm nghìn nút) có thể tràn stack. Với dữ liệu chấm công
 * (tối đa ~366 nút/năm/nhân viên) thì hoàn toàn an toàn.
 * Có thể viết lại bằng vòng lặp while cho kết quả tương đương.
 * ------------------------------------------------------------
 */
#include <stdio.h>
#include "thongke.h"
#include "tienich.h"

/* ================== CÁC HÀM ĐỆ QUY ================== */

/* Tổng giờ công LŨY KẾ trong tháng = giờ làm + giờ OT của các ngày trong tháng */
float tongGioThang(ChamCong *p, int thang, int nam) {
    float gio = 0;
    if (p == NULL) return 0;                        /* Điều kiện dừng */
    if (p->ngay.thang == thang && p->ngay.nam == nam) {
        gio = p->gioLam + p->gioThem;               /* Nút thuộc tháng cần tính */
    }
    return gio + tongGioThang(p->next, thang, nam); /* Bước đệ quy */
}

/* Tổng giờ làm thêm (OT) trong tháng */
float tongOTThang(ChamCong *p, int thang, int nam) {
    float gio = 0;
    if (p == NULL) return 0;
    if (p->ngay.thang == thang && p->ngay.nam == nam) {
        gio = p->gioThem;
    }
    return gio + tongOTThang(p->next, thang, nam);
}

/*
 * Số công trong tháng: mỗi ngày được (giờ làm / 8) công.
 *   VD: làm 8 giờ = 1 công, làm 4 giờ = 0.5 công.
 * Giờ OT KHÔNG tính vào công (OT được trả lương riêng với hệ số 1.5).
 */
float demCongThang(ChamCong *p, int thang, int nam) {
    float cong = 0;
    if (p == NULL) return 0;
    if (p->ngay.thang == thang && p->ngay.nam == nam) {
        cong = p->gioLam / GIO_CHUAN;
    }
    return cong + demCongThang(p->next, thang, nam);
}

/* ================== F4.1 THỐNG KÊ GIỜ CÔNG THEO THÁNG ================== */
/*
 * In bảng thống kê cho TẤT CẢ nhân viên trong 1 tháng:
 *   Số công | Giờ làm chính | Giờ OT | Tổng giờ
 * Giờ làm chính = tổng giờ - giờ OT (không cần viết thêm hàm đệ quy riêng).
 * Đồng thời cộng dồn để in dòng TỔNG CỘNG cuối bảng.
 */
void thongKeGioCong(DanhSachNV *d) {
    int thang, nam, i;
    float cong, gioOT, tongGio;
    float tongCongTatCa = 0, tongOTTatCa = 0, tongGioTatCa = 0;
    NhanVien *nv;

    printf("\n----- THONG KE GIO CONG THEO THANG -----\n");
    if (d->soLuong == 0) {
        printf("=> Danh sach nhan vien dang rong!\n");
        return;
    }
    nhapThangNam(&thang, &nam);

    printf("\nTHONG KE GIO CONG THANG %02d/%04d\n", thang, nam);
    printf("%-8s %-25s %8s %9s %8s %10s\n",
           "Ma NV", "Ho ten", "So cong", "Gio lam", "Gio OT", "Tong gio");
    printf("-----------------------------------------------------------------------\n");
    for (i = 0; i < d->soLuong; i++) {
        nv = &d->ds[i];
        /* Truyền head của danh sách chấm công vào hàm đệ quy */
        cong = demCongThang(nv->dsChamCong, thang, nam);
        gioOT = tongOTThang(nv->dsChamCong, thang, nam);
        tongGio = tongGioThang(nv->dsChamCong, thang, nam);
        printf("%-8s %-25s %8.2f %9.2f %8.2f %10.2f\n",
               nv->maNV, nv->hoTen, cong, tongGio - gioOT, gioOT, tongGio);
        tongCongTatCa += cong;
        tongOTTatCa += gioOT;
        tongGioTatCa += tongGio;
    }
    printf("-----------------------------------------------------------------------\n");
    printf("%-8s %-25s %8.2f %9.2f %8.2f %10.2f\n", "", "TONG CONG",
           tongCongTatCa, tongGioTatCa - tongOTTatCa, tongOTTatCa, tongGioTatCa);
}
