/*
 * tienich.c
 * ------------------------------------------------------------
 * CÀI ĐẶT các hàm tiện ích đã khai báo trong tienich.h.
 *
 * NGUYÊN TẮC QUAN TRỌNG của chương trình:
 *   Toàn bộ việc đọc bàn phím ĐỀU đi qua hàm docDong() dùng fgets,
 *   KHÔNG dùng scanf trực tiếp cho kiểu %d, %f, %s.
 *
 * Vì sao lại né scanf?
 *   - scanf("%d", &x) chỉ đọc đến con số rồi DỪNG, ký tự '\n' ở cuối
 *     còn nguyên trong bộ đệm nhập. Lần đọc chuỗi (fgets, getchar)
 *     tiếp theo sẽ ĐỌC NGAY ký tự '\n' thừa đó -> "trôi lệnh", người
 *     dùng không kịp nhập.
 *   - fgets đọc cả '\n' nên không gặp lỗi trôi. Ta tự chuyển chuỗi
 *     đọc được thành số bằng sscanf -> kiểm soát được dữ liệu sai.
 * ------------------------------------------------------------
 */
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <ctype.h>
#include "tienich.h"

/* ================== XỬ LÝ CHUỖI ================== */

/*
 * xoaXuongDong: xoá '\n' (và '\r' trên file Windows) ở CUỐI chuỗi.
 *
 * Giải thích:
 *   - fgets luôn giữ lại ký tự xuống dòng '\n' nếu người dùng bấm Enter.
 *   - File tạo trên Windows kết thúc dòng bằng "\r\n" -> khi đọc trên
 *     macOS/Linux sẽ còn '\r' ở cuối -> phải xoá tiếp.
 *   - strlen trả về độ dài chuỗi (không tính '\0'). Ta lấy ký tự cuối
 *     bằng chỉ số s[n-1].
 */
void xoaXuongDong(char *s) {
    int n = strlen(s);                 /* n = độ dài hiện tại của chuỗi */
    if (n > 0 && s[n - 1] == '\n') {   /* Nếu ký tự cuối là xuống dòng */
        s[n - 1] = '\0';               /* -> ghi đè bằng ký tự kết thúc chuỗi */
        n--;
    }
    if (n > 0 && s[n - 1] == '\r') {   /* Tiếp tục xoá '\r' nếu có */
        s[n - 1] = '\0';
    }
}

/*
 * chuHoa: đổi toàn bộ ký tự trong chuỗi s thành chữ HOA.
 *   - Duyệt từng ký tự đến khi gặp '\0' (ký tự kết thúc chuỗi).
 *   - toupper trong <ctype.h> làm việc với 'a'..'z', các ký tự khác
 *     được giữ nguyên.
 *   - Ép kiểu (unsigned char) để tránh lỗi KHÔNG XÁC ĐỊNH trên các
 *     ký tự có mã âm (ngoài bảng ASCII, VD: có dấu tiếng Việt).
 *
 * Dùng để chuẩn hoá mã nhân viên (nv001 -> NV001) trước khi so sánh.
 */
void chuHoa(char *s) {
    int i;
    for (i = 0; s[i] != '\0'; i++) {
        s[i] = toupper((unsigned char)s[i]);
    }
}

/* ================== NHẬP DỮ LIỆU ================== */

/*
 * docDong: đọc 1 dòng từ bàn phím vào buffer s, tối đa kichThuoc ký tự.
 *
 * Các trường hợp xử lý:
 *   1) fgets trả về NULL -> người dùng đóng input (Ctrl+D / Ctrl+Z) hoặc
 *      file đọc vào bị EOF -> thoát chương trình an toàn (không treo).
 *   2) Nếu người dùng nhập QUÁ DÀI (vượt kichThuoc), '\n' sẽ KHÔNG nằm
 *      trong buffer -> cần "xả" (flush) phần dư trong bộ đệm cho đến
 *      khi gặp '\n' hoặc EOF, tránh để sót ký tự làm sai lệnh sau.
 *   3) Cuối cùng gọi xoaXuongDong để chuỗi trả về SẠCH (không có '\n').
 */
void docDong(char *s, int kichThuoc) {
    if (fgets(s, kichThuoc, stdin) == NULL) {
        printf("\nKhong doc duoc du lieu nhap. Thoat chuong trinh.\n");
        exit(0);
    }
    /* Nếu không tìm thấy '\n' trong s -> dòng nhập vượt quá kichThuoc */
    if (strchr(s, '\n') == NULL) {
        int c;
        while ((c = getchar()) != '\n' && c != EOF) {
            /* đọc và bỏ qua các ký tự thừa */
        }
    }
    xoaXuongDong(s);
}

