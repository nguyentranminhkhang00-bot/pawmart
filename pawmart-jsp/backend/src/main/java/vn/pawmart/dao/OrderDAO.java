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
import java.sql.Types;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Truy vấn bảng orders + order_items + payments.
 *
 * Các thao tác nhiều bước đều chạy trong transaction:
 *   - create(): tạo đơn + chi tiết + trừ kho + cộng/trừ điểm + tạo bản ghi thanh toán.
 *   - cancelPendingOrder(): khách huỷ đơn PENDING + hoàn kho/điểm.
 *   - adminUpdateStatus(): admin đổi trạng thái theo ma trận + hoàn kho/điểm nếu huỷ.
 */
public class OrderDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");
    private static final DateTimeFormatter DAY_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // ------------------- Tạo đơn -------------------

    public void create(Order order, List<OrderItem> items) {
        String sqlOrder = "INSERT INTO orders (code, user_id, receiver_name, phone, address, note, " +
                "subtotal, shipping_fee, voucher_code, discount_amount, points_used, total, status, payment_method) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlItem = "INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity) " +
                "VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE products SET stock = stock - ?, sold_count = sold_count + ? " +
                "WHERE id = ? AND stock >= ? AND active = TRUE AND deleted = FALSE";
        String sqlPayment = "INSERT INTO payments (order_id, order_code, payment_method, amount, status) " +
                "VALUES (?, ?, ?, ?, 'PENDING')";
        String sqlPoints = "UPDATE users SET points = points + ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // bắt đầu transaction

            // Kiểm tra lại voucher ngay trong transaction (khoá dòng voucher) để tránh
            // hai khách cùng dùng lượt cuối cùng hoặc dùng quá giới hạn của mình.
            if (order.getVoucherCode() != null && !order.getVoucherCode().isBlank()) {
                lockAndValidateVoucher(conn, order);
            }

            // Khóa dòng user để kiểm tra điểm ngay trong transaction:
            // tránh 2 tab cùng bấm đặt hàng dùng trùng một số điểm.
            if (order.getPointsUsed() > 0) {
                int availablePoints;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT points FROM users WHERE id = ? FOR UPDATE")) {
                    ps.setInt(1, order.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            throw new IllegalArgumentException("Không tìm thấy tài khoản khách hàng.");
                        }
                        availablePoints = rs.getInt("points");
                    }
                }
                if (order.getPointsUsed() > availablePoints) {
                    throw new IllegalArgumentException("Bạn chỉ còn " + availablePoints
                            + " điểm, không đủ dùng " + order.getPointsUsed() + " điểm.");
                }
            }

            int orderId;
            try (PreparedStatement ps = conn.prepareStatement(sqlOrder, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, order.getCode());
                ps.setInt(2, order.getUserId());
                ps.setString(3, order.getReceiverName());
                ps.setString(4, order.getPhone());
                ps.setString(5, order.getAddress());
                ps.setString(6, order.getNote());
                ps.setInt(7, order.getSubtotal());
                ps.setInt(8, order.getShippingFee());
                ps.setString(9, order.getVoucherCode());
                ps.setInt(10, order.getDiscountAmount());
                ps.setInt(11, order.getPointsUsed());
                ps.setInt(12, order.getTotal());
                ps.setString(13, order.getStatus());
                ps.setString(14, order.getPaymentMethod());
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    keys.next();
                    orderId = keys.getInt(1);
                }
            }

            try (PreparedStatement psItem = conn.prepareStatement(sqlItem);
                 PreparedStatement psStock = conn.prepareStatement(sqlStock)) {

                for (OrderItem item : items) {
                    psItem.setInt(1, orderId);
                    psItem.setInt(2, item.getProductId());
                    psItem.setString(3, item.getProductName());
                    psItem.setInt(4, item.getUnitPrice());
                    psItem.setInt(5, item.getQuantity());
                    psItem.addBatch();

                    psStock.setInt(1, item.getQuantity());
                    psStock.setInt(2, item.getQuantity());
                    psStock.setInt(3, item.getProductId());
                    psStock.setInt(4, item.getQuantity());
                    psStock.addBatch();
                }
                psItem.executeBatch();

                int[] stockResults = psStock.executeBatch();
                for (int result : stockResults) {
                    if (result == 0 || result == Statement.EXECUTE_FAILED) {
                        throw new IllegalArgumentException(
                                "Sản phẩm trong giỏ vừa hết hàng hoặc không còn được bán. Vui lòng kiểm tra lại giỏ hàng.");
                    }
                }
            }

            // Tạo bản ghi thanh toán PENDING cho đơn (COD hay chuyển khoản đều chờ xử lý).
            try (PreparedStatement psPay = conn.prepareStatement(sqlPayment)) {
                psPay.setInt(1, orderId);
                psPay.setString(2, order.getCode());
                psPay.setString(3, order.getPaymentMethod());
                psPay.setInt(4, order.getTotal());
                psPay.executeUpdate();
            }

            // Điểm: trừ điểm khách đã tiêu, cộng điểm tích luỹ mới (10.000đ = 1 điểm).
            int earnedPoints = order.getTotal() / 10000;
            try (PreparedStatement ps = conn.prepareStatement(sqlPoints)) {
                ps.setInt(1, earnedPoints - order.getPointsUsed());
                ps.setInt(2, order.getUserId());
                ps.executeUpdate();
            }

            conn.commit();
            order.setId(orderId);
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

    /** Kiểm tra voucher lần cuối khi tạo đơn; ném IllegalArgumentException với thông báo tiếng Việt. */
    private void lockAndValidateVoucher(Connection conn, Order order) throws SQLException {
        String sql = "SELECT active, start_date, expiry_date, min_order, usage_limit, max_uses_per_customer " +
                "FROM vouchers WHERE code = ? FOR UPDATE";

        boolean active;
        Date startDate;
        Date expiryDate;
        int minOrder;
        Integer usageLimit;
        Integer maxPerCustomer;

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, order.getVoucherCode());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("Mã giảm giá không tồn tại.");
                }
                active = rs.getBoolean("active");
                startDate = rs.getDate("start_date");
                expiryDate = rs.getDate("expiry_date");
                minOrder = rs.getInt("min_order");
                usageLimit = getNullableInt(rs, "usage_limit");
                maxPerCustomer = getNullableInt(rs, "max_uses_per_customer");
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
        if (usageLimit != null && countVoucherUses(conn, order.getVoucherCode(), null) >= usageLimit) {
            throw new IllegalArgumentException("Mã giảm giá đã hết lượt sử dụng.");
        }
        if (maxPerCustomer != null
                && countVoucherUses(conn, order.getVoucherCode(), order.getUserId()) >= maxPerCustomer) {
            throw new IllegalArgumentException("Bạn đã dùng mã giảm giá này tối đa số lần cho phép.");
        }
    }

    private int countVoucherUses(Connection conn, String code, Integer userId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM orders WHERE voucher_code = ? AND status <> 'CANCELLED'"
                + (userId == null ? "" : " AND user_id = ?");
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, code);
            if (userId != null) {
                ps.setInt(2, userId);
            }
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // ------------------- Tìm đơn -------------------

    public Order findByCode(String code) {
        String sql = "SELECT * FROM orders WHERE code = ?";
        return queryOne(sql, code);
    }

    public Order findById(int id) {
        String sql = "SELECT * FROM orders WHERE id = ?";
        return queryOne(sql, id);
    }

    public List<Order> findByUser(int userId) {
        String sql = "SELECT * FROM orders WHERE user_id = ? ORDER BY id DESC";
        return queryOrders(sql, userId);
    }

    /** Admin: lọc theo trạng thái (status = null để lấy tất cả). */
    public List<Order> findAll(String status) {
        String sql = "SELECT * FROM orders " +
                (status == null || status.isBlank() ? "" : "WHERE status = ? ") +
                "ORDER BY id DESC";
        return queryOrders(sql, status);
    }

    // ------------------- Huỷ đơn + đổi trạng thái -------------------

    /**
     * Khách tự huỷ đơn của mình, chỉ khi đơn đang PENDING.
     * Hoàn lại tồn kho và điểm trong cùng transaction.
     */
    public boolean cancelPendingOrder(String code, int userId) {
        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            int orderId;
            int total;
            int pointsUsed;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT id, total, points_used FROM orders " +
                    "WHERE code = ? AND user_id = ? AND status = 'PENDING' FOR UPDATE")) {
                ps.setString(1, code);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    orderId = rs.getInt("id");
                    total = rs.getInt("total");
                    pointsUsed = rs.getInt("points_used");
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE orders SET status = 'CANCELLED', updated_at = CURRENT_TIMESTAMP WHERE id = ?")) {
                ps.setInt(1, orderId);
                ps.executeUpdate();
            }

            restoreAfterCancel(conn, orderId, userId, total, pointsUsed);
            conn.commit();
            return true;
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Lỗi huỷ đơn hàng", e);
        } finally {
            close(conn);
        }
    }

    /**
     * Admin cập nhật trạng thái theo ma trận OrderStatusRules.
     * Truyền currentStatus đã đọc trước đó để câu UPDATE không ghi đè nếu trạng thái vừa đổi.
     */
    public boolean adminUpdateStatus(int orderId, String currentStatus, String targetStatus) {
        if (!OrderStatusRules.canAdminTransition(currentStatus, targetStatus)) {
            return false;
        }

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            String actualStatus;
            int userId;
            int total;
            int pointsUsed;
            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT status, user_id, total, points_used FROM orders WHERE id = ? FOR UPDATE")) {
                ps.setInt(1, orderId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        conn.rollback();
                        return false;
                    }
                    actualStatus = rs.getString("status");
                    userId = rs.getInt("user_id");
                    total = rs.getInt("total");
                    pointsUsed = rs.getInt("points_used");
                }
            }

            if (!OrderStatusRules.canAdminTransition(actualStatus, targetStatus)) {
                conn.rollback();
                return false;
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE orders SET status = ?, updated_at = CURRENT_TIMESTAMP WHERE id = ? AND status = ?")) {
                ps.setString(1, targetStatus);
                ps.setInt(2, orderId);
                ps.setString(3, actualStatus);
                if (ps.executeUpdate() != 1) {
                    conn.rollback();
                    return false;
                }
            }

            if ("CANCELLED".equals(targetStatus)) {
                restoreAfterCancel(conn, orderId, userId, total, pointsUsed);
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollback(conn);
            throw new RuntimeException("Lỗi cập nhật trạng thái đơn hàng", e);
        } finally {
            close(conn);
        }
    }

    /**
     * Hoàn tác khi đơn bị huỷ: cộng lại tồn kho, giảm sold_count,
     * hoàn điểm khách đã dùng và trừ lại điểm đã tích từ đơn này.
     */
    private void restoreAfterCancel(Connection conn, int orderId, int userId, int total, int pointsUsed)
            throws SQLException {
        String sqlItems = "SELECT product_id, quantity FROM order_items WHERE order_id = ?";
        String sqlStock = "UPDATE products SET stock = stock + ?, " +
                "sold_count = CASE WHEN sold_count >= ? THEN sold_count - ? ELSE 0 END WHERE id = ?";

        try (PreparedStatement psItems = conn.prepareStatement(sqlItems);
             PreparedStatement psStock = conn.prepareStatement(sqlStock)) {
            psItems.setInt(1, orderId);
            try (ResultSet rs = psItems.executeQuery()) {
                while (rs.next()) {
                    int productId = rs.getInt("product_id");
                    int quantity = rs.getInt("quantity");
                    if (productId > 0 && quantity > 0) {
                        psStock.setInt(1, quantity);
                        psStock.setInt(2, quantity);
                        psStock.setInt(3, quantity);
                        psStock.setInt(4, productId);
                        psStock.addBatch();
                    }
                }
            }
            psStock.executeBatch();
        }

        int earnedPoints = total / 10000;
        int netPoints = pointsUsed - earnedPoints; // đảo ngược thay đổi điểm lúc tạo đơn
        if (netPoints != 0) {
            String sqlPoints = "UPDATE users SET points = CASE WHEN points + ? < 0 THEN 0 ELSE points + ? END " +
                    "WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sqlPoints)) {
                ps.setInt(1, netPoints);
                ps.setInt(2, netPoints);
                ps.setInt(3, userId);
                ps.executeUpdate();
            }
        }
    }

    // ------------------- Thống kê cho dashboard -------------------

    public int countAll() {
        return countQuery("SELECT COUNT(*) FROM orders");
    }

    public int countByStatus(String status) {
        String sql = "SELECT COUNT(*) FROM orders WHERE status = ?";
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

    /** Doanh thu chỉ tính các đơn đã COMPLETED (đơn huỷ/chưa xong không tính). */
    public long totalRevenue() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM orders WHERE status = 'COMPLETED'";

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
        String sql = "SELECT CAST(created_at AS DATE) AS revenue_date, SUM(total) AS amount, COUNT(*) AS order_count " +
                "FROM orders WHERE status = 'COMPLETED' AND YEAR(created_at) = ? " +
                "GROUP BY CAST(created_at AS DATE) ORDER BY revenue_date";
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
        String sql = "SELECT MONTH(created_at) AS revenue_month, SUM(total) AS amount, COUNT(*) AS order_count " +
                "FROM orders WHERE status = 'COMPLETED' AND YEAR(created_at) = ? " +
                "GROUP BY MONTH(created_at)";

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
        String sql = "SELECT YEAR(created_at) AS revenue_year, SUM(total) AS amount, COUNT(*) AS order_count " +
                "FROM orders WHERE status = 'COMPLETED' GROUP BY YEAR(created_at) ORDER BY revenue_year DESC";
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

        String sql = "SELECT status, COUNT(*) FROM orders GROUP BY status";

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

    private Order queryOne(String sql, Object param) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setObject(1, param);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setItems(loadItems(conn, order.getId()));
                    return order;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tìm đơn hàng", e);
        }
        return null;
    }

    private List<Order> queryOrders(String sql, Object param) {
        List<Order> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            if (param != null && !(param instanceof String && ((String) param).isBlank())) {
                ps.setObject(1, param);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Order order = mapOrder(rs);
                    order.setItems(loadItems(conn, order.getId()));
                    list.add(order);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách đơn", e);
        }
        return list;
    }

    private List<OrderItem> loadItems(Connection conn, int orderId) throws SQLException {
        String sql = "SELECT oi.id, oi.order_id, oi.product_id, oi.product_name, oi.unit_price, " +
                "oi.quantity, p.image FROM order_items oi " +
                "LEFT JOIN products p ON p.id = oi.product_id WHERE oi.order_id = ?";
        List<OrderItem> items = new ArrayList<>();

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    OrderItem item = new OrderItem();
                    item.setId(rs.getInt("id"));
                    item.setOrderId(rs.getInt("order_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setProductName(rs.getString("product_name"));
                    item.setUnitPrice(rs.getInt("unit_price"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setImage(rs.getString("image"));
                    items.add(item);
                }
            }
        }
        return items;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setCode(rs.getString("code"));
        order.setUserId(rs.getInt("user_id"));
        order.setReceiverName(rs.getString("receiver_name"));
        order.setPhone(rs.getString("phone"));
        order.setAddress(rs.getString("address"));
        order.setNote(rs.getString("note"));
        order.setSubtotal(rs.getInt("subtotal"));
        order.setShippingFee(rs.getInt("shipping_fee"));
        order.setVoucherCode(rs.getString("voucher_code"));
        order.setDiscountAmount(rs.getInt("discount_amount"));
        order.setPointsUsed(rs.getInt("points_used"));
        order.setTotal(rs.getInt("total"));
        order.setStatus(rs.getString("status"));
        order.setPaymentMethod(rs.getString("payment_method"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) {
            order.setCreatedAt(createdAt.toLocalDateTime().format(DATE_FORMAT));
        }
        Timestamp updatedAt = rs.getTimestamp("updated_at");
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
