package com.sportsbooking.util;

import java.math.BigDecimal;                  // Kiểu số chính xác dùng cho tiền (không dùng double vì double làm tròn sai)
import java.text.DecimalFormat;               // Định dạng số, ví dụ 120000 → "120.000"
import java.text.DecimalFormatSymbols;        // Ký hiệu dấu phân cách theo từng nước
import java.time.LocalDate;                   // Chỉ ngày (DATE)
import java.time.LocalDateTime;               // Ngày + giờ (DATETIME)
import java.time.LocalTime;                   // Chỉ giờ (TIME)
import java.time.format.DateTimeFormatter;    // Định dạng ngày giờ thành chữ
import java.util.Locale;                      // Thông tin ngôn ngữ / quốc gia

/*
 * ============================================================================
 * Formatters: ĐỊNH DẠNG HIỂN THỊ THỐNG NHẤT TRONG TOÀN ỨNG DỤNG
 * ============================================================================
 *   Tiền    : 120000      → "120.000 đ"
 *   Ngày    : 2026-12-03  → "03/12/2026"
 *   Giờ     : 18:00:00    → "18:00"
 *   Ngày giờ: ...         → "03/12/2026 18:00"
 *
 * Ai gọi file này?
 *   Hiện tại: MainFrame (đồng hồ ở thanh trạng thái).
 *   Sau này : mọi bảng JTable hiện tiền, ngày, giờ.
 * ============================================================================
 */
public final class Formatters {

    // Mẫu định dạng: dd = ngày, MM = tháng (chữ M hoa; m thường là phút), yyyy = năm, HH = giờ 0–23, mm = phút
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private Formatters() {   // Không cho tạo đối tượng
    }

    /** 120000 → "120.000 đ". Trả về chuỗi rỗng nếu amount là null. */
    public static String money(BigDecimal amount) {
        if (amount == null) {
            return "";
        }
        // "#,##0": có dấu phân cách hàng nghìn, không có số lẻ.
        // Locale vi-VN: dấu phân cách hàng nghìn là dấu chấm (120.000), đúng kiểu Việt Nam.
        // DecimalFormat không an toàn khi nhiều luồng dùng chung, nên mỗi lần gọi tạo một cái mới.
        DecimalFormat df = new DecimalFormat("#,##0", DecimalFormatSymbols.getInstance(new Locale("vi", "VN")));
        return df.format(amount) + " đ";
    }

    // Toán tử ba ngôi:  điều_kiện ? giá_trị_nếu_đúng : giá_trị_nếu_sai
    // Nếu null thì trả "", ngược lại định dạng theo mẫu ở trên.
    public static String date(LocalDate d) {
        return d == null ? "" : d.format(DATE);
    }

    public static String time(LocalTime t) {
        return t == null ? "" : t.format(TIME);
    }

    public static String dateTime(LocalDateTime dt) {
        return dt == null ? "" : dt.format(DATE_TIME);
    }
}
