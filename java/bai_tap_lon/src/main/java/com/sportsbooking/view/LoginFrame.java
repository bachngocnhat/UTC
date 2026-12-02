package com.sportsbooking.view;

import java.awt.Cursor;
import java.awt.event.MouseAdapter;   // Lớp có sẵn để bắt sự kiện chuột, chỉ cần viết hàm mình cần
import java.awt.event.MouseEvent;

import javax.swing.JButton;           // Nút bấm
import javax.swing.JFrame;            // Cửa sổ chính (có thanh tiêu đề, nút đóng)
import javax.swing.JLabel;            // Dòng chữ
import javax.swing.JPanel;            // Khung chứa các component (giống <View> trong React Native)
import javax.swing.JPasswordField;    // Ô nhập mật khẩu (hiện dấu chấm)
import javax.swing.JTextField;        // Ô nhập chữ (giống <TextInput>)

import com.formdev.flatlaf.FlatClientProperties;
import com.sportsbooking.model.User;
import com.sportsbooking.service.AuthService;
import com.sportsbooking.view.common.BackgroundTask;
import com.sportsbooking.view.common.Dialogs;
import com.sportsbooking.view.common.UiStyles;

import net.miginfocom.swing.MigLayout;   // Thư viện sắp xếp vị trí component (giống flexbox)

/*
 * ============================================================================
 * LoginFrame: MÀN HÌNH ĐĂNG NHẬP (S01, chức năng F01)
 * ============================================================================
 * Tầng VIEW: chỉ lo hiển thị và nhận thao tác người dùng.
 * KHÔNG kiểm tra mật khẩu, KHÔNG viết SQL; mọi việc đó giao cho AuthService.
 *
 * Ai mở màn hình này?  App.main() (lúc khởi động), MainFrame.logout() (sau khi đăng xuất).
 * Màn hình này gọi?    AuthService.login() qua BackgroundTask; mở MainFrame khi thành công.
 *
 * Luồng đăng nhập: BƯỚC 2, 3 và 11.
 *   [2]  constructor: vẽ form
 *   [3]  doLogin(): người dùng bấm nút → gửi việc cho BackgroundTask
 *   [11] openMainFrame(): đăng nhập đúng → mở cửa sổ chính
 * ============================================================================
 */
public class LoginFrame extends JFrame {   // extends JFrame: LoginFrame chính là một cửa sổ

    // Service xử lý nghiệp vụ đăng nhập
    private final AuthService authService = new AuthService();

    // Các component trên form. Khai báo thành thuộc tính (field) để các hàm khác trong lớp dùng được.
    // final: biến luôn trỏ tới đúng component này (nội dung bên trong vẫn đổi được).
    private final JTextField txtUsername = new JTextField();      // Ô tên đăng nhập
    private final JPasswordField txtPassword = new JPasswordField(); // Ô mật khẩu
    private final JLabel lblError = UiStyles.errorLabel();        // Dòng chữ đỏ báo lỗi
    private final JButton btnLogin = new JButton("Đăng nhập");    // Nút đăng nhập

    /** [BƯỚC 2] Constructor: chạy khi App gọi "new LoginFrame()". */
    public LoginFrame() {
        super("Sports Booking - Đăng nhập");   // Gọi constructor của JFrame: đặt chữ trên thanh tiêu đề
        initComponents();                       // Tạo và sắp xếp các component (hàm bên dưới)
        setDefaultCloseOperation(EXIT_ON_CLOSE); // Bấm nút X → thoát hẳn chương trình
        pack();                                  // Tự tính kích thước cửa sổ vừa khít nội dung
        setResizable(false);                     // Không cho kéo đổi kích thước
        setLocationRelativeTo(null);             // null = đặt cửa sổ ở giữa màn hình
        // Cửa sổ chưa hiện ra; App gọi setVisible(true) sau khi tạo xong.
    }

    /** Tạo các component và xếp chúng lên form. */
    private void initComponents() {
        // MigLayout(cài đặt chung, cài đặt cột):
        //   "wrap 1"              : mỗi hàng 1 component, tự xuống hàng → xếp dọc từ trên xuống
        //   "insets 36 44 32 44"  : lề trên, trái, dưới, phải (px)
        //   "gap 6"               : khoảng cách giữa các component
        //   "[320, fill]"         : cột rộng 320px, component kéo dài hết cột
        JPanel panel = new JPanel(new MigLayout("wrap 1, insets 36 44 32 44, gap 6", "[320, fill]"));

        // Tiêu đề: chữ đậm, to hơn 10 điểm, màu chủ đạo của theme ($Component.accentColor)
        JLabel title = new JLabel("SPORTS BOOKING", JLabel.CENTER);   // JLabel.CENTER = căn giữa
        title.putClientProperty(FlatClientProperties.STYLE, "font: bold +10; foreground: $Component.accentColor");
        JLabel subtitle = new JLabel("Đặt sân thể thao dễ dàng", JLabel.CENTER);
        UiStyles.muted(subtitle);   // Chữ xám

        // Chữ gợi ý mờ bên trong ô nhập (giống placeholder của TextInput)
        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập tên đăng nhập");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nhập mật khẩu");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");  // Nút con mắt xem mật khẩu
        btnLogin.putClientProperty(FlatClientProperties.BUTTON_TYPE, "default");              // Kiểu nút chính

