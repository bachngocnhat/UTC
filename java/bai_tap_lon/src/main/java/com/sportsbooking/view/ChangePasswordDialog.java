package com.sportsbooking.view;

import java.awt.Frame;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;          // Hộp thoại (cửa sổ phụ, mở từ cửa sổ khác)
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.KeyStroke;

import com.formdev.flatlaf.FlatClientProperties;
import com.sportsbooking.service.AuthService;
import com.sportsbooking.view.common.BackgroundTask;
import com.sportsbooking.view.common.Dialogs;
import com.sportsbooking.view.common.UiStyles;

import net.miginfocom.swing.MigLayout;

/*
 * ============================================================================
 * ChangePasswordDialog: HỘP THOẠI ĐỔI MẬT KHẨU (S05, chức năng F05)
 * ============================================================================
 * Đây là bài ÔN TẬP rất tốt: đi đủ các tầng giống hệt đăng nhập, nhưng ngắn hơn.
 *   save() → BackgroundTask → AuthService.changePassword() → UserDao.updatePasswordHash() → MySQL
 *
 * Ai mở hộp thoại này?  MainFrame (menu tài khoản → "Đổi mật khẩu").
 * Đây cũng là MẪU để bạn tự làm RegisterDialog (đăng ký).
 * ============================================================================
 */
public class ChangePasswordDialog extends JDialog {

    private final AuthService authService = new AuthService();

    private final JPasswordField txtOld = new JPasswordField();       // Mật khẩu hiện tại
    private final JPasswordField txtNew = new JPasswordField();       // Mật khẩu mới
    private final JPasswordField txtConfirm = new JPasswordField();   // Nhập lại mật khẩu mới
    private final JLabel lblError = UiStyles.errorLabel();            // Chữ đỏ báo lỗi
    private final JButton btnSave = new JButton("Lưu");

    /** owner = cửa sổ cha (MainFrame). */
    public ChangePasswordDialog(Frame owner) {
        // super(cửa sổ cha, tiêu đề, modal).
        // modal = true: khi hộp thoại đang mở, người dùng KHÔNG bấm được vào cửa sổ chính.
        super(owner, "Đổi mật khẩu", true);
        initComponents();
        pack();                         // Tự tính kích thước vừa nội dung
        setResizable(false);
        setLocationRelativeTo(owner);   // Hiện ở giữa cửa sổ cha
    }

    private void initComponents() {
        // "wrap 2": mỗi hàng 2 component (nhãn | ô nhập).
        // "[right][280, fill]": cột 1 căn phải (nhãn), cột 2 rộng 280px và kéo dài hết cột (ô nhập).
        // "gap 10 8": khoảng cách ngang 10px, dọc 8px.
        JPanel panel = new JPanel(new MigLayout("wrap 2, insets 20 24 20 24, gap 10 8", "[right][280, fill]"));

        // Vòng lặp for-each trên mảng: thêm nút con mắt cho cả 3 ô mật khẩu
        for (JPasswordField f : new JPasswordField[] {txtOld, txtNew, txtConfirm}) {
            f.putClientProperty(FlatClientProperties.STYLE, "showRevealButton: true");
        }
        JLabel hint = new JLabel("Ít nhất 6 ký tự, gồm cả chữ và số");   // Gợi ý quy tắc BR02
        UiStyles.muted(hint);

        JButton btnCancel = new JButton("Hủy");
        btnSave.putClientProperty(FlatClientProperties.BUTTON_TYPE, "default");   // Nút chính

        // Mỗi cặp add() là một hàng: nhãn bên trái, ô nhập bên phải
        panel.add(new JLabel("Mật khẩu hiện tại"));
        panel.add(txtOld);
        panel.add(new JLabel("Mật khẩu mới"));
        panel.add(txtNew);
        panel.add(new JLabel());   // Ô trống ở cột 1, để dòng gợi ý nằm đúng dưới ô mật khẩu mới
        panel.add(hint);
        panel.add(new JLabel("Nhập lại mật khẩu mới"));
        panel.add(txtConfirm);
        panel.add(lblError, "span 2, growx");                   // "span 2": chiếm cả 2 cột
        panel.add(btnCancel, "span 2, split 2, tag cancel");    // "split 2": chia ô này cho 2 nút
        panel.add(btnSave, "tag ok");                           // tag ok / cancel: MigLayout tự xếp nút đúng chuẩn hệ điều hành

        btnSave.addActionListener(e -> save());       // Bấm Lưu → save()
        btnCancel.addActionListener(e -> dispose());  // Bấm Hủy → đóng hộp thoại
        getRootPane().setDefaultButton(btnSave);      // Enter = Lưu
        // Esc = đóng hộp thoại (mục 6 tài liệu giao diện: Esc đóng hộp thoại)
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke("ESCAPE"), JComponent.WHEN_IN_FOCUSED_WINDOW);
        setContentPane(panel);
    }

    /** Bấm "Lưu". Cách làm giống hệt LoginFrame.doLogin(). */
    private void save() {
        // 1. Đọc dữ liệu từ form (trên EDT)
        String oldPw = new String(txtOld.getPassword());
        String newPw = new String(txtNew.getPassword());
        String confirm = new String(txtConfirm.getPassword());
        lblError.setText(" ");
        btnSave.setEnabled(false);   // Khóa nút trong lúc chờ

        // 2. Gửi việc cho luồng nền
        BackgroundTask.run(this,
                // Luồng nền: gọi service. changePassword() không trả về gì (void),
                // nhưng Work phải trả về giá trị, nên viết { ...; return null; }
                () -> { authService.changePassword(oldPw, newPw, confirm); return null; },
                // Thành công (EDT): báo rồi đóng hộp thoại
                ok -> {
                    Dialogs.showInfo(this, "Đổi mật khẩu thành công");
                    dispose();
                },
                // Lỗi (EDT): hiện chữ đỏ, mở khóa nút
                error -> {
                    lblError.setText(error);
                    btnSave.setEnabled(true);
                });
    }
}
