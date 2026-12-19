package vn.pawmart.dao;

import vn.pawmart.model.Payment;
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
 * Truy vấn bảng Payments (database petshop):
 *   - Khách: xem lịch sử thanh toán của mình (join Orders theo CustomerID).
 *   - Admin: xem tất cả, xác nhận thủ công chuyển khoản ngân hàng (BANK + PENDING -> PAID).
 */
public class PaymentDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Lịch sử thanh toán của một khách (join Orders để lọc đúng chủ đơn). */
    public List<Payment> findByUser(String customerId) {
        String sql = "SELECT p.*, o.CreatedAt AS OrderCreatedAt FROM Payments p " +
                "JOIN Orders o ON o.OrderCode = p.OrderCode " +
                "WHERE o.CustomerID = ? ORDER BY p.PayID DESC";
        List<Payment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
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

    /** Bản ghi thanh toán của một đơn (theo mã đơn, không theo mã nội bộ). */
    public Payment findByOrderCode(String orderCode) {
        String sql = "SELECT p.*, o.CreatedAt AS OrderCreatedAt FROM Payments p " +
                "JOIN Orders o ON o.OrderCode = p.OrderCode " +
                "WHERE p.OrderCode = ? ORDER BY p.PayID DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapPayment(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm thanh toán của đơn hàng", e);
        }
    }

    /** Toàn bộ thanh toán cho admin, mới nhất trước. */
    public List<Payment> findAll() {
        String sql = "SELECT p.*, o.CreatedAt AS OrderCreatedAt FROM Payments p " +
                "JOIN Orders o ON o.OrderCode = p.OrderCode ORDER BY p.PayID DESC";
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
     * Xác nhận chuyển khoản: chỉ đúng bản ghi BANK đang PENDING.
     * Điều kiện nằm trong câu UPDATE để hai admin bấm cùng lúc không xác nhận 2 lần.
     */
    public boolean confirmBankTransfer(String payId, String managerId) {
        String sql = "UPDATE Payments SET PaymentStatus = 'PAID', PaidAt = SYSDATETIME(), ConfirmedBy = ? " +
                "WHERE PayID = ? AND PaymentMethod = 'BANK' AND PaymentStatus = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, managerId);
            ps.setString(2, payId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi xác nhận thanh toán", e);
        }
    }

    private Payment mapPayment(ResultSet rs) throws SQLException {
        Payment p = new Payment();
        p.setId(rs.getString("PayID"));
        p.setOrderCode(rs.getString("OrderCode"));
        p.setPaymentMethod(rs.getString("PaymentMethod"));
        p.setAmount(rs.getInt("Amount"));
        p.setStatus(rs.getString("PaymentStatus"));
        p.setConfirmedBy(rs.getString("ConfirmedBy"));

        Timestamp createdAt = rs.getTimestamp("OrderCreatedAt");
        if (createdAt != null) {
            p.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));
        }

        Timestamp paidAt = rs.getTimestamp("PaidAt");
        if (paidAt != null) {
            p.setPaidAt(paidAt.toLocalDateTime().format(DATE_FORMAT));
        }
        return p;
    }
}
