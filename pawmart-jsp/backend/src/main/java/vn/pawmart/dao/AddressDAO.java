package vn.pawmart.dao;

import vn.pawmart.model.UserAddress;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Sổ địa chỉ giao hàng của khách (bảng user_addresses).
 * Mỗi khách có thể lưu nhiều địa chỉ, trong đó có tối đa 1 địa chỉ mặc định.
 */
public class AddressDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public List<UserAddress> findByUser(int userId) {
        String sql = "SELECT * FROM user_addresses WHERE user_id = ? ORDER BY is_default DESC, id DESC";
        List<UserAddress> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapAddress(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy sổ địa chỉ", e);
        }
        return list;
    }

    public UserAddress findByIdAndUser(int id, int userId) {
        String sql = "SELECT * FROM user_addresses WHERE id = ? AND user_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapAddress(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm địa chỉ", e);
        }
    }

    /**
     * Thêm địa chỉ. Nếu là địa chỉ đầu tiên hoặc khách chọn mặc định
     * thì bỏ mặc định của các địa chỉ cũ và đặt địa chỉ mới làm mặc định.
     */
    public void insert(UserAddress addr) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int count = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM user_addresses WHERE user_id = ?")) {
                ps.setInt(1, addr.getUserId());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    count = rs.getInt(1);
                }
            }

            boolean makeDefault = addr.isDefaultAddress() || count == 0;
            if (makeDefault) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE user_addresses SET is_default = FALSE WHERE user_id = ?")) {
                    ps.setInt(1, addr.getUserId());
                    ps.executeUpdate();
                }
            }

            String sql = "INSERT INTO user_addresses (user_id, receiver_name, phone, address, is_default) " +
                    "VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, addr.getUserId());
                ps.setString(2, addr.getReceiverName());
                ps.setString(3, addr.getPhone());
                ps.setString(4, addr.getAddress());
                ps.setBoolean(5, makeDefault);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        addr.setId(keys.getInt(1));
                    }
                }
            }

            conn.commit();
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Lỗi thêm địa chỉ giao hàng", e);
        } finally {
            close(conn);
        }
    }

    /** Xoá địa chỉ của chính khách; nếu vừa xoá địa chỉ mặc định thì chọn địa chỉ còn lại làm mặc định. */
    public boolean delete(int id, int userId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            boolean wasDefault = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT is_default FROM user_addresses WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    wasDefault = rs.getBoolean(1);
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM user_addresses WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }

            if (wasDefault) {
                Integer nextId = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT MIN(id) FROM user_addresses WHERE user_id = ?")) {
                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        rs.next();
                        int value = rs.getInt(1);
                        if (!rs.wasNull()) {
                            nextId = value;
                        }
                    }
                }
                if (nextId != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE user_addresses SET is_default = TRUE WHERE id = ? AND user_id = ?")) {
                        ps.setInt(1, nextId);
                        ps.setInt(2, userId);
                        ps.executeUpdate();
                    }
                }
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Lỗi xoá địa chỉ giao hàng", e);
        } finally {
            close(conn);
        }
    }

    /** Đặt một địa chỉ của khách làm mặc định. */
    public boolean setDefault(int id, int userId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id FROM user_addresses WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE user_addresses SET is_default = FALSE WHERE user_id = ?")) {
                ps.setInt(1, userId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE user_addresses SET is_default = TRUE WHERE id = ? AND user_id = ?")) {
                ps.setInt(1, id);
                ps.setInt(2, userId);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Lỗi đặt địa chỉ mặc định", e);
        } finally {
            close(conn);
        }
    }

    private UserAddress mapAddress(ResultSet rs) throws SQLException {
        UserAddress a = new UserAddress();
        a.setId(rs.getInt("id"));
        a.setUserId(rs.getInt("user_id"));
        a.setReceiverName(rs.getString("receiver_name"));
        a.setPhone(rs.getString("phone"));
        a.setAddress(rs.getString("address"));
        a.setDefaultAddress(rs.getBoolean("is_default"));

        java.sql.Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            a.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));
        }
        return a;
    }

    private void rollback(Connection conn) {
        if (conn != null) {
            try {
                conn.rollback();
            } catch (SQLException ignored) {
                // không làm gì thêm
            }
        }
    }

    private void close(Connection conn) {
        if (conn != null) {
            try {
                conn.setAutoCommit(true);
                conn.close();
            } catch (SQLException ignored) {
                // bỏ qua
            }
        }
    }
}
