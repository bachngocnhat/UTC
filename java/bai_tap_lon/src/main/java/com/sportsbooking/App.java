package com.sportsbooking;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import javax.swing.SwingUtilities;

import com.sportsbooking.util.DatabaseConnection;
import com.sportsbooking.view.LoginFrame;
import com.sportsbooking.view.ThemeManager;

/*
 * ============================================================================
 * App: ĐIỂM KHỞI CHẠY CHƯƠNG TRÌNH (đọc file này đầu tiên)
 * ============================================================================
 * Java luôn bắt đầu chạy từ hàm main(). Trong pom.xml đã khai báo main.class
 * là com.sportsbooking.App, nên "mvn exec:java" hay "java -jar" đều chạy hàm main ở đây.
 *
 * TOÀN BỘ LUỒNG ĐĂNG NHẬP (đọc code theo đúng thứ tự này):
 *   [1]  App.main()                          bật giao diện FlatLaf, mở LoginFrame
 *   [2]  LoginFrame (constructor)            vẽ form đăng nhập
 *   [3]  LoginFrame.doLogin()                người dùng bấm "Đăng nhập"
 *   [4]  BackgroundTask.run()                chuyển việc sang luồng nền
 *   [5]  AuthService.login()                 kiểm tra ô nhập
 *   [6]  UserDao.findByUsername()            chạy câu SELECT
 *   [7]  DatabaseConnection.getConnection()  mở kết nối tới MySQL
 *   [8]  UserDao.mapRow()                    đổi dòng dữ liệu thành đối tượng User
 *   [9]  AuthService.login() (tiếp)          kiểm tra mật khẩu, trạng thái, lưu UserSession
 *   [10] BackgroundTask (done)               quay về luồng giao diện
 *   [11] LoginFrame.openMainFrame()          đổi sáng/tối, mở MainFrame, đóng LoginFrame
 *   [12] MainFrame (constructor)             dựng menu theo vai trò
 *
 * Mô hình phân lớp: view (giao diện) → service (nghiệp vụ) → dao (SQL) → MySQL.
 * Lớp trên chỉ gọi lớp ngay dưới nó, không gọi vượt tầng.
 * ============================================================================
 */
public class App {

    /**
     * [BƯỚC 1] Hàm đầu tiên chạy khi mở chương trình.
     * args: các tham số gõ thêm trên dòng lệnh, ví dụ: mvn exec:java -Dexec.args="--check"
     */
    public static void main(String[] args) {
        // Nếu chạy kèm "--check": chỉ kiểm tra kết nối CSDL rồi in kết quả, không mở cửa sổ
        if (args.length > 0 && args[0].equals("--check")) {
            System.out.println(checkDatabase());
            return;   // Kết thúc chương trình
        }

        ThemeManager.init();   // Bật giao diện FlatLaf (phải gọi TRƯỚC khi tạo bất kỳ cửa sổ nào)

        // Swing quy định: mọi thao tác với giao diện phải chạy trên LUỒNG GIAO DIỆN
        // (Event Dispatch Thread, viết tắt EDT). invokeLater(...) đưa đoạn code vào hàng đợi của EDT.
        // "() -> ..." là lambda: một hàm không tên, giống arrow function trong JavaScript.
        // → Tạo LoginFrame rồi hiện lên (BƯỚC 2, xem LoginFrame.java)
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    /**
     * Kiểm tra nhanh: kết nối MySQL và đếm dữ liệu mẫu.
     * Hàm riêng cho lệnh "--check", không nằm trong luồng đăng nhập.
     * Lưu ý: hàm này có SQL ngoài DAO, chấp nhận được vì chỉ dùng để kiểm tra môi trường.
     */
    static String checkDatabase() {
        String sql = "SELECT VERSION() AS v,"                       // Phiên bản MySQL
                + " (SELECT COUNT(*) FROM users) AS u,"             // Số tài khoản
                + " (SELECT COUNT(*) FROM venues) AS ve,"           // Số cụm sân
                + " (SELECT name FROM venues WHERE id = 1) AS n";   // Tên cụm sân đầu tiên (kiểm tra tiếng Việt)
        // Statement (không có dấu ?) dùng được ở đây vì câu SQL cố định, không có dữ liệu người dùng nhập
        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();   // Câu này luôn trả về đúng 1 dòng, nhảy tới dòng đó
            return "MySQL " + rs.getString("v") + " | " + rs.getInt("u") + " tài khoản, "
                    + rs.getInt("ve") + " cụm sân | " + rs.getString("n");
        } catch (SQLException e) {
            return "LỖI KẾT NỐI: " + e.getMessage();
        }
    }
}
