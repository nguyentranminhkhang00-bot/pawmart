package vn.pawmart.dao;

import vn.pawmart.model.UserAddress;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * Sổ địa chỉ giao hàng của khách (bảng CustomerAddresses).
 * Mỗi khách có thể lưu nhiều địa chỉ, trong đó có tối đa 1 địa chỉ mặc định.
 * AddressID do app sinh dạng A000001... (varchar, không dùng generated key).
 */
public class AddressDAO {

    private static final String BASE_SELECT =
            "SELECT AddressID, CustomerID, CustomerName, CustomerPhone, Details, IsDefault, CreatedAt " +
            "FROM CustomerAddresses ";

    public List<UserAddress> findByUser(String customerId) {
        String sql = BASE_SELECT + "WHERE CustomerID = ? ORDER BY IsDefault DESC, CreatedAt DESC";
        List<UserAddress> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, customerId);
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

    public UserAddress findByIdAndUser(String id, String customerId) {
        String sql = BASE_SELECT + "WHERE AddressID = ? AND CustomerID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, customerId);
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
        String addressId = nextAddressId();
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int count = 0;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT COUNT(*) FROM CustomerAddresses WHERE CustomerID = ?")) {
                ps.setString(1, addr.getCustomerId());
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    count = rs.getInt(1);
                }
            }

            boolean makeDefault = addr.isDefaultAddress() || count == 0;
            if (makeDefault) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE CustomerAddresses SET IsDefault = 0 WHERE CustomerID = ?")) {
                    ps.setString(1, addr.getCustomerId());
                    ps.executeUpdate();
                }
            }

            String sql = "INSERT INTO CustomerAddresses " +
                    "(AddressID, CustomerID, CustomerName, CustomerPhone, Details, IsDefault) " +
                    "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, addressId);
                ps.setString(2, addr.getCustomerId());
                ps.setString(3, addr.getReceiverName());
                ps.setString(4, addr.getPhone());
                ps.setString(5, addr.getAddress());
                ps.setInt(6, makeDefault ? 1 : 0);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Lỗi thêm địa chỉ giao hàng", e);
        } finally {
            close(conn);
        }
        addr.setId(addressId);
    }

    /** Xoá địa chỉ của chính khách; nếu vừa xoá địa chỉ mặc định thì chọn địa chỉ còn lại làm mặc định. */
    public boolean delete(String id, String customerId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            boolean wasDefault = false;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT IsDefault FROM CustomerAddresses WHERE AddressID = ? AND CustomerID = ?")) {
                ps.setString(1, id);
                ps.setString(2, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    wasDefault = rs.getInt(1) == 1;
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "DELETE FROM CustomerAddresses WHERE AddressID = ? AND CustomerID = ?")) {
                ps.setString(1, id);
                ps.setString(2, customerId);
                ps.executeUpdate();
            }

            if (wasDefault) {
                String nextId = null;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT MIN(AddressID) FROM CustomerAddresses WHERE CustomerID = ?")) {
                    ps.setString(1, customerId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next() && !rs.wasNull()) {
                            nextId = rs.getString(1);
                        }
                    }
                }
                if (nextId != null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE CustomerAddresses SET IsDefault = 1 WHERE AddressID = ? AND CustomerID = ?")) {
                        ps.setString(1, nextId);
                        ps.setString(2, customerId);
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
    public boolean setDefault(String id, String customerId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT AddressID FROM CustomerAddresses WHERE AddressID = ? AND CustomerID = ?")) {
                ps.setString(1, id);
                ps.setString(2, customerId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE CustomerAddresses SET IsDefault = 0 WHERE CustomerID = ?")) {
                ps.setString(1, customerId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE CustomerAddresses SET IsDefault = 1 WHERE AddressID = ? AND CustomerID = ?")) {
                ps.setString(1, id);
                ps.setString(2, customerId);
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

    private String nextAddressId() {
        String sql = "SELECT MAX(CAST(SUBSTRING(AddressID, 2, 5) AS INT)) FROM CustomerAddresses";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int next = 1;
            if (rs.next() && !rs.wasNull()) {
                next = rs.getInt(1) + 1;
            }
            return String.format("A%05d", next);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi sinh mã địa chỉ", e);
        }
    }

    private UserAddress mapAddress(ResultSet rs) throws SQLException {
        UserAddress a = new UserAddress();
        a.setId(rs.getString("AddressID"));
        a.setCustomerId(rs.getString("CustomerID"));
        a.setReceiverName(rs.getString("CustomerName"));
        a.setPhone(rs.getString("CustomerPhone"));
        a.setAddress(rs.getString("Details"));
        a.setDefaultAddress(rs.getInt("IsDefault") == 1);

        Timestamp createdAt = rs.getTimestamp("CreatedAt");
        if (createdAt != null) {
            a.setCreatedAt(createdAt.toLocalDateTime().toString());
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
