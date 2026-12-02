package com.sportsbooking.view;

import java.awt.BorderLayout;        // Bố cục 5 vùng: NORTH, SOUTH, WEST, EAST, CENTER
import java.awt.CardLayout;          // Bố cục "xấp thẻ": nhiều màn hình chồng lên nhau, mỗi lúc hiện 1
import java.awt.Dimension;           // Kích thước (rộng, cao)
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;      // Mã các phím trên bàn phím
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;    // Tạo đường viền
import javax.swing.ButtonGroup;      // Nhóm nút: chỉ một nút được chọn tại một thời điểm
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;        // Một dòng trong menu xổ xuống
import javax.swing.JPanel;
import javax.swing.JPopupMenu;       // Menu xổ xuống
import javax.swing.JToggleButton;    // Nút có 2 trạng thái: đang chọn / không chọn
import javax.swing.KeyStroke;        // Một tổ hợp phím, ví dụ Ctrl+Q
import javax.swing.SwingConstants;
import javax.swing.Timer;            // Bộ hẹn giờ của Swing (chạy trên EDT)
import javax.swing.UIManager;

import com.formdev.flatlaf.FlatClientProperties;
import com.sportsbooking.model.Theme;
import com.sportsbooking.model.User;
import com.sportsbooking.service.AuthService;
import com.sportsbooking.util.Formatters;
import com.sportsbooking.view.common.BackgroundTask;
import com.sportsbooking.view.common.Dialogs;
import com.sportsbooking.view.common.PlaceholderPanel;

import net.miginfocom.swing.MigLayout;

/*
 * ============================================================================
 * MainFrame: CỬA SỔ CHÍNH SAU KHI ĐĂNG NHẬP (S03)
 * ============================================================================
 * Dùng chung cho cả 3 vai trò; chỉ có menu bên trái là khác nhau.
 *
 *   ┌──────────── createTopBar()    (NORTH) ─────────────┐
 *   │ createSidebar() │       contentPanel (CENTER)      │
 *   │    (WEST)       │  CardLayout: đổi màn hình ở đây  │
 *   └──────────── createStatusBar() (SOUTH) ─────────────┘
 *
 * So với React Native: sidebar + CardLayout giống Drawer Navigator,
 * mỗi mục menu là một "screen".
 *
 * Ai mở cửa sổ này?   LoginFrame.openMainFrame(user)   (BƯỚC 12 của luồng đăng nhập)
 * Cửa sổ này gọi?     AuthService (đăng xuất, lưu giao diện), ChangePasswordDialog,
 *                     ThemeManager, và sau này là các màn hình thật thay cho PlaceholderPanel.
 * ============================================================================
 */
public class MainFrame extends JFrame {

    /*
     * record (Java 16+): cách viết siêu gọn cho lớp chỉ chứa dữ liệu.
     * Java tự sinh constructor và hàm đọc: item.title(), item.code(), item.screen().
     * Giống type MenuItem = { title: string; code: string; screen: Component } trong TypeScript.
     */
    private record MenuItem(String title, String code, JComponent screen) {
    }

    private final User user;                                      // Người đang đăng nhập (LoginFrame truyền vào)
    private final AuthService authService = new AuthService();

    private final CardLayout cardLayout = new CardLayout();       // Bố cục xấp thẻ
    private final JPanel contentPanel = new JPanel(cardLayout);   // Vùng giữa, chứa mọi màn hình
    private final JLabel lblClock = new JLabel();                 // Đồng hồ ở thanh trạng thái
    private final JButton btnTheme = new JButton();               // Nút đổi sáng/tối

