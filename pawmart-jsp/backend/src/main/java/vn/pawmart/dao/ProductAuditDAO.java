package vn.pawmart.dao;

import vn.pawmart.model.ProductDeleteAudit;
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
 * Xoá mềm sản phẩm + ghi lịch sử audit (bảng Goods.IsDeleted + GoodDeleteAudit).
 *
 * Xoá mềm chỉ đánh dấu Goods.IsDeleted = 1 để sản phẩm biến mất khỏi cửa hàng,
 * dữ liệu sản phẩm và đơn hàng cũ vẫn còn để khôi phục / đối chiếu.
 */
public class ProductAuditDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Đánh dấu sản phẩm đã xoá và ghi 1 dòng audit trong cùng transaction.
     * Người thực hiện do servlet lấy từ session (không lấy từ form).
     */
    public boolean softDelete(String goodId, String managerId, String managerName, String details) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String goodName;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT GoodName, IsDeleted FROM Goods WHERE GoodID = ?")) {
                ps.setString(1, goodId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    goodName = rs.getString("GoodName");
                    if (rs.getBoolean("IsDeleted")) {
                        conn.rollback();
                        return false;
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE Goods SET IsDeleted = 1, UpdatedAt = SYSDATETIME() WHERE GoodID = ? AND IsDeleted = 0")) {
                ps.setString(1, goodId);
                if (ps.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }
            }

            String cleanDetails = (details == null || details.isBlank()) ? null : details.trim();
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO GoodDeleteAudit (GoodID, GoodName, ManagerID, ManagerName, DeletedAt, Details) " +
                    "VALUES (?, ?, ?, ?, SYSDATETIME(), ?)")) {
                ps.setString(1, goodId);
                ps.setString(2, goodName);
                ps.setString(3, managerId);
                ps.setString(4, managerName);
                ps.setString(5, cleanDetails);
                ps.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                    // bỏ qua
                }
            }
            throw new RuntimeException("Lỗi xoá mềm sản phẩm", e);
        } finally {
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

    /** Khôi phục sản phẩm đã xoá mềm. */
    public boolean restore(String goodId) {
        String sql = "UPDATE Goods SET IsDeleted = 0, UpdatedAt = SYSDATETIME() WHERE GoodID = ? AND IsDeleted = 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, goodId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khôi phục sản phẩm", e);
        }
    }

    /** Toàn bộ lịch sử xoá mềm, mới nhất trước. */
    public List<ProductDeleteAudit> findAllAudit() {
        String sql = "SELECT * FROM GoodDeleteAudit ORDER BY DeletedAt DESC, AuditID DESC";
        List<ProductDeleteAudit> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ProductDeleteAudit a = new ProductDeleteAudit();
                a.setId(rs.getLong("AuditID"));
                a.setGoodId(rs.getString("GoodID"));
                a.setGoodName(rs.getString("GoodName"));
                a.setManagerId(rs.getString("ManagerID"));
                a.setAdminName(rs.getString("ManagerName"));
                a.setDetails(rs.getString("Details"));

                Timestamp deletedAt = rs.getTimestamp("DeletedAt");
                if (deletedAt != null) {
                    a.setDeletedAt(deletedAt.toLocalDateTime().format(DATE_FORMAT));
                }
                list.add(a);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy lịch sử xoá sản phẩm", e);
        }
        return list;
    }
}
