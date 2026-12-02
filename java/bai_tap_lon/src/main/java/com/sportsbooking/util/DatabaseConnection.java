package com.sportsbooking.util;   // File này nằm trong thư mục util (tiện ích dùng chung)

// import = khai báo các lớp của Java mà file này cần dùng (giống "import" trong JavaScript)
import java.io.IOException;           // Lỗi khi đọc file
import java.io.InputStream;           // Luồng đọc dữ liệu từ file
import java.io.InputStreamReader;     // Đọc luồng dữ liệu thành chữ (có chọn bảng mã)
import java.nio.charset.StandardCharsets; // Bảng mã UTF-8
import java.sql.Connection;           // Một kết nối tới MySQL
import java.sql.DriverManager;        // Lớp của JDBC dùng để mở kết nối
import java.sql.SQLException;         // Lỗi khi làm việc với CSDL
import java.util.Properties;          // Kiểu dữ liệu "khóa = giá trị", dùng để đọc file .properties

/*
 * ============================================================================
 * DatabaseConnection: MỞ KẾT NỐI TỚI MYSQL
 * ============================================================================
 * Việc của file này:
 *   Đọc thông tin kết nối (địa chỉ, tài khoản, mật khẩu MySQL) từ file
 *   src/main/resources/db.properties, rồi mở kết nối khi có lớp nào cần.
 *
 * Ai gọi file này?
 *   Chỉ các lớp DAO (ví dụ UserDao) gọi DatabaseConnection.getConnection().
 *   Giao diện (view) và service KHÔNG gọi trực tiếp.
 *
 * Luồng đăng nhập: đây là BƯỚC 7.
 *   UserDao.findByUsername() → DatabaseConnection.getConnection() → MySQL
 * ============================================================================
 */
public final class DatabaseConnection {   // final = không cho lớp khác kế thừa lớp này

    // static: biến thuộc về lớp, chỉ có MỘT bản dùng chung cho cả chương trình.
    // final : gán một lần rồi không đổi được nữa.
    // Dòng này chạy MỘT LẦN DUY NHẤT, khi lớp DatabaseConnection được dùng lần đầu tiên:
    // gọi hàm loadConfig() để đọc file db.properties và giữ kết quả trong CONFIG.
    private static final Properties CONFIG = loadConfig();

    // Constructor để private: không ai tạo được đối tượng bằng "new DatabaseConnection()".
    // Lớp này chỉ có hàm static, gọi thẳng bằng tên lớp: DatabaseConnection.getConnection()
    private DatabaseConnection() {
    }

    /**
     * Mở một kết nối mới tới MySQL.
     * "throws SQLException": nếu MySQL chưa bật hoặc sai mật khẩu thì ném lỗi cho NGƯỜI GỌI xử lý.
     * Người gọi PHẢI đóng kết nối sau khi dùng; cách an toàn nhất là try-with-resources:
     *     try (Connection conn = DatabaseConnection.getConnection()) { ... }   // tự đóng khi ra khỏi khối
     */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(          // JDBC mở kết nối tới MySQL bằng 3 thông tin:
                CONFIG.getProperty("db.url"),        //   địa chỉ: jdbc:mysql://localhost:3306/sports_booking...
                CONFIG.getProperty("db.user"),       //   tài khoản: app
                CONFIG.getProperty("db.password"));  //   mật khẩu: app123
    }

    /** Đọc file db.properties (nằm trong src/main/resources, khi build sẽ được chép vào file .jar). */
    private static Properties loadConfig() {
        // try-with-resources: biến "in" khai báo trong ngoặc tròn sẽ TỰ ĐÓNG khi xong khối try,
        // kể cả khi có lỗi. Không cần tự viết in.close().
        // getResourceAsStream("/db.properties"): tìm file trong thư mục resources (gốc của classpath).
        try (InputStream in = DatabaseConnection.class.getResourceAsStream("/db.properties")) {
            if (in == null) {                                   // Không thấy file
                throw new IllegalStateException("Không tìm thấy file db.properties");
            }
            Properties props = new Properties();                // Tạo đối tượng rỗng
            props.load(new InputStreamReader(in, StandardCharsets.UTF_8)); // Đọc từng dòng "khóa=giá trị", theo UTF-8
            return props;                                       // Trả về để gán vào CONFIG
        } catch (IOException e) {                               // Lỗi khi đọc file
            throw new IllegalStateException("Không đọc được file db.properties", e);
        }
    }
}
