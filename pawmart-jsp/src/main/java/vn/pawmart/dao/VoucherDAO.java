package vn.pawmart.dao;

import vn.pawmart.model.Voucher;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng vouchers: phía khách xem mã đang còn hạn,
 * phía admin xem/thêm/ngừng kích hoạt mã.
 */
public class VoucherDAO {

    /** Mọi mã (kể cả đã hết hạn/đã tắt) cho trang quản trị sắp xếp mới nhất trước. */
    public List<Voucher> findAll() {
        String sql = "SELECT * FROM vouchers ORDER BY id DESC";
        return query(sql);
    }

    /** Chỉ mã đang bật và chưa hết hạn — đưa ra trang chủ + trang /vouchers cho khách xem. */
    public List<Voucher> findActiveList() {
        String sql = "SELECT * FROM vouchers WHERE active = TRUE " +
                "AND (expiry_date IS NULL OR expiry_date >= CURRENT_DATE) ORDER BY expiry_date, id DESC";
        return query(sql);
    }

    public Voucher findByCode(String code) {
        String sql = "SELECT * FROM vouchers WHERE code = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapVoucher(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm mã giảm giá", e);
        }
    }

    public void insert(Voucher voucher) {
        String sql = "INSERT INTO vouchers (code, discount_percent, min_order, expiry_date, active) " +
                "VALUES (?, ?, ?, ?, TRUE)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, voucher.getCode());
            ps.setInt(2, voucher.getDiscountPercent());
            ps.setInt(3, voucher.getMinOrder());
            if (voucher.getExpiryDate() == null) {
                ps.setNull(4, java.sql.Types.DATE);
            } else {
                ps.setDate(4, voucher.getExpiryDate());
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm mã giảm giá", e);
        }
    }

    public void setActive(int id, boolean active) {
        String sql = "UPDATE vouchers SET active = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, active);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật mã giảm giá", e);
        }
    }

    private List<Voucher> query(String sql) {
        List<Voucher> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapVoucher(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách mã giảm giá", e);
        }
        return list;
    }

    private Voucher mapVoucher(ResultSet rs) throws SQLException {
        Voucher voucher = new Voucher();
        voucher.setId(rs.getInt("id"));
        voucher.setCode(rs.getString("code"));
        voucher.setDiscountPercent(rs.getInt("discount_percent"));
        voucher.setMinOrder(rs.getInt("min_order"));
        voucher.setExpiryDate(rs.getDate("expiry_date"));
        voucher.setActive(rs.getBoolean("active"));
        return voucher;
    }
}
