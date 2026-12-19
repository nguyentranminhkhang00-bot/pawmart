package vn.pawmart.dao;

import vn.pawmart.model.Order;
import vn.pawmart.model.OrderItem;
import vn.pawmart.model.RevenuePoint;
import vn.pawmart.util.DBConnection;
import vn.pawmart.util.OrderStatusRules;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Truy vấn bảng Orders + OrderDetails + Payments (database petshop, SQL Server).
 *
 * Các thao tác nhiều bước chạy trong transaction:
 *   - create(): tạo đơn + chi tiết + bản ghi thanh toán PENDING.
 *   - cancelPendingOrder(): khách tự huỷ đơn PENDING của mình.
 *   - adminUpdateStatus(): admin đổi trạng thái theo ma trận OrderStatusRules.
 */
public class OrderDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ------------------- Tạo đơn -------------------

    public void create(Order order, List<OrderItem> items) {
        String sqlOrder = "INSERT INTO Orders (OrderCode, CustomerID, CustomerName, CustomerPhone, ShippingAddress, " +
                "SubTotalAmount, DiscountID, DiscountCodeSnapshot, DiscountNameSnapshot, DiscountAmount, TotalAmount, " +
                "Status, Note, PaymentMethod, CreatedAt, UpdatedAt) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, SYSDATETIME(), SYSDATETIME())";
        String sqlItem = "INSERT INTO OrderDetails (OrderCode, VariantID, GoodName, VariantDescription, Quantity, " +
                "UnitPrice, TotalPrice, CreatedAt) VALUES (?, ?, ?, ?, ?, ?, ?, SYSDATETIME())";
        String sqlPayment = "INSERT INTO Payments (PayID, OrderCode, PaymentMethod, PaymentStatus, Amount) " +
                "VALUES (?, ?, ?, 'PENDING', ?)";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            if (order.getDiscountId() != null && !order.getDiscountId().isBlank()) {
                validateVoucher(conn, order);
            }

            String orderCode = nextOrderCode(conn);
            order.setOrderCode(orderCode);

            try (PreparedStatement ps = conn.prepareStatement(sqlOrder)) {
                ps.setString(1, orderCode);
                ps.setString(2, order.getCustomerId());
                ps.setString(3, order.getCustomerName());
                ps.setString(4, order.getCustomerPhone());
                ps.setString(5, order.getShippingAddress());
                ps.setInt(6, order.getSubtotal());
                ps.setString(7, order.getDiscountId());
                ps.setString(8, order.getDiscountCodeSnapshot());
                ps.setString(9, order.getDiscountNameSnapshot());
                ps.setInt(10, order.getDiscountAmount());
                ps.setInt(11, order.getTotal());
                ps.setString(12, order.getStatus());
                ps.setString(13, order.getNote());
                ps.setString(14, order.getPaymentMethod());
                ps.executeUpdate();
            }

            try (PreparedStatement psItem = conn.prepareStatement(sqlItem)) {
                for (OrderItem item : items) {
                    psItem.setString(1, orderCode);
                    psItem.setString(2, item.getVariantId());
                    psItem.setString(3, item.getGoodName());
                    psItem.setString(4, item.getVariantDescription());
                    psItem.setInt(5, item.getQuantity());
                    psItem.setInt(6, item.getUnitPrice());
                    psItem.setInt(7, item.getTotalPrice());
                    psItem.addBatch();
                }
                psItem.executeBatch();
            }

            try (PreparedStatement psPay = conn.prepareStatement(sqlPayment)) {
                psPay.setString(1, nextPayId(conn));
                psPay.setString(2, orderCode);
                psPay.setString(3, order.getPaymentMethod());
                psPay.setInt(4, order.getTotal());
                psPay.executeUpdate();
            }

            conn.commit();
        } catch (IllegalArgumentException e) {
            rollback(conn);
            throw e;
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Lỗi tạo đơn hàng", e);
        } finally {
            close(conn);
        }
    }

    /** Kiểm tra lại voucher trong transaction trước khi ghi đơn (ngăn dùng mã khoá/quá hạn/quá hạn mức). */
    private void validateVoucher(Connection conn, Order order) throws SQLException {
        String sql = "SELECT IsActive, StartDate, EndDate, MinOrderAmount, UsageLimit, MaxUsesPerCustomer, " +
                "DiscountCode FROM Discounts WHERE DiscountID = ?";

        boolean active;
        Date startDate;
        Date expiryDate;
        int minOrder;
        Integer usageLimit;
        Integer maxPerCustomer;
        String code;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, order.getDiscountId());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Mã giảm giá không tồn tại.");
                }
                active = rs.getBoolean("IsActive");
                startDate = rs.getDate("StartDate");
                expiryDate = rs.getDate("EndDate");
                minOrder = rs.getInt("MinOrderAmount");
                usageLimit = getNullableInt(rs, "UsageLimit");
                maxPerCustomer = getNullableInt(rs, "MaxUsesPerCustomer");
                code = rs.getString("DiscountCode");
            }
        }

        Date today = Date.valueOf(LocalDate.now());
        if (!active) {
            throw new IllegalArgumentException("Mã giảm giá đã bị khoá.");
        }
        if (startDate != null && startDate.after(today)) {
            throw new IllegalArgumentException("Mã giảm giá chưa đến ngày sử dụng.");
        }
        if (expiryDate != null && expiryDate.before(today)) {
            throw new IllegalArgumentException("Mã giảm giá đã hết hạn.");
        }
        if (order.getSubtotal() < minOrder) {
            throw new IllegalArgumentException("Đơn hàng chưa đủ giá trị tối thiểu của mã giảm giá.");
        }
        if (usageLimit != null && countVoucherUses(conn, code, null) >= usageLimit) {
            throw new IllegalArgumentException("Mã giảm giá đã hết lượt sử dụng.");
        }
        if (maxPerCustomer != null
                && countVoucherUses(conn, code, order.getCustomerId()) >= maxPerCustomer) {
            throw new IllegalArgumentException("Bạn đã dùng mã giảm giá này tối đa số lần cho phép.");
        }
    }

    private int countVoucherUses(Connection conn, String code, String customerId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Orders WHERE DiscountCodeSnapshot = ? AND Status <> 'CANCELLED'"
                + (customerId == null ? "" : " AND CustomerID = ?");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            if (customerId != null) {
                ps.setString(2, customerId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /** Mã đơn dạng OD##### (Orders.OrderCode varchar(10)), nối tiếp giá trị lớn nhất hiện có. */
    private String nextOrderCode(Connection conn) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(OrderCode, 3, 8) AS INT)) FROM Orders";
        int next;
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            next = (rs.next() && !rs.wasNull()) ? rs.getInt(1) + 1 : 1;
        }
        return String.format("OD%05d", next);
    }

    /** Mã thanh toán dạng P##### (Payments.PayID varchar(10)). */
    private String nextPayId(Connection conn) throws SQLException {
        String sql = "SELECT MAX(CAST(SUBSTRING(PayID, 2, 8) AS INT)) FROM Payments";
        int next;
        try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            next = (rs.next() && !rs.wasNull()) ? rs.getInt(1) + 1 : 1;
        }
        return String.format("P%05d", next);
    }

    // ------------------- Tìm đơn -------------------

    public Order findByCode(String orderCode) {
        String sql = "SELECT o.*, (SELECT TOP 1 p.PaymentMethod FROM Payments p " +
                "WHERE p.OrderCode = o.OrderCode ORDER BY p.PayID DESC) AS PaymentMethod " +
                "FROM Orders o WHERE o.OrderCode = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setItems(loadItems(conn, orderCode));
                    return order;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm đơn hàng", e);
        }
        return null;
    }

    /** Đơn của một khách, mới nhất trước. */
    public List<Order> findByCustomer(String customerId) {
        String sql = "SELECT o.*, (SELECT TOP 1 p.PaymentMethod FROM Payments p " +
                "WHERE p.OrderCode = o.OrderCode ORDER BY p.PayID DESC) AS PaymentMethod " +
                "FROM Orders o WHERE o.CustomerID = ? ORDER BY o.OrderCode DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setItems(loadItems(conn, order.getOrderCode()));
                    list.add(order);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách đơn", e);
        }
        return list;
    }

    /** Admin: lọc theo trạng thái (status rỗng = tất cả). */
    public List<Order> findAll(String status) {
        String sql = "SELECT o.*, (SELECT TOP 1 p.PaymentMethod FROM Payments p " +
                "WHERE p.OrderCode = o.OrderCode ORDER BY p.PayID DESC) AS PaymentMethod " +
                "FROM Orders o " +
                (status == null || status.isBlank() ? "" : "WHERE o.Status = ? ") +
                "ORDER BY o.OrderCode DESC";
        List<Order> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (status != null && !status.isBlank()) {
                ps.setString(1, status);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setItems(loadItems(conn, order.getOrderCode()));
                    list.add(order);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách đơn", e);
        }
        return list;
    }

    // ------------------- Huỷ đơn + đổi trạng thái -------------------

    /** Khách tự huỷ đơn của mình, chỉ khi đơn đang PENDING. */
    public boolean cancelPendingOrder(String orderCode, String customerId) {
        String sql = "UPDATE Orders SET Status = 'CANCELLED', UpdatedAt = SYSDATETIME() " +
                "WHERE OrderCode = ? AND CustomerID = ? AND Status = 'PENDING'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderCode);
            ps.setString(2, customerId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi huỷ đơn hàng", e);
        }
    }

    /**
     * Admin cập nhật trạng thái theo ma trận OrderStatusRules.
     * currentStatus đọc trước được đưa vào điều kiện WHERE để không ghi đè nếu đơn vừa đổi trạng thái.
     */
    public boolean adminUpdateStatus(String orderCode, String currentStatus, String targetStatus) {
        if (!OrderStatusRules.canAdminTransition(currentStatus, targetStatus)) {
            return false;
        }
        String sql = "UPDATE Orders SET Status = ?, UpdatedAt = SYSDATETIME() WHERE OrderCode = ? AND Status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, targetStatus);
            ps.setString(2, orderCode);
            ps.setString(3, currentStatus);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật trạng thái đơn hàng", e);
        }
    }

    // ------------------- Thống kê cho dashboard -------------------

    public int countAll() {
        return countQuery("SELECT COUNT(*) FROM Orders");
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM Orders WHERE Status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm đơn hàng", e);
        }
    }

    /** Doanh thu chỉ tính các đơn đã COMPLETED. */
    public long totalRevenue() {
        String sql = "SELECT COALESCE(SUM(TotalAmount), 0) FROM Orders WHERE Status = 'COMPLETED'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tính doanh thu", e);
        }
    }

    /** Doanh thu các ngày có đơn COMPLETED trong năm được chọn. */
    public List<RevenuePoint> revenueByDay(int year) {
        String sql = "SELECT CAST(CreatedAt AS DATE) AS revenue_date, SUM(TotalAmount) AS amount, COUNT(*) AS order_count " +
                "FROM Orders WHERE Status = 'COMPLETED' AND YEAR(CreatedAt) = ? " +
                "GROUP BY CAST(CreatedAt AS DATE) ORDER BY revenue_date";
        List<RevenuePoint> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date day = rs.getDate("revenue_date");
                    String period = day == null ? "" : day.toLocalDate().format(DAY_FORMAT);
                    list.add(new RevenuePoint(period, rs.getLong("amount"), rs.getLong("order_count")));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thống kê doanh thu theo ngày", e);
        }
        return list;
    }

    /** Doanh thu 12 tháng của năm được chọn (tháng không có đơn = 0). */
    public List<RevenuePoint> revenueByMonth(int year) {
        long[] amounts = new long[13];
        long[] counts = new long[13];
        String sql = "SELECT MONTH(CreatedAt) AS revenue_month, SUM(TotalAmount) AS amount, COUNT(*) AS order_count " +
                "FROM Orders WHERE Status = 'COMPLETED' AND YEAR(CreatedAt) = ? GROUP BY MONTH(CreatedAt)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, year);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int month = rs.getInt("revenue_month");
                    if (month >= 1 && month <= 12) {
                        amounts[month] = rs.getLong("amount");
                        counts[month] = rs.getLong("order_count");
                    }
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thống kê doanh thu theo tháng", e);
        }
        List<RevenuePoint> list = new ArrayList<>();
        for (int month = 1; month <= 12; month++) {
            list.add(new RevenuePoint(String.format("Tháng %02d/%d", month, year), amounts[month], counts[month]));
        }
        return list;
    }

    /** Doanh thu theo từng năm (mới nhất trước). */
    public List<RevenuePoint> revenueByYear() {
        String sql = "SELECT YEAR(CreatedAt) AS revenue_year, SUM(TotalAmount) AS amount, COUNT(*) AS order_count " +
                "FROM Orders WHERE Status = 'COMPLETED' GROUP BY YEAR(CreatedAt) ORDER BY revenue_year DESC";
        List<RevenuePoint> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new RevenuePoint(String.valueOf(rs.getInt("revenue_year")),
                        rs.getLong("amount"), rs.getLong("order_count")));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thống kê doanh thu theo năm", e);
        }
        return list;
    }

    /** Đếm số đơn theo từng trạng thái để hiện dashboard. */
    public Map<String, Integer> statusCounts() {
        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("PENDING", 0);
        result.put("CONFIRMED", 0);
        result.put("SHIPPING", 0);
        result.put("COMPLETED", 0);
        result.put("CANCELLED", 0);

        String sql = "SELECT Status, COUNT(*) FROM Orders GROUP BY Status";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString(1), rs.getInt(2));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thống kê trạng thái", e);
        }
        return result;
    }

    // ------------------- Hàm phụ -------------------

    private List<OrderItem> loadItems(Connection conn, String orderCode) throws SQLException {
        String sql = "SELECT ODetailID, OrderCode, VariantID, GoodName, VariantDescription, Quantity, " +
                "UnitPrice, TotalPrice FROM OrderDetails WHERE OrderCode = ? ORDER BY ODetailID";
        List<OrderItem> items = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, orderCode);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getLong("ODetailID"));
                    item.setOrderCode(rs.getString("OrderCode"));
                    item.setVariantId(rs.getString("VariantID"));
                    item.setGoodName(rs.getString("GoodName"));
                    item.setVariantDescription(rs.getString("VariantDescription"));
                    item.setQuantity(rs.getInt("Quantity"));
                    item.setUnitPrice(rs.getInt("UnitPrice"));
                    item.setTotalPrice(rs.getInt("TotalPrice"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderCode(rs.getString("OrderCode"));
        order.setCustomerId(rs.getString("CustomerID"));
        order.setCustomerName(rs.getString("CustomerName"));
        order.setCustomerPhone(rs.getString("CustomerPhone"));
        order.setShippingAddress(rs.getString("ShippingAddress"));
        order.setSubtotal(rs.getInt("SubTotalAmount"));
        order.setDiscountId(rs.getString("DiscountID"));
        order.setDiscountCodeSnapshot(rs.getString("DiscountCodeSnapshot"));
        order.setDiscountNameSnapshot(rs.getString("DiscountNameSnapshot"));
        order.setDiscountAmount(rs.getInt("DiscountAmount"));
        order.setTotal(rs.getInt("TotalAmount"));
        order.setStatus(rs.getString("Status"));
        order.setNote(rs.getString("Note"));
        order.setPaymentMethod(rs.getString("PaymentMethod"));

        Timestamp createdAt = rs.getTimestamp("CreatedAt");
        if (createdAt != null) {
            order.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));
        }
        Timestamp updatedAt = rs.getTimestamp("UpdatedAt");
        if (updatedAt != null) {
            order.setUpdatedAt(updatedAt.toLocalDateTime().format(DATE_FORMAT));
        } else {
            order.setUpdatedAt(order.getCreatedAt());
        }
        return order;
    }

    private Integer getNullableInt(ResultSet rs, String column) throws SQLException {
        int value = rs.getInt(column);
        return rs.wasNull() ? null : value;
    }

    private int countQuery(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm dữ liệu", e);
        }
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
