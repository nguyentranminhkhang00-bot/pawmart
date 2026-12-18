package vn.pawmart.dao;

import vn.pawmart.model.User;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Khách hàng (bảng Customers) và quản trị viên (bảng Manager, không có cột role
 * nên app tự gán role "ADMIN"). Mật khẩu lưu dạng BCrypt.
 */
public class UserDAO {

    private static final String CUSTOMER_SELECT =
            "SELECT CustomerID, CustomerName, CustomerEmail, CustomerPhone, CustomerPassword " +
            "FROM Customers ";

    public User findByEmail(String email) {
        String sql = CUSTOMER_SELECT + "WHERE CustomerEmail = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm người dùng", e);
        }
        return null;
    }

    public User findById(String id) {
        String sql = CUSTOMER_SELECT + "WHERE CustomerID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapCustomer(rs);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm người dùng", e);
        }
        return null;
    }

    /** Tìm quản trị viên theo ManagerID hoặc ManagerName (trả về null nếu không có). */
    public User findManager(String identifier) {
        String sql = "SELECT ManagerID, ManagerName, ManagerPassword FROM Manager " +
                "WHERE ManagerID = ? OR ManagerName = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, identifier);
            ps.setString(2, identifier);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User m = new User();
                    m.setId(rs.getString("ManagerID"));
                    m.setFullName(rs.getString("ManagerName"));
                    m.setPasswordHash(rs.getString("ManagerPassword"));
                    m.setRole("ADMIN");
                    return m;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm quản trị viên", e);
        }
        return null;
    }

    /** Đăng ký khách hàng mới, CustomerID do app sinh dạng C000001... */
    public void register(User u) {
        String customerId = nextCustomerId();
        String sql = "INSERT INTO Customers (CustomerID, CustomerName, CustomerEmail, " +
                "CustomerPhone, CustomerPassword) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customerId);
            ps.setString(2, u.getFullName());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getPhone());
            ps.setString(5, u.getPasswordHash());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm người dùng", e);
        }
        u.setId(customerId);
    }

    public void updateProfile(String customerId, String fullName, String phone) {
        String sql = "UPDATE Customers SET CustomerName = ?, CustomerPhone = ? WHERE CustomerID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, fullName);
            ps.setString(2, phone);
            ps.setString(3, customerId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật hồ sơ", e);
        }
    }

    public int countCustomers() {
        String sql = "SELECT COUNT(*) FROM Customers";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm khách hàng", e);
        }
    }

    private String nextCustomerId() {
        String sql = "SELECT MAX(CAST(SUBSTRING(CustomerID, 2, 5) AS INT)) FROM Customers";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int next = 1;
            if (rs.next() && !rs.wasNull()) {
                next = rs.getInt(1) + 1;
            }
            return String.format("C%05d", next);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi sinh mã khách hàng", e);
        }
    }

    private User mapCustomer(ResultSet rs) throws SQLException {
        User u = new User();
        u.setId(rs.getString("CustomerID"));
        u.setFullName(rs.getString("CustomerName"));
        u.setEmail(rs.getString("CustomerEmail"));
        u.setPasswordHash(rs.getString("CustomerPassword"));
        u.setPhone(rs.getString("CustomerPhone"));
        u.setRole("CUSTOMER");
        return u;
    }
}
