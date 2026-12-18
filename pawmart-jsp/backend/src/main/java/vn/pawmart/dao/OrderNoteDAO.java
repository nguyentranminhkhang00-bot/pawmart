package vn.pawmart.dao;

import vn.pawmart.model.OrderAdminNote;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Ghi chú nội bộ của admin theo từng đơn hàng (bảng order_admin_notes).
 * Chỉ thêm và đọc, không sửa/xoá để giữ nguyên lịch sử.
 */
public class OrderNoteDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public List<OrderAdminNote> findByOrderId(int orderId) {
        String sql = "SELECT * FROM order_admin_notes WHERE order_id = ? ORDER BY created_at DESC, id DESC";
        List<OrderAdminNote> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapNote(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy ghi chú đơn hàng", e);
        }
        return list;
    }

    /** Thêm ghi chú; trả về false nếu đơn hàng không tồn tại. */
    public boolean add(int orderId, int adminId, String adminName, String content) {
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement("SELECT id FROM orders WHERE id = ?")) {
                check.setInt(1, orderId);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                }
            }

            String sql = "INSERT INTO order_admin_notes (order_id, admin_id, admin_name, content) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, orderId);
                ps.setInt(2, adminId);
                ps.setString(3, adminName);
                ps.setString(4, content);
                return ps.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm ghi chú đơn hàng", e);
        }
    }

    private OrderAdminNote mapNote(ResultSet rs) throws SQLException {
        OrderAdminNote n = new OrderAdminNote();
        n.setId(rs.getInt("id"));
        n.setOrderId(rs.getInt("order_id"));
        n.setAdminId(rs.getInt("admin_id"));
        n.setAdminName(rs.getString("admin_name"));
        n.setContent(rs.getString("content"));

        java.sql.Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            n.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));
        }
        return n;
    }
}
