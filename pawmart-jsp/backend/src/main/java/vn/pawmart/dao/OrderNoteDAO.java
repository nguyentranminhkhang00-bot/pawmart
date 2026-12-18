package vn.pawmart.dao;

import vn.pawmart.model.OrderAdminNote;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Ghi chú nội bộ của admin theo từng đơn hàng (bảng Notes).
 * Chỉ thêm và đọc, không sửa/xoá để giữ nguyên lịch sử.
 */
public class OrderNoteDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public List<OrderAdminNote> findByOrderCode(String orderCode) {
        String sql = "SELECT n.NoteID, n.OrderCode, n.ManagerID, m.ManagerName, n.Content, n.CreatedAt " +
                "FROM Notes n LEFT JOIN Manager m ON m.ManagerID = n.ManagerID " +
                "WHERE n.OrderCode = ? ORDER BY n.CreatedAt DESC, n.NoteID DESC";
        List<OrderAdminNote> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderCode);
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
    public boolean add(String orderCode, String managerId, String content) {
        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement check = conn.prepareStatement("SELECT OrderCode FROM Orders WHERE OrderCode = ?")) {
                check.setString(1, orderCode);
                try (ResultSet rs = check.executeQuery()) {
                    if (!rs.next()) {
                        return false;
                    }
                }
            }
            String sql = "INSERT INTO Notes (OrderCode, ManagerID, Content, CreatedAt) VALUES (?, ?, ?, SYSDATETIME())";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, orderCode);
                ps.setString(2, managerId);
                ps.setString(3, content);
                return ps.executeUpdate() == 1;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm ghi chú đơn hàng", e);
        }
    }

    private OrderAdminNote mapNote(ResultSet rs) throws SQLException {
        OrderAdminNote n = new OrderAdminNote();
        n.setId(rs.getLong("NoteID"));
        n.setOrderCode(rs.getString("OrderCode"));
        n.setManagerId(rs.getString("ManagerID"));
        n.setAdminName(rs.getString("ManagerName"));
        n.setContent(rs.getString("Content"));

        Timestamp createdAt = rs.getTimestamp("CreatedAt");
        if (createdAt != null) {
            n.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));
        }
        return n;
    }
}
