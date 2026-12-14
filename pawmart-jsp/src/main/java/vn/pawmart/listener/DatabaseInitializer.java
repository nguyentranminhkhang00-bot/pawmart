package vn.pawmart.listener;

import vn.pawmart.dao.UserDAO;
import vn.pawmart.model.User;
import vn.pawmart.util.DBConnection;
import vn.pawmart.util.PasswordUtil;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Chạy MỘT LẦN khi Tomcat khởi động:
 *   1. Tạo bảng nếu chưa có (schema.sql)
 *   2. Nâng cấp DB cũ: thêm cột voucher/điểm vào bảng orders nếu chưa có
 *   3. Nếu bảng products trống → nạp dữ liệu mẫu (seed.sql)
 *   4. Nếu chưa có tài khoản → tạo admin + khách demo
 *   5. Nếu chưa có mã giảm giá → nạp sẵn vài mã mẫu
 *
 * Nhờ vậy chỉ cần deploy war là web có dữ liệu, không phải import SQL tay.
 */
@WebListener
public class DatabaseInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        try {
            runScript("sql/schema.sql");
            upgradeOrdersTable();

            if (isEmpty("products")) {
                runScript("sql/seed.sql");
                event.getServletContext().log("PawMart: đã nạp dữ liệu mẫu sản phẩm");
            }

            if (isEmpty("users")) {
                seedUsers();
                event.getServletContext().log("PawMart: đã tạo tài khoản admin@pawmart.vn và demo@pawmart.vn");
            }

            if (isEmpty("vouchers")) {
                seedVouchers();
                event.getServletContext().log("PawMart: đã nạp mã giảm giá mẫu");
            }
        } catch (Exception e) {
            throw new RuntimeException("Không khởi tạo được database: " + e.getMessage(), e);
        }
    }

    /** Đọc file .sql trong resources rồi chạy từng câu lệnh (cắt theo dấu ;). */
    private void runScript(String path) throws Exception {
        InputStream in = getClass().getClassLoader().getResourceAsStream(path);
        if (in == null) {
            throw new IllegalStateException("Không tìm thấy " + path);
        }

        StringBuilder content = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().startsWith("--")) {
                    continue; // bỏ dòng ghi chú
                }
                content.append(line).append('\n');
            }
        }

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {

            for (String sql : content.toString().split(";")) {
                if (!sql.isBlank()) {
                    st.execute(sql.trim());
                }
            }
        }
    }

    private boolean isEmpty(String tableName) throws Exception {
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM " + tableName)) {

            rs.next();
            return rs.getInt(1) == 0;
        }
    }

    private void seedUsers() {
        UserDAO dao = new UserDAO();

        User admin = new User();
        admin.setFullName("Quản trị PawMart");
        admin.setEmail("admin@pawmart.vn");
        admin.setPasswordHash(PasswordUtil.hash("Admin@123"));
        admin.setPhone("19001234");
        admin.setRole("ADMIN");
        dao.insert(admin);

        User demo = new User();
        demo.setFullName("Nguyễn Minh Anh");
        demo.setEmail("demo@pawmart.vn");
        demo.setPasswordHash(PasswordUtil.hash("Demo@123"));
        demo.setPhone("0912345678");
        demo.setRole("CUSTOMER");
        dao.insert(demo);
    }

    /**
     * Nâng cấp DB cũ: bảng orders bản đầu chưa có cột voucher_code,
     * discount_amount, points_used. Thêm từng cột, cột nào có sẵn rồi
     * thì DB báo lỗi — bắt lỗi bỏ qua (chạy lại nhiều lần vẫn an toàn).
     */
    private void upgradeOrdersTable() {
        String[] columns = {
                "ALTER TABLE orders ADD COLUMN voucher_code VARCHAR(30)",
                "ALTER TABLE orders ADD COLUMN discount_amount INT NOT NULL DEFAULT 0",
                "ALTER TABLE orders ADD COLUMN points_used INT NOT NULL DEFAULT 0"
        };
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement()) {
            for (String sql : columns) {
                try {
                    st.execute(sql);
                } catch (Exception ignored) {
                    // cột đã tồn tại rồi, bỏ qua
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Không nâng cấp được bảng orders: " + e.getMessage(), e);
        }
    }

    /** Mã giảm giá mẫu để khách thử nhập ở trang thanh toán. */
    private void seedVouchers() throws Exception {
        String sql = "INSERT INTO vouchers (code, discount_percent, min_order, expiry_date, active) VALUES (?, ?, ?, ?, TRUE)";
        try (Connection conn = DBConnection.getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql)) {
            Object[][] rows = {
                    {"WELCOME15", 15, 0, "2027-12-31"},
                    {"PAW10", 10, 200000, "2027-12-31"},
                    {"GIAM20", 20, 500000, "2027-12-31"},
            };
            for (Object[] row : rows) {
                ps.setString(1, (String) row[0]);
                ps.setInt(2, (Integer) row[1]);
                ps.setInt(3, (Integer) row[2]);
                ps.setDate(4, java.sql.Date.valueOf((String) row[3]));
                ps.executeUpdate();
            }
        }
    }
}
