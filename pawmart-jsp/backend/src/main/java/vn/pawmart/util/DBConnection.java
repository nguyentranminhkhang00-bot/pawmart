package vn.pawmart.util;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Mở kết nối database bằng JDBC.
 *
 * Thông tin kết nối nằm trong backend/src/main/resources/db.properties
 * (mặc định là H2 file, đổi 4 dòng là sang SQL Server).
 */
public class DBConnection {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("Không tìm thấy file db.properties");
            }
            PROPS.load(new InputStreamReader(in, StandardCharsets.UTF_8));
            Class.forName(PROPS.getProperty("driver"));
        } catch (Exception e) {
            throw new ExceptionInInitializerError("Không nạp được cấu hình database: " + e.getMessage());
        }
    }

    /** Mỗi lần gọi sẽ mở một Connection mới, dùng xong phải close(). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                PROPS.getProperty("url"),
                PROPS.getProperty("user"),
                PROPS.getProperty("password")
        );
    }
}
