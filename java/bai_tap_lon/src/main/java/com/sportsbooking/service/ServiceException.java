package com.sportsbooking.service;

/*
 * ============================================================================
 * ServiceException: LỖI CÓ THÔNG BÁO TIẾNG VIỆT ĐỂ HIỆN CHO NGƯỜI DÙNG
 * ============================================================================
 * Đây là lớp exception (lỗi) tự định nghĩa, kế thừa (extends) lớp Exception có sẵn của Java.
 *
 * Cách dùng:
 *   - Tầng service: khi dữ liệu sai hoặc CSDL lỗi thì
 *         throw new ServiceException("Sai tên đăng nhập hoặc mật khẩu");
 *   - Tầng giao diện: BackgroundTask bắt lỗi này và hiện getMessage() lên màn hình.
 *
 * Vì sao cần lớp riêng?
 *   SQLException có thông báo tiếng Anh, kỹ thuật, người dùng không hiểu.
 *   Service "dịch" mọi lỗi thành ServiceException với câu tiếng Việt dễ hiểu.
 *
 * "extends Exception" (checked exception): hàm nào ném lỗi này PHẢI khai báo
 * "throws ServiceException", và người gọi PHẢI xử lý (try/catch hoặc throws tiếp).
 * Java bắt buộc như vậy để không ai quên xử lý lỗi.
 * ============================================================================
 */
public class ServiceException extends Exception {

    /** Tạo lỗi chỉ với thông báo, ví dụ lỗi nhập liệu. */
    public ServiceException(String message) {
        super(message);   // super(...) = gọi constructor của lớp cha (Exception) để lưu thông báo
    }

    /**
     * Tạo lỗi có kèm NGUYÊN NHÂN GỐC (cause), ví dụ bọc một SQLException.
     * Người dùng chỉ thấy message tiếng Việt; lập trình viên vẫn xem được lỗi gốc trong log để sửa.
     */
    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
