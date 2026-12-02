package com.sportsbooking.view;

import javax.swing.UIManager;   // Nơi Swing lưu các cài đặt giao diện chung (màu, bo góc...)

import com.formdev.flatlaf.FlatDarkLaf;    // Giao diện tối của thư viện FlatLaf
import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.FlatLightLaf;   // Giao diện sáng của thư viện FlatLaf
import com.sportsbooking.model.Theme;

/*
 * ============================================================================
 * ThemeManager: BẬT GIAO DIỆN SÁNG / TỐI
 * ============================================================================
 * Swing mặc định trông rất cũ. FlatLaf là thư viện "Look and Feel" (LaF) giúp Swing
 * có giao diện phẳng, hiện đại, có sẵn chế độ sáng và tối.
 *
 * Ai gọi file này?
 *   - App.main()                  → init()    lúc khởi động                     (BƯỚC 1)
 *   - LoginFrame.openMainFrame()  → apply()   dùng giao diện người dùng đã lưu  (BƯỚC 11)
 *   - MainFrame                   → apply(), current()   nút đổi sáng/tối, đăng xuất
 * ============================================================================
 */
public final class ThemeManager {

    private ThemeManager() {   // Chỉ có hàm static, không cho tạo đối tượng
    }

    /** Gọi một lần lúc khởi động, TRƯỚC khi tạo cửa sổ đầu tiên. */
    public static void init() {
        setupDefaults();       // Cài bo góc, chiều cao dòng...
        FlatLightLaf.setup();  // Bật giao diện sáng làm mặc định
    }

    /** Đổi sang giao diện sáng hoặc tối, rồi vẽ lại mọi cửa sổ đang mở. */
    public static void apply(Theme theme) {
        if (theme == Theme.DARK) {
            FlatDarkLaf.setup();
        } else {
            FlatLightLaf.setup();
        }
        FlatLaf.updateUI();   // Bắt mọi component vẽ lại theo giao diện mới
    }

    /** Giao diện đang dùng là sáng hay tối? */
    public static Theme current() {
        return FlatLaf.isLafDark() ? Theme.DARK : Theme.LIGHT;
    }

    /** Cài đặt dùng chung cho cả hai giao diện. Khóa (ví dụ "Button.arc") là tên cài đặt của FlatLaf. */
    private static void setupDefaults() {
        UIManager.put("Button.arc", 8);                 // Bo góc nút 8px
        UIManager.put("Component.arc", 8);              // Bo góc ô chọn, ô số...
        UIManager.put("TextComponent.arc", 8);          // Bo góc ô nhập chữ
        UIManager.put("ScrollBar.thumbArc", 999);       // Thanh cuộn bo tròn hẳn
        UIManager.put("Table.showHorizontalLines", true); // Bảng có kẻ dòng ngang
        UIManager.put("Table.rowHeight", 28);           // Chiều cao mỗi dòng của bảng
    }
}