/*
 * nhapChuoi: nhập 1 chuỗi KHÔNG RỖNG và KHÔNG chứa ký tự '|'.
 *
 * Vì sao cấm ký tự '|' ?
 *   - Chương trình dùng '|' làm DẤU NGĂN CÁCH TRƯỜNG trong file dulieu.txt
 *     (VD: NV001|Nguyen Van An|Ky thuat|...).
 *   - Nếu người dùng nhập có '|' thì file sẽ bị LỆCH CỘT khi đọc lại.
 *
 * Vòng while (1) + break: nhập lại cho đến khi hợp lệ. Mô hình "nhập
 * -> kiểm tra -> nếu sai thì nhập lại" rất phổ biến.
 */
void nhapChuoi(const char *loiNhac, char *s, int kichThuoc) {
    while (1) {
        printf("%s", loiNhac);
        docDong(s, kichThuoc);
        if (strlen(s) == 0) {                   /* Chuỗi rỗng */
            printf("  -> Khong duoc de trong!\n");
        } else if (strchr(s, '|') != NULL) {    /* Có '|' bên trong */
            printf("  -> Khong duoc chua ky tu '|'!\n");
        } else {
            break;                              /* Hợp lệ -> thoát */
        }
    }
}

/*
 * nhapSoNguyen: nhập 1 số nguyên trong đoạn [min, max].
 *
 * CÁCH KIỂM TRA NHẬP SAI (rất quan trọng khi thầy hỏi):
 *   sscanf(buf, "%d %c", &x, &thua)
 *   -> Nếu người dùng nhập đúng 1 số (VD: "7"), sscanf đọc được %d
 *      nhưng %c không có ký tự nào -> trả về 1.
 *   -> Nếu người dùng nhập "7abc" hoặc "abc", %c sẽ bắt được ký tự rác
 *      -> trả về 2 hoặc 0. Cả 2 đều KHÁC 1 -> báo lỗi, nhập lại.
 *   -> Cách này khéo hơn chỉ dùng "sscanf(buf, "%d", &x) != 1" vì
 *      chuỗi "7abc" vẫn bị xem là hợp lệ nếu không có %c đi sau.
 */
int nhapSoNguyen(const char *loiNhac, int min, int max) {
    char buf[100];
    int x;
    char thua;
    while (1) {
        printf("%s", loiNhac);
        docDong(buf, sizeof(buf));
        if (sscanf(buf, "%d %c", &x, &thua) != 1) {
            printf("  -> Vui long nhap mot so nguyen!\n");
        } else if (x < min || x > max) {
            printf("  -> Vui long nhap so tu %d den %d!\n", min, max);
        } else {
            return x;                            /* Số đã đúng, trả về */
        }
    }
}

/* nhapSoThuc: tương tự nhapSoNguyen nhưng dùng %lf để đọc double. */
double nhapSoThuc(const char *loiNhac, double min, double max) {
    char buf[100];
    double x;
    char thua;
    while (1) {
        printf("%s", loiNhac);
        docDong(buf, sizeof(buf));
        if (sscanf(buf, "%lf %c", &x, &thua) != 1) {
            printf("  -> Vui long nhap mot so!\n");
        } else if (x < min || x > max) {
            printf("  -> Vui long nhap so tu %.0f den %.0f!\n", min, max);
        } else {
            return x;
        }
    }
}

/*
 * hoiCoKhong: hỏi người dùng có/không -> trả về 1 nếu y/Y, 0 nếu n/N.
 * Dùng cho các xác nhận trước thao tác NGUY HIỂM (xoá nhân viên,
 * ghi đè dữ liệu...).
 */
int hoiCoKhong(const char *loiNhac) {
    char buf[20];
    while (1) {
        printf("%s", loiNhac);
        docDong(buf, sizeof(buf));
        if (strcmp(buf, "y") == 0 || strcmp(buf, "Y") == 0) return 1;
        if (strcmp(buf, "n") == 0 || strcmp(buf, "N") == 0) return 0;
        printf("  -> Vui long nhap y hoac n!\n");
    }
}

/*
 * tamDung: in ra "Nhan Enter de tiep tuc..." rồi đợi người dùng bấm.
 * Mục đích: giúp người dùng kịp đọc kết quả trước khi menu vẽ lại.
 */
void tamDung(void) {
    char buf[10];
    printf("\nNhan Enter de tiep tuc...");
    docDong(buf, sizeof(buf));
}

/* ================== NGÀY THÁNG ================== */

