package com.sportsbooking.view.common;

import java.awt.Component;

import javax.swing.JOptionPane;   // Hộp thoại có sẵn của Swing (giống Alert.alert trong React Native)

/*
 * ============================================================================
 * Dialogs: HỘP THOẠI THÔNG BÁO / LỖI / XÁC NHẬN DÙNG CHUNG
 * ============================================================================
 * Gom JOptionPane vào một chỗ để chữ và nút giống nhau trong toàn ứng dụng.
 *
 * Ai gọi file này?
 *   BackgroundTask (showError), LoginFrame, MainFrame (confirm khi đăng xuất),
 *   ChangePasswordDialog (showInfo khi đổi thành công)...
 *
 * Tham số "parent": cửa sổ cha. Hộp thoại hiện ở giữa cửa sổ cha và chặn cửa sổ cha đến khi đóng.
 * ============================================================================
 */
public final class Dialogs {

    private Dialogs() {   // Chỉ có hàm static
    }

    /** Hộp thoại lỗi (biểu tượng đỏ). */
    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
    }

    /** Hộp thoại thông báo (biểu tượng chữ i). */
    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Hỏi Đồng ý / Hủy. Trả về true nếu người dùng chọn "Đồng ý".
     * Dùng trước mọi thao tác quan trọng: đăng xuất, xóa, khóa, hủy... (mục 8 đặc tả).
     */
    public static boolean confirm(Component parent, String message) {
        Object[] options = {"Đồng ý", "Hủy"};   // Chữ trên 2 nút (mặc định của Java là "Yes"/"No" tiếng Anh)
        int choice = JOptionPane.showOptionDialog(parent, message, "Xác nhận",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE, null,
                options, options[1]);            // options[1]: nút "Hủy" được chọn sẵn, tránh bấm Enter nhầm
        return choice == 0;                      // 0 = nút thứ nhất ("Đồng ý")
    }
}
