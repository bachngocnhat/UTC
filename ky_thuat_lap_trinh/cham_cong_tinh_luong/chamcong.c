/*
 * chamcong.c
 * ------------------------------------------------------------
 * Cài đặt DANH SÁCH LIÊN KẾT ĐƠN chấm công và chức năng chấm công.
 *
 * Hình dung danh sách chấm công của 1 nhân viên:
 *
 *   nv->dsChamCong (head)
 *        |
 *        v
 *   [01/10 | 8h | 0h | next] -> [02/10 | 8h | 2h | next] -> ... -> NULL
 *
 * Danh sách luôn được giữ SẮP TĂNG DẦN theo ngày (nhờ hàm chenChamCong).
 * ------------------------------------------------------------
 */
#include <stdio.h>
#include <stdlib.h>
#include "chamcong.h"
#include "nhanvien.h"
#include "tienich.h"

/* ================== THAO TÁC DANH SÁCH LIÊN KẾT ================== */

/*
 * taoChamCong: CẤP PHÁT ĐỘNG 1 nút mới trên heap và gán dữ liệu.
 *   - malloc(sizeof(ChamCong)) xin đúng kích thước 1 nút.
 *   - next = NULL: nút mới chưa nối với nút nào.
 *   - Trả về con trỏ tới nút (NULL nếu hết bộ nhớ).
 * Nút này tồn tại cho đến khi gọi free (trong giaiPhongCC).
 */
ChamCong *taoChamCong(Ngay n, float gioLam, float gioThem) {
    ChamCong *c = (ChamCong *)malloc(sizeof(ChamCong));
    if (c == NULL) {
        printf("Loi: khong du bo nho!\n");
        return NULL;
    }
    c->ngay = n;
    c->gioLam = gioLam;
    c->gioThem = gioThem;
    c->next = NULL;
    return c;
}

/*
 * timChamCong: DUYỆT danh sách từ đầu đến cuối để tìm bản ghi có ngày n.
 *   - p bắt đầu từ head, mỗi bước p = p->next để sang nút kế tiếp.
 *   - Dừng khi p == NULL (đã hết danh sách).
 *   - Dùng để KIỂM TRA TRÙNG NGÀY: 1 ngày chỉ được chấm công 1 lần.
 * Độ phức tạp O(n).
 */
ChamCong *timChamCong(ChamCong *head, Ngay n) {
    ChamCong *p = head;
    while (p != NULL) {
        if (soSanhNgay(p->ngay, n) == 0) return p;   /* Tìm thấy */
        p = p->next;
    }
    return NULL;                                      /* Không có */
}

/*
 * chenChamCong: chèn nút mới vào ĐÚNG VỊ TRÍ để danh sách vẫn tăng dần.
 *
 * VÌ SAO DÙNG CON TRỎ CẤP 2 (ChamCong **head)?
 *   - Trong C, tham số được truyền THEO GIÁ TRỊ (bản sao).
 *   - Nếu chèn vào ĐẦU danh sách, ta phải thay đổi chính biến head
 *     của nhân viên (nv->dsChamCong). Nếu chỉ truyền ChamCong *head
 *     thì hàm chỉ sửa BẢN SAO, bên ngoài không đổi -> mất nút.
 *   - Truyền địa chỉ của head (&nv->dsChamCong) -> trong hàm dùng
 *     *head = moi để sửa trực tiếp biến gốc.
 *
 * Hàm gọi phải tự kiểm tra trùng ngày (timChamCong) trước khi chèn.
 */
void chenChamCong(ChamCong **head, ChamCong *moi) {
    ChamCong *p;

    /* Trường hợp 1: danh sách rỗng HOẶC ngày mới nhỏ hơn ngày đầu
       -> chèn vào ĐẦU: nút mới trỏ tới head cũ, head trỏ tới nút mới. */
    if (*head == NULL || soSanhNgay(moi->ngay, (*head)->ngay) < 0) {
        moi->next = *head;
        *head = moi;
        return;
    }

    /* Trường hợp 2: tìm nút p ĐỨNG NGAY TRƯỚC vị trí cần chèn,
       tức là nút cuối cùng có ngày < ngày mới. */
    p = *head;
    while (p->next != NULL && soSanhNgay(p->next->ngay, moi->ngay) < 0) {
        p = p->next;
    }
    /* Chèn moi vào giữa p và p->next.
       THỨ TỰ 2 lệnh này rất quan trọng: phải nối moi->next trước,
       nếu gán p->next = moi trước thì sẽ mất địa chỉ phần đuôi. */
    moi->next = p->next;
    p->next = moi;
}

/*
 * giaiPhongCC: giải phóng TẤT CẢ các nút của danh sách.
 *   - Phải lưu nút hiện tại vào p, dịch head sang nút kế TRƯỚC khi free(p).
 *   - Nếu free(head) rồi mới đọc head->next -> truy cập vùng nhớ đã
 *     giải phóng -> lỗi (undefined behavior).
 */
void giaiPhongCC(ChamCong *head) {
    ChamCong *p;
    while (head != NULL) {
        p = head;
        head = head->next;
        free(p);
    }
}

/* demBanGhi: đếm số nút trong danh sách (dùng khi ghi file). */
int demBanGhi(ChamCong *head) {
    int dem = 0;
    while (head != NULL) {
        dem++;
        head = head->next;
    }
    return dem;
}

/* ================== F2.1 CHẤM CÔNG THEO NGÀY ================== */
/*
 * Quy trình:
 *   1) Chọn nhân viên theo mã.
 *   2) Nhập ngày; nếu ngày đó đã chấm công rồi thì báo lỗi.
 *   3) Nhập giờ làm (0.5 - 8). Chỉ khi làm ĐỦ 8 giờ mới được nhập giờ
 *      làm thêm (OT) - đúng quy định thực tế: phải hết giờ hành chính
 *      mới tính tăng ca.
 *   4) Tạo nút và chèn vào danh sách (giữ thứ tự tăng dần).
 *   5) Hỏi có chấm công tiếp cho nhân viên này không (do-while).
 */
void chamCongTheoNgay(DanhSachNV *d) {
    int viTri;
    float gioLam, gioThem;
    NhanVien *nv;
    Ngay n;
    ChamCong *c;

    printf("\n----- CHAM CONG THEO NGAY -----\n");
    viTri = chonNV(d);
    if (viTri == -1) return;
    nv = &d->ds[viTri];
    printf("Nhan vien: %s - %s\n", nv->maNV, nv->hoTen);

    do {
        n = nhapNgay("Ngay cham cong (dd/mm/yyyy): ");
        if (timChamCong(nv->dsChamCong, n) != NULL) {
            printf("=> Ngay nay da duoc cham cong!\n");
        } else {
            gioLam = nhapSoThuc("So gio lam trong ngay (0.5 - 8): ", 0.5, GIO_CHUAN);
            gioThem = 0;
            if (gioLam == GIO_CHUAN) {
                gioThem = nhapSoThuc("So gio lam them (0 - 16): ", 0, GIO_OT_TOI_DA);
            }
            c = taoChamCong(n, gioLam, gioThem);
            if (c != NULL) {
                /* Truyền &nv->dsChamCong (địa chỉ của head) vì có thể
                   phải đổi nút đầu - xem giải thích ở chenChamCong. */
                chenChamCong(&nv->dsChamCong, c);
                printf("=> Cham cong thanh cong! (gio lam: %.2f, gio them: %.2f)\n",
                       c->gioLam, c->gioThem);
            }
        }
    } while (hoiCoKhong("Cham cong tiep cho nhan vien nay? (y/n): "));
}