        // Dòng "Đăng ký": JLabel hiểu được HTML đơn giản, nên dùng thẻ <a> cho giống đường link
        JLabel lblRegister = new JLabel("<html>Chưa có tài khoản? <a href='#'>Đăng ký</a></html>", JLabel.CENTER);
        lblRegister.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));   // Rê chuột vào hiện bàn tay
        lblRegister.addMouseListener(new MouseAdapter() {   // Bắt sự kiện chuột trên nhãn
            @Override
            public void mouseClicked(MouseEvent e) {        // Khi bấm vào
                // TODO bài tập: thay dòng dưới bằng  new RegisterDialog(LoginFrame.this).setVisible(true);
                // LoginFrame.this = đối tượng LoginFrame bên ngoài (vì đang ở trong lớp vô danh MouseAdapter)
                Dialogs.showInfo(LoginFrame.this, "Chức năng đăng ký (S02) sẽ làm ở bước tiếp theo.");
            }
        });

        // Đặt component lên panel THEO THỨ TỰ từ trên xuống (vì "wrap 1").
        // Chuỗi thứ hai là cài đặt riêng cho component đó:
        //   "gapbottom 20" = cách component bên dưới 20px;  "h 36!" = cao đúng 36px (dấu ! = cố định)
        panel.add(title);
        panel.add(subtitle, "gapbottom 20");
        panel.add(new JLabel("Tên đăng nhập"));
        panel.add(txtUsername, "h 36!");
        panel.add(new JLabel("Mật khẩu"), "gaptop 8");
        panel.add(txtPassword, "h 36!");
        panel.add(lblError, "gaptop 4");
        panel.add(btnLogin, "h 40!, gaptop 4");
        panel.add(lblRegister, "gaptop 12");

        // Gắn sự kiện: bấm nút → gọi doLogin(). "e -> doLogin()" là lambda (giống onPress={() => doLogin()})
        btnLogin.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(btnLogin);   // Nhấn Enter ở bất kỳ ô nào = bấm nút Đăng nhập
        setContentPane(panel);                       // Đặt panel làm nội dung của cửa sổ
    }

    /** [BƯỚC 3] Người dùng bấm "Đăng nhập" (hoặc nhấn Enter). Hàm này chạy trên luồng giao diện (EDT). */
    private void doLogin() {
        // Lấy dữ liệu từ form NGAY BÂY GIỜ (đang ở EDT), vì luồng nền không được đọc component
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());   // getPassword() trả về char[], đổi thành String
        lblError.setText(" ");        // Xóa lỗi cũ (nếu có)
        btnLogin.setEnabled(false);   // Khóa nút để không bấm 2 lần trong lúc chờ

        // [BƯỚC 4] Giao cho BackgroundTask: 3 lambda tương ứng 3 việc
        BackgroundTask.run(this,
                // (1) Chạy ở LUỒNG NỀN: gọi service đăng nhập → BƯỚC 5 trong AuthService.java
                () -> authService.login(username, password),
                // (2) Thành công, chạy trên EDT: nhận User, mở cửa sổ chính.
                //     this::openMainFrame là cách viết gọn của  user -> openMainFrame(user)
                this::openMainFrame,
                // (3) Lỗi, chạy trên EDT: hiện chữ đỏ, xóa ô mật khẩu, mở khóa nút cho bấm lại
                error -> {
                    lblError.setText(error);
                    txtPassword.setText("");
                    txtPassword.requestFocusInWindow();   // Đặt con trỏ nhập vào ô mật khẩu
                    btnLogin.setEnabled(true);
                });
        // Hàm doLogin() kết thúc ngay tại đây; giao diện không bị đơ trong lúc chờ CSDL.
    }

    /** [BƯỚC 11] Đăng nhập thành công: mở cửa sổ chính, đóng màn hình đăng nhập. */
    private void openMainFrame(User user) {
        ThemeManager.apply(user.getUiTheme());   // Dùng lại giao diện sáng/tối người này đã lưu
        new MainFrame(user).setVisible(true);    // [BƯỚC 12] Tạo và hiện cửa sổ chính, xem MainFrame.java
        dispose();                               // Đóng và giải phóng cửa sổ đăng nhập
    }
}
