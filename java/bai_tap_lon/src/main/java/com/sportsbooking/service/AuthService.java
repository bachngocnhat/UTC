package com.sportsbooking.service;

import java.sql.SQLException;
import java.util.logging.Level;      // Mức độ log: SEVERE (nặng), WARNING (cảnh báo)...
import java.util.logging.Logger;     // Ghi log ra màn hình console để lập trình viên xem lỗi

import org.mindrot.jbcrypt.BCrypt;   // Thư viện băm mật khẩu (khai báo trong pom.xml)

import com.sportsbooking.dao.UserDao;
import com.sportsbooking.model.Theme;
import com.sportsbooking.model.User;
import com.sportsbooking.util.Validator;

/*
 * ============================================================================
 * AuthService: ĐĂNG NHẬP, ĐĂNG XUẤT, ĐỔI MẬT KHẨU, LƯU GIAO DIỆN
 * ============================================================================
 * Tầng SERVICE = nơi chứa NGHIỆP VỤ (các quy tắc của bài toán):
 *   - Kiểm tra dữ liệu nhập vào (rỗng? đúng định dạng?).
 *   - Kiểm tra mật khẩu, trạng thái tài khoản (BR03).
 *   - Gọi DAO để đọc / ghi CSDL.
 *   - Đổi mọi lỗi thành ServiceException có câu tiếng Việt.
 * Service KHÔNG có SQL (việc của DAO) và KHÔNG có giao diện (việc của view).
 *
 * Ai gọi file này?   LoginFrame, MainFrame, ChangePasswordDialog (tầng view).
 * File này gọi tới?  UserDao, UserSession, Validator, BCrypt.
 *
 * Luồng đăng nhập: đây là BƯỚC 5 và BƯỚC 9.
 *   LoginFrame → BackgroundTask → [5] AuthService.login() kiểm tra ô nhập
 *     → [6] UserDao.findByUsername() → ... → trả về User
 *     → [9] kiểm tra mật khẩu, trạng thái, lưu vào UserSession, trả User về cho LoginFrame
 * ============================================================================
 */
public class AuthService {

    // Câu báo lỗi khi không kết nối được MySQL. Không ghi private: các service khác trong package dùng lại được.
    static final String DB_ERROR = "Không kết nối được cơ sở dữ liệu. Hãy kiểm tra MySQL đã bật chưa (docker compose up -d).";

    // Logger để ghi lỗi kỹ thuật ra console (người dùng không thấy, lập trình viên xem để sửa lỗi)
    private static final Logger LOG = Logger.getLogger(AuthService.class.getName());

    // Service dùng DAO để làm việc với CSDL. Mỗi AuthService có một UserDao riêng.
    private final UserDao userDao = new UserDao();

    /**
     * F01: ĐĂNG NHẬP.
     * Trả về User nếu đúng; ném ServiceException (kèm câu tiếng Việt) nếu sai.
     * Được gọi bởi: LoginFrame.doLogin() (thông qua BackgroundTask, ở luồng nền).
     */
    public User login(String username, String password) throws ServiceException {
        // [5] Kiểm tra ô nhập trước, chưa cần hỏi CSDL
        if (Validator.isBlank(username) || Validator.isBlank(password)) {
            throw new ServiceException("Vui lòng nhập tên đăng nhập và mật khẩu");
        }

        User user;   // Khai báo trước để dùng được sau khối try
        try {
            // [6] Gọi DAO tìm tài khoản. trim() bỏ khoảng trắng thừa người dùng lỡ gõ ở hai đầu.
            user = userDao.findByUsername(username.trim());
        } catch (SQLException e) {
            // MySQL chưa bật, sai mật khẩu CSDL...: ghi lỗi gốc vào log, báo câu dễ hiểu cho người dùng
            LOG.log(Level.SEVERE, "Lỗi truy vấn khi đăng nhập", e);
            throw new ServiceException(DB_ERROR, e);
        }

        // [9] Kiểm tra mật khẩu.
        // BCrypt.checkpw(mật khẩu gõ vào, chuỗi băm trong CSDL): băm lại mật khẩu gõ vào rồi so sánh.
        // Không thể "giải băm" để lấy lại mật khẩu gốc; đó là lý do lưu mật khẩu dạng băm an toàn.
        // Dùng CÙNG một câu báo cho "không có tài khoản" và "sai mật khẩu",
        // để người lạ không dò được tên đăng nhập nào có thật trong hệ thống.
        if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
            throw new ServiceException("Sai tên đăng nhập hoặc mật khẩu");
        }

