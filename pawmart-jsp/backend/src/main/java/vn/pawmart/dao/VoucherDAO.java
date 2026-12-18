package vn.pawmart.dao;

import vn.pawmart.model.Voucher;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng Discounts (mã giảm giá của shop):
 *   - Khách: xem mã đang bật, trong khoảng StartDate..EndDate.
 *   - Admin: xem tất cả, thêm/sửa, bật/tắt.
 *   - Checkout: đếm số lượt đã dùng (không tính đơn CANCELLED) để kiểm tra giới hạn.
 */
public class VoucherDAO {

    private static final String BASE_SELECT =
            "SELECT d.*, " +
            "(SELECT COUNT(*) FROM Orders o WHERE o.DiscountCodeSnapshot = d.DiscountCode " +
            "AND o.Status <> 'CANCELLED') AS used_count " +
            "FROM Discounts d ";

    /** Mọi mã (kể cả đã hết hạn/đã tắt) cho trang quản trị. */
    public List<Voucher> findAll() {
        return query(BASE_SELECT + "ORDER BY d.DiscountID DESC");
    }

    /** Mã đang bật và nằm trong khoảng StartDate..EndDate — cho trang chủ + /vouchers. */
    public List<Voucher> findActiveList() {
        String sql = BASE_SELECT +
                "WHERE d.IsActive = 1 " +
                "AND (d.StartDate IS NULL OR d.StartDate <= SYSDATETIME()) " +
                "AND (d.EndDate IS NULL OR d.EndDate >= SYSDATETIME()) " +
                "ORDER BY d.EndDate, d.DiscountID DESC";
        return query(sql);
    }

    public Voucher findByCode(String code) {
        String sql = BASE_SELECT + "WHERE d.DiscountCode = ?";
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

    public Voucher findById(String discountId) {
        String sql = BASE_SELECT + "WHERE d.DiscountID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, discountId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapVoucher(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm mã giảm giá", e);
        }
    }

    /** Thêm mã mới, DiscountID do app sinh dạng D0005... */
    public void insert(Voucher voucher) {
        String sql = "INSERT INTO Discounts (DiscountID, DiscountCode, DiscountName, DiscountType, DiscountValue, " +
                "MinOrderAmount, StartDate, EndDate, MaxDiscountAmount, UsageLimit, MaxUsesPerCustomer, IsActive) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        String discountId = nextDiscountId();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, discountId);
            bindVoucher(ps, voucher, 2);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm mã giảm giá", e);
        }
        voucher.setId(discountId);
    }

    public void update(Voucher voucher) {
        String sql = "UPDATE Discounts SET DiscountCode = ?, DiscountName = ?, DiscountType = ?, " +
                "DiscountValue = ?, MinOrderAmount = ?, StartDate = ?, EndDate = ?, " +
                "MaxDiscountAmount = ?, UsageLimit = ?, MaxUsesPerCustomer = ?, IsActive = ? " +
                "WHERE DiscountID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindVoucher(ps, voucher, 1);
            ps.setString(12, voucher.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật mã giảm giá", e);
        }
    }

    public void setActive(String discountId, boolean active) {
        String sql = "UPDATE Discounts SET IsActive = ?, UpdatedAt = SYSDATETIME() WHERE DiscountID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, active ? 1 : 0);
            ps.setString(2, discountId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật mã giảm giá", e);
        }
    }

    /** Tổng số đơn chưa huỷ đã dùng mã này. */
    public int countUses(String code) {
        String sql = "SELECT COUNT(*) FROM Orders WHERE DiscountCodeSnapshot = ? AND Status <> 'CANCELLED'";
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
    public int countUsesByUser(String code, String customerId) {
        String sql = "SELECT COUNT(*) FROM Orders WHERE DiscountCodeSnapshot = ? " +
                "AND CustomerID = ? AND Status <> 'CANCELLED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            ps.setString(2, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm lượt dùng mã của khách", e);
        }
    }

    // ------------------- Hàm phụ -------------------

    private String nextDiscountId() {
        String sql = "SELECT MAX(CAST(SUBSTRING(DiscountID, 2, 4) AS INT)) FROM Discounts";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int next = 1;
            if (rs.next() && !rs.wasNull()) {
                next = rs.getInt(1) + 1;
            }
            return String.format("D%04d", next);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi sinh mã giảm giá", e);
        }
    }

    /** Gắn các trường của voucher bắt đầu từ chỉ số cột first (do DiscountID ở trước). */
    private void bindVoucher(PreparedStatement ps, Voucher v, int first) throws SQLException {
        ps.setString(first + 0, v.getCode());
        ps.setString(first + 1, v.getName());
        ps.setString(first + 2, Voucher.TYPE_PERCENT.equals(v.getDiscountType()) ? "PERCENT" : "FIXED");
        ps.setInt(first + 3, v.getDiscountValue());
        ps.setInt(first + 4, v.getMinOrder());
        setDateTime(ps, first + 5, v.getStartDate());
        setDateTime(ps, first + 6, v.getExpiryDate());
        setNullableInt(ps, first + 7, v.getMaxDiscountAmount());
        setNullableInt(ps, first + 8, v.getUsageLimit());
        setNullableInt(ps, first + 9, v.getMaxUsesPerCustomer());
        ps.setInt(first + 10, v.isActive() ? 1 : 0);
    }

    private void setDateTime(PreparedStatement ps, int index, Date date) throws SQLException {
        if (date == null) {
            ps.setNull(index, Types.TIMESTAMP);
        } else {
            ps.setTimestamp(index, new Timestamp(date.getTime()));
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
        voucher.setId(rs.getString("DiscountID"));
        voucher.setCode(rs.getString("DiscountCode"));
        voucher.setName(rs.getString("DiscountName"));

        String type = rs.getString("DiscountType");
        if (type == null || type.isBlank()) {
            type = Voucher.TYPE_PERCENT;
        }
        voucher.setDiscountType(type);
        voucher.setDiscountValue(rs.getInt("DiscountValue"));

        voucher.setMinOrder(rs.getInt("MinOrderAmount"));
        voucher.setStartDate(toSqlDate(rs, "StartDate"));
        voucher.setExpiryDate(toSqlDate(rs, "EndDate"));
        voucher.setMaxDiscountAmount(getNullableInt(rs, "MaxDiscountAmount"));
        voucher.setUsageLimit(getNullableInt(rs, "UsageLimit"));
        voucher.setMaxUsesPerCustomer(getNullableInt(rs, "MaxUsesPerCustomer"));
        voucher.setActive(rs.getBoolean("IsActive"));
        voucher.setUsedCount(rs.getInt("used_count"));
        return voucher;
    }

    private Date toSqlDate(ResultSet rs, String column) throws SQLException {
        Timestamp ts = rs.getTimestamp(column);
        return ts == null ? null : new Date(ts.getTime());
    }

    private Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }
}
