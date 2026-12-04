package com.sportsbooking.api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.sportsbooking.api.model.Role;
import com.sportsbooking.api.model.Theme;
import com.sportsbooking.api.model.User;
import com.sportsbooking.api.model.UserStatus;

/*
 * ============================================================================
 * UserRepository: TRUY VẤN BẢNG users (tương đương UserDao bên bài tập lớn)
 * ============================================================================
 * @Repository: báo cho Spring "đây là lớp truy cập dữ liệu". Spring tự tạo MỘT đối tượng
 * của lớp này và truyền cho ai cần (AuthService, UserService, AuthInterceptor).
 *
 * JdbcTemplate (Spring tự tạo từ cấu hình datasource trong application.yml):
 *   - Tự mở / đóng Connection, PreparedStatement, ResultSet → không cần try-with-resources.
 *   - Tự điền tham số vào dấu ? → vẫn an toàn trước SQL Injection.
 *   - Đổi SQLException (checked) thành DataAccessException (unchecked).
 * So với bài tập lớn: cùng câu SQL, nhưng code ngắn hơn một nửa.
 *
 * Luồng đăng nhập: BƯỚC [5].
 * ============================================================================
 */
@Repository
public class UserRepository {

    private final JdbcTemplate jdbc;

    /*
     * CONSTRUCTOR INJECTION: Spring thấy constructor cần JdbcTemplate
     * nên tự truyền vào lúc khởi động. Ta không bao giờ tự viết "new UserRepository(...)".
     */
    public UserRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /*
     * RowMapper: "cách đổi MỘT dòng ResultSet thành MỘT đối tượng User".
     * JdbcTemplate gọi hàm này cho từng dòng kết quả. (rs, rowNum) -> ... là lambda.
     * Giống hàm mapRow() bên UserDao của bài tập lớn.
     */
    private static final RowMapper<User> USER_MAPPER = (rs, rowNum) -> new User(
            rs.getInt("id"),
            rs.getString("username"),
            rs.getString("password_hash"),
            rs.getString("full_name"),
            rs.getString("phone"),
            rs.getString("email"),
            Role.valueOf(rs.getString("role")),             // "OWNER" → Role.OWNER
            UserStatus.valueOf(rs.getString("status")),
            rs.getString("status_reason"),
            Theme.valueOf(rs.getString("ui_theme")),
            rs.getObject("created_at", java.time.LocalDateTime.class)  // DATETIME → LocalDateTime
    );

    /**
     * Tìm theo tên đăng nhập.
     * Trả về Optional<User>: "có thể có, có thể không", thay cho việc trả null.
     * Người gọi dùng .isEmpty(), .orElseThrow(...) nên khó quên trường hợp không tìm thấy.
     */
    public Optional<User> findByUsername(String username) {
        // query(sql, mapper, tham_số...): các tham số lần lượt điền vào các dấu ?
        List<User> users = jdbc.query("SELECT * FROM users WHERE username = ?", USER_MAPPER, username);
        return users.stream().findFirst();   // Lấy phần tử đầu tiên nếu có
    }

    /** Tìm theo id (AuthInterceptor dùng để kiểm tra tài khoản còn hoạt động không). */
    public Optional<User> findById(int id) {
        List<User> users = jdbc.query("SELECT * FROM users WHERE id = ?", USER_MAPPER, id);
        return users.stream().findFirst();
    }

    /** Lưu mật khẩu mới (đã băm). update(...) dùng cho INSERT / UPDATE / DELETE. */
    public void updatePasswordHash(int userId, String passwordHash) {
        jdbc.update("UPDATE users SET password_hash = ? WHERE id = ?", passwordHash, userId);
    }

    /** Lưu lựa chọn sáng / tối. theme.name() đổi enum thành chữ: Theme.DARK → "DARK". */
    public void updateTheme(int userId, Theme theme) {
        jdbc.update("UPDATE users SET ui_theme = ? WHERE id = ?", theme.name(), userId);
    }
}
