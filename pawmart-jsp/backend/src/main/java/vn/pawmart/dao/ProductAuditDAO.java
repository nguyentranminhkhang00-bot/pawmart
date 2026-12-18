package vn.pawmart.dao;

import vn.pawmart.model.ProductDeleteAudit;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Xoá mềm sản phẩm + ghi lịch sử audit (bảng product_delete_audit).
 *
 * Xoá mềm chỉ đánh dấu products.deleted = TRUE để sản phẩm biến mất khỏi cửa hàng,
 * dữ liệu sản phẩm và đơn hàng cũ vẫn còn để khôi phục / đối chiếu.
 */
public class ProductAuditDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Đánh dấu sản phẩm đã xoá và ghi 1 dòng audit trong cùng transaction.
     * Người thực hiện do servlet lấy từ session (không lấy từ form).
     */
    public boolean softDelete(int productId, int adminId, String adminName, String details) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String productName;
            boolean deleted;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT name, deleted FROM products WHERE id = ? FOR UPDATE")) {
                ps.setInt(1, productId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    productName = rs.getString("name");
                    deleted = rs.getBoolean("deleted");
                }
            }
            if (deleted) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE products SET deleted = TRUE WHERE id = ? AND deleted = FALSE")) {
                ps.setInt(1, productId);
                if (ps.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }
            }

            String cleanDetails = (details == null || details.isBlank()) ? null : details.trim();
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO product_delete_audit (product_id, product_name, admin_id, admin_name, details) " +
                    "VALUES (?, ?, ?, ?, ?)")) {
                ps.setInt(1, productId);
                ps.setString(2, productName);
                ps.setInt(3, adminId);
                ps.setString(4, adminName);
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
    public boolean restore(int productId) {
        String sql = "UPDATE products SET deleted = FALSE WHERE id = ? AND deleted = TRUE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi khôi phục sản phẩm", e);
        }
    }

    /** Toàn bộ lịch sử xoá mềm, mới nhất trước. */
    public List<ProductDeleteAudit> findAllAudit() {
        String sql = "SELECT * FROM product_delete_audit ORDER BY deleted_at DESC, id DESC";
        List<ProductDeleteAudit> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ProductDeleteAudit a = new ProductDeleteAudit();
                a.setId(rs.getInt("id"));
                a.setProductId(rs.getInt("product_id"));
                a.setProductName(rs.getString("product_name"));
                a.setAdminId(rs.getInt("admin_id"));
                a.setAdminName(rs.getString("admin_name"));
                a.setDetails(rs.getString("details"));

                java.sql.Timestamp deletedAt = rs.getTimestamp("deleted_at");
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
