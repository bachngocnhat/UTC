package com.sportsbooking.util;

import java.util.regex.Pattern;   // Lớp biểu thức chính quy (regex) của Java

/*
 * ============================================================================
 * Validator: CÁC QUY TẮC KIỂM TRA DỮ LIỆU NHẬP VÀO
 * ============================================================================
 * Gom mọi quy tắc kiểm tra (mục 7 tài liệu đặc tả) vào một chỗ để dùng lại.
 * Mỗi hàm trả về true (hợp lệ) hoặc false (không hợp lệ), KHÔNG tự báo lỗi.
 * Việc báo lỗi bằng câu tiếng Việt là của tầng service.
 *
 * Ai gọi file này?
 *   AuthService.login()           → isBlank()
 *   AuthService.changePassword()  → isBlank(), isValidPassword()
 *   (sau này) đăng ký             → isValidUsername(), isValidPhone(), isValidEmail()
 * ============================================================================
 */
public final class Validator {

    /*
     * Pattern.compile(...) dịch regex MỘT LẦN rồi giữ lại trong biến static final để dùng mãi.
     * Đọc regex:
     *   ^ ... $         : khớp từ đầu đến cuối chuỗi (không thừa ký tự nào)
     *   [A-Za-z0-9_]    : chữ cái không dấu, chữ số, dấu gạch dưới
     *   {4,30}          : lặp từ 4 đến 30 lần
     *   (?=.*[A-Za-z])  : phải có ít nhất một chữ cái ở đâu đó
     *   (?=.*\\d)       : phải có ít nhất một chữ số (\d; trong chuỗi Java phải viết \\d)
     *   .{6,}           : ít nhất 6 ký tự bất kỳ
     */
    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{4,30}$");          // BR01
    private static final Pattern PASSWORD = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d).{6,}$"); // BR02
    private static final Pattern PHONE = Pattern.compile("^0\\d{9}$");                         // Số 0 + 9 chữ số = 10 số
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");   // abc@gmail.com

    private Validator() {   // Không cho tạo đối tượng; gọi thẳng Validator.isBlank(...)
    }

    /** true nếu chuỗi là null, rỗng "", hoặc chỉ có khoảng trắng "   ". */
    public static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();   // trim() bỏ khoảng trắng hai đầu rồi kiểm tra rỗng
    }

    /** BR01: 4–30 ký tự, chỉ gồm chữ không dấu, số, dấu gạch dưới. */
    public static boolean isValidUsername(String s) {
        // Kiểm tra null trước, vì gọi matcher(null) sẽ lỗi NullPointerException
        return s != null && USERNAME.matcher(s).matches();
    }

    /** BR02: ít nhất 6 ký tự, có cả chữ và số. */
    public static boolean isValidPassword(String s) {
        return s != null && PASSWORD.matcher(s).matches();
    }

    /** 10 chữ số, bắt đầu bằng 0. */
    public static boolean isValidPhone(String s) {
        return s != null && PHONE.matcher(s).matches();
    }

    /** Đúng dạng email. */
    public static boolean isValidEmail(String s) {
        return s != null && EMAIL.matcher(s).matches();
    }
}