    /** [BƯỚC 12] Constructor: LoginFrame gọi new MainFrame(user). */
    public MainFrame(User user) {
        super("Sports Booking - " + user.getRole().getDisplayName());   // Tiêu đề, ví dụ "Sports Booking - Chủ sân"
        this.user = user;
        initComponents();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 720));   // Kích thước tối thiểu (mục 6 tài liệu giao diện)
        setLocationRelativeTo(null);                 // Giữa màn hình
    }

    /** Ghép 4 vùng vào cửa sổ theo BorderLayout. */
    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.add(createTopBar(), BorderLayout.NORTH);     // Trên
        root.add(createSidebar(), BorderLayout.WEST);     // Trái
        root.add(contentPanel, BorderLayout.CENTER);      // Giữa: tự giãn chiếm phần còn lại
        root.add(createStatusBar(), BorderLayout.SOUTH);  // Dưới
        setContentPane(root);
    }

    // ======================================================================
    // MENU THEO VAI TRÒ
    // ======================================================================

    /**
     * Trả về danh sách mục menu ứng với vai trò của người đang đăng nhập.
     * Khi làm xong một màn hình thật, thay PlaceholderPanel ở đây.
     * Ví dụ: new PlaceholderPanel("Môn thể thao", "S10")  →  new SportPanel()
     */
    private List<MenuItem> menuForRole() {
        List<MenuItem> items = new ArrayList<>();   // Danh sách rỗng (giống [] trong JavaScript)
        switch (user.getRole()) {                   // Chọn menu theo vai trò
            case ADMIN -> {
                items.add(new MenuItem("Môn thể thao", "S10", new PlaceholderPanel("Môn thể thao", "S10")));
                items.add(new MenuItem("Duyệt chủ sân", "S11", new PlaceholderPanel("Duyệt chủ sân", "S11")));
                items.add(new MenuItem("Tài khoản", "S12", new PlaceholderPanel("Tài khoản", "S12")));
                items.add(new MenuItem("Cụm sân", "S13", new PlaceholderPanel("Cụm sân", "S13")));
                items.add(new MenuItem("Lịch đặt", "S14", new PlaceholderPanel("Lịch đặt toàn hệ thống", "S14")));
                items.add(new MenuItem("Thống kê", "S15", new PlaceholderPanel("Thống kê hệ thống", "S15")));
            }
            case OWNER -> {
                items.add(new MenuItem("Lịch sân", "S20", new PlaceholderPanel("Lịch sân", "S20")));
                items.add(new MenuItem("Lịch đặt", "S24", new PlaceholderPanel("Lịch đặt", "S24")));
                items.add(new MenuItem("Yêu cầu hủy", "S26", new PlaceholderPanel("Yêu cầu hủy", "S26")));
                items.add(new MenuItem("Cụm sân", "S28", new PlaceholderPanel("Cụm sân", "S28")));
                items.add(new MenuItem("Đánh giá", "S29", new PlaceholderPanel("Đánh giá", "S29")));
                items.add(new MenuItem("Thống kê", "S30", new PlaceholderPanel("Thống kê doanh thu", "S30")));
            }
            case USER -> {
                items.add(new MenuItem("Tìm sân", "S40", new PlaceholderPanel("Tìm sân", "S40")));
                items.add(new MenuItem("Lịch của tôi", "S45", new PlaceholderPanel("Lịch của tôi", "S45")));
            }
        }
        return items;
    }

    /** Tạo menu bên trái và đăng ký từng màn hình vào CardLayout. */
    private JPanel createSidebar() {
        // Cột rộng 180px, các nút xếp dọc ("wrap 1"), cách nhau 4px
        JPanel sidebar = new JPanel(new MigLayout("wrap 1, insets 12 10 12 10, gap 4", "[180, fill]"));
        // Viền 1px chỉ ở cạnh phải (trên, trái, dưới, phải) để ngăn cách với vùng giữa
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UIManager.getColor("Component.borderColor")));
        ButtonGroup group = new ButtonGroup();   // Bấm nút này thì nút đang chọn trước đó tự bỏ chọn

        List<MenuItem> items = menuForRole();
        for (int i = 0; i < items.size(); i++) {   // Duyệt từng mục menu
            MenuItem item = items.get(i);

            // Đưa màn hình vào "xấp thẻ", đặt tên thẻ là mã màn hình (ví dụ "S20")
            contentPanel.add(item.screen(), item.code());

            // Tạo nút bên trái cho mục này
            JToggleButton btn = new JToggleButton(item.title());
            btn.setHorizontalAlignment(SwingConstants.LEFT);   // Chữ căn trái
            btn.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON); // Nút phẳng, không viền
            // Khi được chọn: nền màu chủ đạo, chữ trắng
            btn.putClientProperty(FlatClientProperties.STYLE, "margin: 8,12,8,12; toolbar.selectedBackground: $Component.accentColor; selectedForeground: #fff");
            // Bấm nút → lật tới thẻ có tên = mã màn hình (giống navigation.navigate('S20'))
            btn.addActionListener(e -> cardLayout.show(contentPanel, item.code()));
            group.add(btn);
            sidebar.add(btn);

            if (i == 0) {                                   // Mục đầu tiên:
                btn.setSelected(true);                      //   tô sẵn là đang chọn
                cardLayout.show(contentPanel, item.code()); //   và mở sẵn màn hình đó
            }
        }
        return sidebar;
    }

    // ======================================================================
    // THANH TRÊN
    // ======================================================================

    private JPanel createTopBar() {
        // Cột: "[]push[][][]" = 1 cột bên trái, "push" đẩy 3 cột còn lại sang sát phải
        JPanel bar = new JPanel(new MigLayout("insets 10 16 10 16", "[]push[][][]"));
        bar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UIManager.getColor("Component.borderColor"))); // Viền dưới

        JLabel appName = new JLabel("SPORTS BOOKING");
        appName.putClientProperty(FlatClientProperties.STYLE, "font: bold +4; foreground: $Component.accentColor");

        // Nút thông báo: tạm hiện hộp thoại, sẽ làm màn hình S06 sau
        JButton btnNotify = new JButton("Thông báo");
        btnNotify.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        btnNotify.addActionListener(e -> Dialogs.showInfo(this, "Màn hình thông báo (S06) sẽ làm ở bước sau."));

        // Nút đổi sáng/tối
        updateThemeButtonText();   // Đặt chữ cho nút theo giao diện hiện tại
        btnTheme.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        btnTheme.addActionListener(e -> toggleTheme());

        // Nút tên người dùng: bấm vào thì xổ menu tài khoản ngay bên dưới nút
        JButton btnAccount = new JButton(user.getFullName() + "  ▾");
        btnAccount.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_TOOLBAR_BUTTON);
        JPopupMenu accountMenu = createAccountMenu();
        btnAccount.addActionListener(e -> accountMenu.show(btnAccount, 0, btnAccount.getHeight())); // Hiện tại tọa độ (0, đáy nút)

        bar.add(appName);
        bar.add(btnNotify);
        bar.add(btnTheme);
        bar.add(btnAccount);
        return bar;
    }

    /** Menu xổ xuống khi bấm vào tên người dùng. */
    private JPopupMenu createAccountMenu() {
        JPopupMenu menu = new JPopupMenu();
        JMenuItem miProfile = new JMenuItem("Hồ sơ cá nhân");
        JMenuItem miPassword = new JMenuItem("Đổi mật khẩu");
        JMenuItem miLogout = new JMenuItem("Đăng xuất");

        miProfile.addActionListener(e -> Dialogs.showInfo(this, "Màn hình hồ sơ (S04) sẽ làm ở bước sau."));
        // Mở hộp thoại đổi mật khẩu; "this" = MainFrame làm cửa sổ cha. Xem ChangePasswordDialog.java
        miPassword.addActionListener(e -> new ChangePasswordDialog(this).setVisible(true));
        miLogout.addActionListener(e -> logout());

        menu.add(miProfile);
        menu.add(miPassword);
        menu.addSeparator();   // Đường kẻ ngang ngăn cách
        menu.add(miLogout);
        return menu;
    }

    /** F09: đổi sáng ↔ tối, rồi lưu lựa chọn xuống CSDL. */
    private void toggleTheme() {
        // Đang tối thì chuyển sáng, đang sáng thì chuyển tối
        Theme next = ThemeManager.current() == Theme.DARK ? Theme.LIGHT : Theme.DARK;
        ThemeManager.apply(next);   // Đổi giao diện ngay
        updateThemeButtonText();
        // Lưu xuống CSDL ở luồng nền.
        // Work phải trả về một giá trị, nên viết { ...; return null; }.
        // Lưu lỗi cũng không sao (lần sau chỉ mở lại giao diện cũ), nên 2 lambda cuối để trống.
        BackgroundTask.run(null, () -> { authService.saveTheme(next); return null; }, ok -> { }, err -> { });
    }

    /** Chữ trên nút luôn là giao diện SẼ chuyển sang khi bấm. */
    private void updateThemeButtonText() {
        btnTheme.setText(ThemeManager.current() == Theme.DARK ? "Giao diện sáng" : "Giao diện tối");
    }

    /** F04: hỏi xác nhận → xóa phiên đăng nhập → quay về màn hình đăng nhập. */
    private void logout() {
        if (!Dialogs.confirm(this, "Bạn có chắc muốn đăng xuất?")) {
            return;   // Bấm "Hủy" → không làm gì
        }
        authService.logout();               // Xóa UserSession
        ThemeManager.apply(Theme.LIGHT);    // Màn hình đăng nhập luôn dùng giao diện sáng
        dispose();                          // Đóng cửa sổ chính
        new LoginFrame().setVisible(true);  // Mở lại màn hình đăng nhập (quay về BƯỚC 2)
    }

    // ======================================================================
    // THANH TRẠNG THÁI (DƯỚI CÙNG)
    // ======================================================================

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new MigLayout("insets 4 16 4 16", "[]push[]"));   // Trái: người dùng; phải: đồng hồ
        bar.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UIManager.getColor("Component.borderColor"))); // Viền trên
        JLabel lblUser = new JLabel("Đăng nhập: " + user.getUsername() + " (" + user.getRole().getDisplayName() + ")");
        bar.add(lblUser);
        bar.add(lblClock);

        updateClock();   // Hiện giờ ngay lập tức
        // Cứ 30 giây cập nhật đồng hồ một lần.
        // Dùng javax.swing.Timer (không dùng java.util.Timer) vì nó chạy trên EDT, nên được phép sửa JLabel.
        new Timer(30_000, e -> updateClock()).start();   // 30_000 = 30000 mili giây; dấu _ chỉ để dễ đọc

        // Phím tắt Ctrl+Q (Cmd+Q trên Mac) để đăng xuất.
        // InputMap: tổ hợp phím → tên hành động;  ActionMap: tên hành động → code chạy.
        // WHEN_IN_FOCUSED_WINDOW: có tác dụng khi cửa sổ đang được chọn, dù con trỏ ở ô nào.
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_Q, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), "logout");
        getRootPane().getActionMap().put("logout", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                logout();
            }
        });
        return bar;
    }

    /** Hiện ngày giờ hiện tại, dạng "02/12/2026 22:49". */
    private void updateClock() {
        lblClock.setText(Formatters.dateTime(LocalDateTime.now()));
    }
}
