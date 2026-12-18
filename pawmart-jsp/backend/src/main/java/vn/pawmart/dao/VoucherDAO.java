package vn.pawmart.dao;

import vn.pawmart.model.Voucher;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng vouchers:
 *   - Khách: xem mã đang bật, trong thời gian sử dụng, còn hạn.
 *   - Admin: xem tất cả, thêm/sửa, bật/tắt.
 *   - Checkout: đếm số lượt đã dùng (không tính đơn CANCELLED) để kiểm tra giới hạn.
 */
public class VoucherDAO {

    private static final String BASE_SELECT =
            "SELECT v.*, " +
            "(SELECT COUNT(*) FROM orders o WHERE o.voucher_code = v.code AND o.status <> 'CANCELLED') AS used_count " +
            "FROM vouchers v ";

    /** Mọi mã (kể cả đã hết hạn/đã tắt) cho trang quản trị, mới nhất trước. */
    public List<Voucher> findAll() {
        return query(BASE_SELECT + "ORDER BY v.id DESC");
    }

    /** Mã đang bật và nằm trong khoảng start_date..expiry_date — cho trang chủ + /vouchers. */
    public List<Voucher> findActiveList() {
        String sql = BASE_SELECT +
                "WHERE v.active = TRUE " +
                "AND (v.start_date IS NULL OR v.start_date <= CURRENT_DATE) " +
                "AND (v.expiry_date IS NULL OR v.expiry_date >= CURRENT_DATE) " +
                "ORDER BY v.expiry_date, v.id DESC";
        return query(sql);
    }

    public Voucher findByCode(String code) {
        String sql = BASE_SELECT + "WHERE v.code = ?";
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

    public Voucher findById(int id) {
        String sql = BASE_SELECT + "WHERE v.id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapVoucher(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm mã giảm giá", e);
        }
    }

    public void insert(Voucher voucher) {
        String sql = "INSERT INTO vouchers (code, name, discount_type, discount_percent, discount_value, " +
                "min_order, start_date, expiry_date, max_discount_amount, usage_limit, max_uses_per_customer, active) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindVoucher(ps, voucher);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm mã giảm giá", e);
        }
    }

    public void update(Voucher voucher) {
        String sql = "UPDATE vouchers SET code = ?, name = ?, discount_type = ?, discount_percent = ?, " +
                "discount_value = ?, min_order = ?, start_date = ?, expiry_date = ?, max_discount_amount = ?, " +
                "usage_limit = ?, max_uses_per_customer = ?, active = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            bindVoucher(ps, voucher);
            ps.setInt(13, voucher.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật mã giảm giá", e);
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

    /** Tổng số đơn chưa huỷ đã dùng mã này. */
    public int countUses(String code) {
        String sql = "SELECT COUNT(*) FROM orders WHERE voucher_code = ? AND status <> 'CANCELLED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm lượt dùng mã giảm giá", e);
        }
    }

    /** Số đơn chưa huỷ của một khách đã dùng mã này. */
    public int countUsesByUser(String code, int userId) {
        String sql = "SELECT COUNT(*) FROM orders WHERE voucher_code = ? AND user_id = ? AND status <> 'CANCELLED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm lượt dùng mã của khách", e);
        }
    }

    // ------------------- Hàm phụ -------------------

    private void bindVoucher(PreparedStatement ps, Voucher v) throws SQLException {
        ps.setString(1, v.getCode());
        ps.setString(2, v.getName());
        ps.setString(3, v.getDiscountType());
        ps.setInt(4, Voucher.TYPE_PERCENT.equals(v.getDiscountType()) ? v.getDiscountValue() : 0);
        ps.setInt(5, v.getDiscountValue());
        ps.setInt(6, v.getMinOrder());
        setDate(ps, 7, v.getStartDate());
        setDate(ps, 8, v.getExpiryDate());
        setNullableInt(ps, 9, v.getMaxDiscountAmount());
        setNullableInt(ps, 10, v.getUsageLimit());
        setNullableInt(ps, 11, v.getMaxUsesPerCustomer());
        ps.setBoolean(12, v.isActive());
    }

    private void setDate(PreparedStatement ps, int index, Date date) throws SQLException {
        if (date == null) {
            ps.setNull(index, Types.DATE);
        } else {
            ps.setDate(index, date);
        }
    }

    private void setNullableInt(PreparedStatement ps, int index, Integer value) throws SQLException {
        if (value == null) {
            ps.setNull(index, Types.INTEGER);
        } else {
            ps.setInt(index, value);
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
        voucher.setName(rs.getString("name"));

        String type = rs.getString("discount_type");
        if (type == null || type.isBlank()) {
            type = Voucher.TYPE_PERCENT;
        }
        voucher.setDiscountType(type);

        int value = rs.getInt("discount_value");
        if (value == 0 && Voucher.TYPE_PERCENT.equals(type)) {
            value = rs.getInt("discount_percent"); // tương thích dữ liệu cũ
        }
        voucher.setDiscountValue(value);
        voucher.setDiscountPercent(Voucher.TYPE_PERCENT.equals(type) ? value : 0);

        voucher.setMinOrder(rs.getInt("min_order"));
        voucher.setStartDate(rs.getDate("start_date"));
        voucher.setExpiryDate(rs.getDate("expiry_date"));
        voucher.setMaxDiscountAmount(getNullableInt(rs, "max_discount_amount"));
        voucher.setUsageLimit(getNullableInt(rs, "usage_limit"));
        voucher.setMaxUsesPerCustomer(getNullableInt(rs, "max_uses_per_customer"));
        voucher.setActive(rs.getBoolean("active"));
        voucher.setUsedCount(rs.getInt("used_count"));
        return voucher;
    }

    private Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}
