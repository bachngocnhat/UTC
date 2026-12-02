package com.sportsbooking.view.common;

import java.awt.Color;

import javax.swing.JComponent;
import javax.swing.JLabel;

import com.formdev.flatlaf.FlatClientProperties;   // Các tên cài đặt riêng của FlatLaf

/*
 * ============================================================================
 * UiStyles: KIỂU CHỮ, MÀU DÙNG CHUNG (mục 6 tài liệu giao diện)
 * ============================================================================
 * Giống file theme/styles.ts trong React Native: định nghĩa một lần, mọi màn hình dùng lại,
 * nên giao diện thống nhất và muốn đổi chỉ cần sửa ở đây.
 *
 * putClientProperty(FlatClientProperties.STYLE, "...") là cách FlatLaf cho viết "CSS"
 * ngắn gọn cho từng component, ví dụ "font: bold +6" = chữ đậm, to hơn mặc định 6 điểm.
 *
 * Ai gọi file này?  LoginFrame, ChangePasswordDialog, PlaceholderPanel, và các màn hình sau.
 * ============================================================================
 */
public final class UiStyles {

    public static final Color ERROR = new Color(0xD32F2F);   // Màu đỏ báo lỗi (mã màu hex giống CSS)

    private UiStyles() {   // Chỉ có hàm static
    }

    /** Tạo nhãn tiêu đề màn hình: chữ đậm, cỡ lớn. */
    public static JLabel title(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE, "font: bold +6");
        return label;
    }

    /**
     * Tạo dòng chữ đỏ để báo lỗi ngay dưới form.
     * Ban đầu là " " (một dấu cách) chứ không để rỗng, để dòng vẫn chiếm chỗ,
     * khi hiện lỗi thì form không bị nhảy lệch.
     */
    public static JLabel errorLabel() {
        JLabel label = new JLabel(" ");
        label.setForeground(ERROR);   // Màu chữ đỏ
        return label;
    }

    /** Đổi chữ thành màu xám nhạt (dùng cho gợi ý, mô tả phụ). $Label.disabledForeground = màu xám của theme. */
    public static void muted(JComponent c) {
        c.putClientProperty(FlatClientProperties.STYLE, "foreground: $Label.disabledForeground");
    }
}
