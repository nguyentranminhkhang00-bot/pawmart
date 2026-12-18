package vn.pawmart.dao;

import vn.pawmart.model.Payment;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng payments:
 *   - Khách: xem lịch sử thanh toán của mình.
 *   - Admin: xem tất cả, xác nhận thủ công chuyển khoản ngân hàng (BANK_TRANSFER + PENDING -> PAID).
 */
public class PaymentDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Lịch sử thanh toán của một khách (join orders để lọc đúng chủ đơn). */
    public List<Payment> findByUser(int userId) {
        String sql = "SELECT p.* FROM payments p JOIN orders o ON o.id = p.order_id " +
                "WHERE o.user_id = ? ORDER BY p.id DESC";
        List<Payment> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapPayment(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy lịch sử thanh toán", e);
        }
        return list;
    }

    public Payment findByOrderId(int orderId) {
        String sql = "SELECT * FROM payments WHERE order_id = ? ORDER BY id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPayment(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm thanh toán của đơn hàng", e);
        }
    }

    /** Toàn bộ thanh toán cho admin, mới nhất trước. */
    public List<Payment> findAll() {
        String sql = "SELECT * FROM payments ORDER BY id DESC";
        List<Payment> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapPayment(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách thanh toán", e);
        }
        return list;
    }

    /**
     * Xác nhận chuyển khoản: chỉ đúng bản ghi BANK_TRANSFER đang PENDING.
     * Điều kiện nằm ngay trong câu UPDATE để hai admin bấm cùng lúc cũng không xác nhận 2 lần.
     */
    public boolean confirmBankTransfer(int paymentId, int adminId, String adminName) {
        String sql = "UPDATE payments SET status = 'PAID', paid_at = CURRENT_TIMESTAMP, " +
                "confirmed_by_id = ?, confirmed_by = ? " +
                "WHERE id = ? AND payment_method = 'BANK_TRANSFER' AND status = 'PENDING'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, adminId);
            ps.setString(2, adminName);
            ps.setInt(3, paymentId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xác nhận thanh toán", e);
        }
    }

    private Payment mapPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getInt("id"));
        p.setOrderId(rs.getInt("order_id"));
        p.setOrderCode(rs.getString("order_code"));
        p.setPaymentMethod(rs.getString("payment_method"));
        p.setAmount(rs.getInt("amount"));
        p.setStatus(rs.getString("status"));
        p.setConfirmedById(rs.getInt("confirmed_by_id"));
        p.setConfirmedBy(rs.getString("confirmed_by"));

        java.sql.Timestamp paidAt = rs.getTimestamp("paid_at");
        if (paidAt != null) {
            p.setPaidAt(paidAt.toLocalDateTime().format(DATE_FORMAT));
        }
        java.sql.Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            p.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));
        }
        return p;
    }
}