/*
 * laNamNhuan: kiểm tra 1 năm có phải NĂM NHUẬN hay không.
 *
 * Quy tắc lịch Gregorian:
 *   - Chia hết cho 4 VÀ không chia hết cho 100  -> nhuận
 *   - HOẶC chia hết cho 400                     -> nhuận
 * Ví dụ: 2000 nhuận, 1900 không nhuận, 2024 nhuận.
 *
 * Toán tử trả về 0/1 nên có thể gán trực tiếp return.
 */
int laNamNhuan(int nam) {
    return (nam % 4 == 0 && nam % 100 != 0) || (nam % 400 == 0);
}

/*
 * soNgayTrongThang: trả về số ngày của tháng (xét năm nhuận nếu là tháng 2).
 *   - Các tháng 4, 6, 9, 11 có 30 ngày.
 *   - Tháng 2: 28 hoặc 29 ngày tuỳ nhuận.
 *   - Còn lại: 31 ngày.
 * Dùng switch cho gọn thay vì nhiều if-else.
 */
int soNgayTrongThang(int thang, int nam) {
    switch (thang) {
        case 4: case 6: case 9: case 11:
            return 30;
        case 2:
            if (laNamNhuan(nam)) return 29;
            return 28;
        default:
            return 31;                 /* 1,3,5,7,8,10,12 */
    }
}

/*
 * ngayHopLe: kiểm tra 1 struct Ngay có TỒN TẠI THẬT hay không.
 *   - Năm trong khoảng cho phép (1900..2100) để tránh dữ liệu lỗi.
 *   - Tháng từ 1..12.
 *   - Ngày phải nằm trong giới hạn của tháng đó (tính cả năm nhuận).
 */
int ngayHopLe(Ngay n) {
    if (n.nam < 1900 || n.nam > 2100) return 0;
    if (n.thang < 1 || n.thang > 12) return 0;
    if (n.ngay < 1 || n.ngay > soNgayTrongThang(n.thang, n.nam)) return 0;
    return 1;
}

/*
 * soSanhNgay: so sánh 2 ngày, trả về:
 *     -1 nếu a < b     (a sớm hơn b)
 *      0 nếu bằng nhau
 *      1 nếu a > b     (a muộn hơn b)
 *
 * MẸO cài đặt:
 *   Ghép 3 trường thành 1 số nguyên dạng YYYYMMDD rồi so sánh 2 số.
 *   Ví dụ: 05/11/2026 -> 20261105. Năm đứng đầu nên có trọng số lớn
 *   nhất, đúng thứ tự thời gian.
 *   Dùng long (hậu tố 10000L) vì kết quả ~20 triệu, phòng trường hợp
 *   int chỉ 16 bit (tối đa 32767) trên trình biên dịch cũ -> tránh TRÀN SỐ.
 */
int soSanhNgay(Ngay a, Ngay b) {
    long giaTriA = a.nam * 10000L + a.thang * 100 + a.ngay;
    long giaTriB = b.nam * 10000L + b.thang * 100 + b.ngay;
    if (giaTriA < giaTriB) return -1;
    if (giaTriA > giaTriB) return 1;
    return 0;
}

/*
 * nhapNgay: nhập ngày theo định dạng dd/mm/yyyy, nhập lại đến khi hợp lệ.
 *
 * sscanf(buf, "%d/%d/%d %c", &n.ngay, &n.thang, &n.nam, &thua) != 3
 *   -> Phải đọc đúng 3 số nguyên, không có ký tự rác phía sau.
 *   -> Ngăn các trường hợp: thiếu '/', thừa chữ, định dạng sai...
 * Sau đó kiểm tra ngayHopLe để bắt các ngày như 31/02/2026, 30/13/2026,...
 */
Ngay nhapNgay(const char *loiNhac) {
    char buf[50];
    char thua;
    Ngay n;
    while (1) {
        printf("%s", loiNhac);
        docDong(buf, sizeof(buf));
        if (sscanf(buf, "%d/%d/%d %c", &n.ngay, &n.thang, &n.nam, &thua) != 3) {
            printf("  -> Sai dinh dang! Vi du dung: 05/11/2026\n");
        } else if (!ngayHopLe(n)) {
            printf("  -> Ngay khong ton tai!\n");
        } else {
            return n;
        }
    }
}

/*
 * nhapThangNam: nhập cặp (tháng, năm).
 *   - Hàm nhận CON TRỎ int để GHI KẾT QUẢ RA NGOÀI (truyền tham chiếu
 *     trong C được mô phỏng bằng cách truyền địa chỉ).
 *   - Dùng cho tính lương, thống kê theo tháng.
 */
void nhapThangNam(int *thang, int *nam) {
    *thang = nhapSoNguyen("Nhap thang (1-12): ", 1, 12);
    *nam = nhapSoNguyen("Nhap nam: ", 1900, 2100);
}
