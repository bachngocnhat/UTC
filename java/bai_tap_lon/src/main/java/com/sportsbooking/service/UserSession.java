package com.sportsbooking.service;

import com.sportsbooking.model.Role;
import com.sportsbooking.model.User;

/*
 * ============================================================================
 * UserSession: GHI NHỚ AI ĐANG ĐĂNG NHẬP
 * ============================================================================
 * Ứng dụng desktop chỉ có MỘT người dùng tại một thời điểm, nên dùng một biến
 * static là đủ. Mọi nơi trong chương trình đều hỏi được "ai đang đăng nhập?".
 * So với React Native: giống một state toàn cục (Context / Redux) chứa currentUser.
 *
 * Ai gọi file này?
 *   - AuthService.login()        → UserSession.login(user)   lưu người vừa đăng nhập (BƯỚC 9)
 *   - AuthService.logout()       → UserSession.logout()      xóa khi đăng xuất
 *   - AuthService.changePassword → getCurrentUser()          biết đổi mật khẩu cho ai
 *   - Các service sau này        → requireRole(...)          kiểm tra quyền
 * ============================================================================
 */
public final class UserSession {

    // Người đang đăng nhập; null nghĩa là chưa đăng nhập.
    // static: chỉ có một biến này cho cả chương trình.
    private static User currentUser;

    private UserSession() {   // Không cho tạo đối tượng; gọi thẳng UserSession.getCurrentUser()
    }

    /*
     * Không ghi "public": hàm chỉ dùng được bởi các lớp CÙNG package service (ở đây là AuthService).
     * Nhờ vậy giao diện không thể tự gán người đăng nhập mà bỏ qua bước kiểm tra mật khẩu.
     */
    static void login(User user) {
        currentUser = user;
    }

    /** Xóa phiên đăng nhập. Được gọi bởi AuthService.logout(). */
    public static void logout() {
        currentUser = null;
    }

    /** Lấy người đang đăng nhập (null nếu chưa đăng nhập). */
    public static User getCurrentUser() {
        return currentUser;
    }

    public static boolean isLoggedIn() {
        return currentUser != null;
    }

    /**
     * KIỂM TRA QUYỀN Ở TẦNG SERVICE (mục 8 đặc tả).
     * Gọi ở đầu mỗi hàm service cần phân quyền, ví dụ:
     *     UserSession.requireRole(Role.ADMIN);   // chỉ ADMIN được làm tiếp
     * Không chỉ dựa vào việc ẩn nút trên giao diện, vì ẩn nút không chặn được lỗi lập trình.
     *
     * "Role... allowed": tham số biến đổi (varargs), truyền được 1 hay nhiều vai trò:
     *     requireRole(Role.OWNER)  hoặc  requireRole(Role.OWNER, Role.ADMIN)
     * Bên trong hàm, allowed là một mảng Role[].
     */
    public static User requireRole(Role... allowed) throws ServiceException {
        if (currentUser == null) {                                  // Chưa đăng nhập
            throw new ServiceException("Phiên đăng nhập đã hết, vui lòng đăng nhập lại");
        }
        for (Role role : allowed) {                                 // Duyệt từng vai trò được phép
            if (currentUser.getRole() == role) {                    // Enum so sánh bằng == được
                return currentUser;                                 // Đúng vai trò → cho qua
            }
        }
        throw new ServiceException("Bạn không có quyền thực hiện thao tác này");   // Không khớp vai trò nào
    }
}
