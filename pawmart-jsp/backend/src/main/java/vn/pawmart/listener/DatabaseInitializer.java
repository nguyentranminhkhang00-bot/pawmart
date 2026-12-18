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
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/**
 * Chạy MỘT LẦN khi Tomcat khởi động:
 *   1. Tạo bảng nếu chưa có (schema.sql)
 *   2. Nâng cấp DB cũ: thêm cột mới cho sản phẩm / đơn hàng / voucher
 *   3. Nếu bảng products trống → nạp dữ liệu mẫu (seed.sql)
 *   4. Nếu chưa có tài khoản → tạo admin + khách demo
 *   5. Nếu chưa có mã giảm giá → nạp vài mã mẫu
 *
 * Nhờ vậy chỉ cần deploy war là web có dữ liệu, không phải import SQL tay.
 */
@WebListener
public class DatabaseInitializer implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        event.getServletContext().log("PawMart: Bỏ qua khởi tạo database (sử dụng DB có sẵn)");
    }

    /** Kiểm tra xem các bảng cốt lõi đã tồn tại trong DB chưa */
    private boolean tablesExist() throws Exception {
        String[] coreTables = {"categories", "products", "users", "orders"};
        try (Connection conn = DBConnection.getConnection();
             ResultSet rs = conn.getMetaData().getTables(null, null, null, new String[]{"TABLE"})) {
            java.util.Set<String> existingTables = new java.util.HashSet<>();
            while (rs.next()) {
                existingTables.add(rs.getString("TABLE_NAME").toLowerCase());
            }
            for (String table : coreTables) {
                if (!existingTables.contains(table.toLowerCase())) {
                    return false;
                }
            }
            return true;
        }
    }

    /** Đọc file .sql trong resources rồi chạy từng câu lệnh (cắt theo dấu ;). */
    private void runScript(String path, ServletContextEvent event) throws Exception {
        InputStream in = getClass().getClassLoader().getResourceAsStream(path);
        if (in == null) {
            if (event != null) {
                event.getServletContext().log("PawMart: bỏ qua " + path + " (file không tồn tại - dùng DB có sẵn)");
            }
            return;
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
        dao.register(admin);

        User demo = new User();
        demo.setFullName("Nguyễn Minh Anh");
        demo.setEmail("demo@pawmart.vn");
        demo.setPasswordHash(PasswordUtil.hash("Demo@123"));
        demo.setPhone("0912345678");
        demo.setRole("CUSTOMER");
        dao.register(demo);
    }

    /**
     * Nâng cấp DB cũ (tạo từ phiên bản trước) mà không xoá dữ liệu:
     * kiểm tra từng cột, cột nào chưa có mới ALTER TABLE thêm vào.
     */
    private void upgradeSchema() {
        try (Connection conn = DBConnection.getConnection()) {
            addColumnIfMissing(conn, "products", "deleted", "BOOLEAN NOT NULL DEFAULT FALSE");

            boolean addedUpdatedAt = addColumnIfMissing(conn, "orders", "updated_at",
                    "TIMESTAMP DEFAULT CURRENT_TIMESTAMP");
            if (addedUpdatedAt) {
                // Đơn cũ chưa từng đổi trạng thái: lấy thời điểm tạo làm mốc cập nhật ban đầu.
                // (Cột vừa thêm có DEFAULT nên dòng cũ nhận thời điểm nâng cấp → ghi đè lại.)
                try (Statement st = conn.createStatement()) {
                    st.executeUpdate("UPDATE orders SET updated_at = created_at");
                }
            }

            addColumnIfMissing(conn, "vouchers", "name", "VARCHAR(200)");
            addColumnIfMissing(conn, "vouchers", "discount_type", "VARCHAR(20) NOT NULL DEFAULT 'PERCENT'");
            addColumnIfMissing(conn, "vouchers", "discount_percent", "INT NOT NULL DEFAULT 0");
            addColumnIfMissing(conn, "vouchers", "discount_value", "INT NOT NULL DEFAULT 0");
            addColumnIfMissing(conn, "vouchers", "start_date", "DATE");
            addColumnIfMissing(conn, "vouchers", "max_discount_amount", "INT");
            addColumnIfMissing(conn, "vouchers", "usage_limit", "INT");
            addColumnIfMissing(conn, "vouchers", "max_uses_per_customer", "INT");

            // Chuyển các mã cũ (chỉ có discount_percent) sang cấu trúc mới:
            // mặc định loại PERCENT và giá trị giảm lấy từ discount_percent.
            try (Statement st = conn.createStatement()) {
                st.executeUpdate("UPDATE vouchers SET discount_type = 'PERCENT' " +
                        "WHERE discount_type IS NULL OR discount_type = ''");
                st.executeUpdate("UPDATE vouchers SET discount_value = discount_percent " +
                        "WHERE discount_value = 0 AND discount_percent > 0");
            }
        } catch (Exception e) {
            throw new RuntimeException("Không nâng cấp được database: " + e.getMessage(), e);
        }
    }

    private boolean addColumnIfMissing(Connection conn, String table, String column, String definition)
            throws Exception {
        if (hasColumn(conn, table, column)) {
            return false;
        }
        try (Statement st = conn.createStatement()) {
            st.execute("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
        }
        return true;
    }

    private boolean hasColumn(Connection conn, String table, String column) throws Exception {
        try (ResultSet rs = conn.getMetaData().getColumns(conn.getCatalog(), null, null, null)) {
            while (rs.next()) {
                String tableName = rs.getString("TABLE_NAME");
                String columnName = rs.getString("COLUMN_NAME");
                if (table.equalsIgnoreCase(tableName) && column.equalsIgnoreCase(columnName)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Mã giảm giá mẫu để khách thử nhập ở trang thanh toán.
     * - Mã nào chưa có thì thêm mới.
     * - Mã cũ (nâng cấp từ DB trước) bị trống tên thì điền lại tên mẫu.
     * Trả về số mã mới đã thêm.
     */
    private int seedVouchers() throws Exception {
        String sqlCheck = "SELECT id FROM vouchers WHERE code = ?";
        String sqlInsert = "INSERT INTO vouchers (code, name, discount_type, discount_percent, discount_value, " +
                "min_order, expiry_date, active) VALUES (?, ?, 'PERCENT', ?, ?, ?, ?, TRUE)";
        String sqlFillName = "UPDATE vouchers SET name = ? WHERE code = ? " +
                "AND (name IS NULL OR TRIM(name) = '')";
        String sqlFallbackName = "UPDATE vouchers SET name = code WHERE name IS NULL OR TRIM(name) = ''";

        Object[][] rows = {
                {"WELCOME15", "Ưu đãi khách mới", 15, 15, 0, "2027-12-31"},
                {"PAW10", "Giảm 10% cho đơn từ 200.000đ", 10, 10, 200000, "2027-12-31"},
                {"GIAM20", "Giảm 20% cho đơn từ 500.000đ", 20, 20, 500000, "2027-12-31"},
        };
        int inserted = 0;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement psCheck = conn.prepareStatement(sqlCheck);
             PreparedStatement psInsert = conn.prepareStatement(sqlInsert);
             PreparedStatement psFillName = conn.prepareStatement(sqlFillName)) {

            for (Object[] row : rows) {
                String code = (String) row[0];

                psFillName.setString(1, (String) row[1]);
                psFillName.setString(2, code);
                psFillName.executeUpdate();

                psCheck.setString(1, code);
                boolean exists;
                try (ResultSet rs = psCheck.executeQuery()) {
                    exists = rs.next();
                }
                if (!exists) {
                    psInsert.setString(1, code);
                    psInsert.setString(2, (String) row[1]);
                    psInsert.setInt(3, (Integer) row[2]);
                    psInsert.setInt(4, (Integer) row[3]);
                    psInsert.setInt(5, (Integer) row[4]);
                    psInsert.setDate(6, java.sql.Date.valueOf((String) row[5]));
                    psInsert.executeUpdate();
                    inserted++;
                }
            }

            // Mã khác (không phải mã mẫu) nếu thiếu tên thì lấy tạm mã làm tên.
            try (Statement st = conn.createStatement()) {
                st.executeUpdate(sqlFallbackName);
            }
        }
        return inserted;
    }
}