        // BR03: chỉ tài khoản ACTIVE được vào.
        // switch kiểu mới (Java 14+): "case X ->" không cần break, không bị chạy lọt xuống case sau.
        switch (user.getStatus()) {
            case PENDING -> throw new ServiceException("Tài khoản chủ sân đang chờ quản trị viên duyệt");
            case REJECTED -> throw new ServiceException("Tài khoản đã bị từ chối" + reasonSuffix(user));
            case LOCKED -> throw new ServiceException("Tài khoản đã bị khóa" + reasonSuffix(user));
            case ACTIVE -> { /* hợp lệ, không làm gì, đi tiếp xuống dưới */ }
        }

        UserSession.login(user);   // Ghi nhớ người vừa đăng nhập cho cả chương trình
        return user;               // Trả về cho BackgroundTask → LoginFrame.openMainFrame(user) (BƯỚC 10)
    }

    /** F04: ĐĂNG XUẤT. Được gọi bởi MainFrame.logout(). */
    public void logout() {
        UserSession.logout();
    }

    /**
     * F05: ĐỔI MẬT KHẨU của người đang đăng nhập.
     * Được gọi bởi: ChangePasswordDialog.save() (thông qua BackgroundTask).
     * Kiểm tra lần lượt từ trên xuống; gặp lỗi đầu tiên thì dừng và báo lỗi đó.
     */
    public void changePassword(String oldPassword, String newPassword, String confirm) throws ServiceException {
        User current = UserSession.getCurrentUser();   // Đổi cho ai? → người đang đăng nhập
        if (current == null) {
            throw new ServiceException("Phiên đăng nhập đã hết, vui lòng đăng nhập lại");
        }
        if (Validator.isBlank(oldPassword) || Validator.isBlank(newPassword) || Validator.isBlank(confirm)) {
            throw new ServiceException("Vui lòng nhập đủ ba ô mật khẩu");
        }
        if (!BCrypt.checkpw(oldPassword, current.getPasswordHash())) {   // Mật khẩu cũ có đúng không?
            throw new ServiceException("Mật khẩu hiện tại không đúng");
        }
        if (!Validator.isValidPassword(newPassword)) {                   // Mật khẩu mới đủ mạnh chưa? (BR02)
            throw new ServiceException("Mật khẩu mới phải có ít nhất 6 ký tự, gồm cả chữ và số");
        }
        if (!newPassword.equals(confirm)) {   // So sánh chuỗi trong Java dùng equals(), KHÔNG dùng ==
            throw new ServiceException("Nhập lại mật khẩu mới không khớp");
        }
        if (newPassword.equals(oldPassword)) {
            throw new ServiceException("Mật khẩu mới phải khác mật khẩu hiện tại");
        }

        // Băm mật khẩu mới. gensalt(10): tạo "muối" ngẫu nhiên, số 10 là độ khó
        // (càng lớn càng chậm, càng khó dò mật khẩu). Cùng một mật khẩu băm 2 lần ra 2 chuỗi khác nhau.
        String hash = BCrypt.hashpw(newPassword, BCrypt.gensalt(10));
        try {
            userDao.updatePasswordHash(current.getId(), hash);   // Ghi xuống CSDL
        } catch (SQLException e) {
            LOG.log(Level.SEVERE, "Lỗi khi đổi mật khẩu", e);
            throw new ServiceException(DB_ERROR, e);
        }
        current.setPasswordHash(hash);   // Cập nhật luôn bản trong UserSession để lần đổi sau kiểm tra đúng
    }

    /**
     * F09: LƯU LỰA CHỌN SÁNG / TỐI để lần đăng nhập sau dùng lại.
     * Được gọi bởi: MainFrame.toggleTheme().
     */
    public void saveTheme(Theme theme) throws ServiceException {
        User current = UserSession.getCurrentUser();
        if (current == null) {
            return;   // Chưa đăng nhập thì không có gì để lưu
        }
        try {
            userDao.updateTheme(current.getId(), theme);   // Ghi xuống CSDL
            current.setUiTheme(theme);                     // Cập nhật bản trong bộ nhớ
        } catch (SQLException e) {
            LOG.log(Level.WARNING, "Không lưu được giao diện", e);
            throw new ServiceException(DB_ERROR, e);
        }
    }

    /** Ghép thêm lý do (nếu có) vào câu báo lỗi, ví dụ ". Lý do: Đặt sân rồi không đến nhiều lần". */
    private static String reasonSuffix(User user) {
        return Validator.isBlank(user.getStatusReason()) ? "" : ". Lý do: " + user.getStatusReason();
    }
}
