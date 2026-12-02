package com.sportsbooking.view.common;

import javax.swing.JLabel;
import javax.swing.JPanel;

import net.miginfocom.swing.MigLayout;

/*
 * ============================================================================
 * PlaceholderPanel: MÀN HÌNH TẠM CHO CHỨC NĂNG CHƯA LÀM
 * ============================================================================
 * Hiện tiêu đề và dòng "Màn hình Sxx đang được xây dựng".
 * MainFrame dùng tạm cho mọi mục menu. Khi làm xong màn hình thật
 * (ví dụ SportPanel), chỉ cần thay PlaceholderPanel trong MainFrame.menuForRole().
 *
 * "extends JPanel": lớp này KẾ THỪA JPanel, nên bản thân nó là một JPanel
 * và gắn được vào bất kỳ chỗ nào nhận JPanel.
 * ============================================================================
 */
public class PlaceholderPanel extends JPanel {

    public PlaceholderPanel(String screenName, String screenCode) {
        // super(...) gọi constructor của JPanel với bố cục MigLayout:
        //   "insets 24" = cách lề 24px;  "wrap 1" = mỗi hàng 1 component (xếp dọc)
        super(new MigLayout("insets 24, wrap 1"));
        add(UiStyles.title(screenName));   // add(...) = đặt component vào panel, theo thứ tự từ trên xuống
        JLabel note = new JLabel("Màn hình " + screenCode + " đang được xây dựng.");
        UiStyles.muted(note);              // Chữ xám
        add(note);
    }
}
