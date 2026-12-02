package com.sportsbooking.dao;

import java.sql.Connection;          // Kết nối tới MySQL
import java.sql.PreparedStatement;   // Câu SQL có dấu ? để truyền tham số an toàn
import java.sql.ResultSet;           // Kết quả trả về của câu SELECT (giống một bảng nhiều dòng)
import java.sql.SQLException;        // Lỗi CSDL
import java.sql.Timestamp;           // Kiểu DATETIME của JDBC

import com.sportsbooking.model.Role;
import com.sportsbooking.model.Theme;
import com.sportsbooking.model.User;
import com.sportsbooking.model.UserStatus;
import com.sportsbooking.util.DatabaseConnection;

/*
 * ============================================================================
 * UserDao: TRUY VẤN BẢNG users
 * ============================================================================
 * DAO = Data Access Object = lớp CHỈ làm việc với SQL.
 *   - Có SQL           : CHỈ ở các lớp DAO (giao diện và service không viết SQL).
 *   - Không kiểm tra nghiệp vụ (đúng sai mật khẩu, tài khoản bị khóa...): việc đó của service.
 *   - Lỗi SQL được ném lên bằng "throws SQLException" để service xử lý.
 * So với React Native: giống file api.ts chuyên gọi fetch() tới server.
 *
 * Ai gọi file này?   AuthService (tầng service).
 * File này gọi tới?  DatabaseConnection (mở kết nối) → MySQL.
 *
 * Luồng đăng nhập: đây là BƯỚC 6 và BƯỚC 8.
 *   AuthService.login() → [6] UserDao.findByUsername() → [7] DatabaseConnection → MySQL
 *                       ← [8] mapRow() đổi dòng dữ liệu thành đối tượng User, trả về cho AuthService
 * ============================================================================
 */
public class UserDao {

    /**
     * Tìm tài khoản theo tên đăng nhập. Trả về null nếu không có.
     * Được gọi bởi: AuthService.login()
     */
    public User findByUsername(String username) throws SQLException {
        // Dấu ? là chỗ trống, sẽ được điền giá trị bằng ps.setString(...) bên dưới.
        // KHÔNG BAO GIỜ nối chuỗi kiểu "... WHERE username = '" + username + "'"
        // vì người dùng có thể gõ ' OR '1'='1 để phá câu SQL (lỗi SQL Injection).
        String sql = "SELECT * FROM users WHERE username = ?";

        // try-with-resources: conn và ps TỰ ĐÓNG khi ra khỏi khối try (kể cả khi có lỗi).
        // Không đóng kết nối thì MySQL sẽ hết chỗ kết nối sau một thời gian.
        try (Connection conn = DatabaseConnection.getConnection();    // [7] mở kết nối tới MySQL
             PreparedStatement ps = conn.prepareStatement(sql)) {     // Chuẩn bị câu SQL
            ps.setString(1, username);       // Điền vào dấu ? thứ 1 (đếm từ 1, không phải từ 0)
            try (ResultSet rs = ps.executeQuery()) {   // Chạy SELECT, nhận về ResultSet (cũng tự đóng)
                // rs.next(): nhảy tới dòng kết quả tiếp theo; trả về false nếu không còn dòng nào.
                // Có dòng → mapRow() đổi thành User. Không có → trả về null (không tìm thấy).
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /** Tìm tài khoản theo id. Chưa dùng ở đâu, để sẵn cho các màn hình sau. */
    public User findById(int id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);                // setInt cho số nguyên, setString cho chuỗi
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapRow(rs) : null;
            }
        }
    }

    /**
     * Lưu mật khẩu mới (đã băm) cho một tài khoản.
     * Được gọi bởi: AuthService.changePassword()
     */
    public void updatePasswordHash(int userId, String passwordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);   // Dấu ? thứ 1: mật khẩu đã băm
            ps.setInt(2, userId);            // Dấu ? thứ 2: id tài khoản
            ps.executeUpdate();              // executeUpdate dùng cho INSERT / UPDATE / DELETE (không trả về bảng)
        }
    }

    /**
     * Lưu lựa chọn giao diện sáng / tối.
     * Được gọi bởi: AuthService.saveTheme()
     */
    public void updateTheme(int userId, Theme theme) throws SQLException {
        String sql = "UPDATE users SET ui_theme = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, theme.name());   // name() đổi enum thành chữ: Theme.DARK → "DARK"
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    /**
     * [BƯỚC 8] Đổi DÒNG HIỆN TẠI của ResultSet thành đối tượng User.
     * private: chỉ dùng bên trong UserDao. Viết riêng để các hàm find... dùng chung, không lặp code.
     */
    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();                                  // Tạo User rỗng
        u.setId(rs.getInt("id"));                             // Đọc cột "id" kiểu số → gán vào User
        u.setUsername(rs.getString("username"));              // Đọc cột kiểu chữ
        u.setPasswordHash(rs.getString("password_hash"));
        u.setFullName(rs.getString("full_name"));
        u.setPhone(rs.getString("phone"));
        u.setEmail(rs.getString("email"));                    // Cột NULL thì getString trả về null, không sao

        // Riêng số: getInt trả về 0 khi cột là NULL, nên phải hỏi lại rs.wasNull()
        // để phân biệt "năm sinh = 0" và "chưa nhập năm sinh".
        int birthYear = rs.getInt("birth_year");
        u.setBirthYear(rs.wasNull() ? null : birthYear);

        u.setGender(rs.getString("gender"));
        // Cột role chứa chữ "OWNER" → Role.valueOf("OWNER") đổi thành Role.OWNER
        u.setRole(Role.valueOf(rs.getString("role")));
        u.setStatus(UserStatus.valueOf(rs.getString("status")));
        u.setBusinessName(rs.getString("business_name"));
        u.setStatusReason(rs.getString("status_reason"));
        u.setUiTheme(Theme.valueOf(rs.getString("ui_theme")));

        // DATETIME → Timestamp (kiểu cũ của JDBC) → LocalDateTime (kiểu mới của Java)
        Timestamp created = rs.getTimestamp("created_at");
        u.setCreatedAt(created == null ? null : created.toLocalDateTime());
        return u;                                             // Trả User về cho hàm find... ở trên
    }
}
