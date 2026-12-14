package vn.pawmart.dao;

import vn.pawmart.model.Order;
import vn.pawmart.model.OrderItem;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Truy vấn bảng orders + order_items.
 *
 * Hàm create() chạy trong MỘT transaction:
 *   thêm đơn → thêm chi tiết → trừ kho → cập nhật điểm (trừ điểm đã tiêu, cộng điểm tích luỹ).
 * Nếu bước nào lỗi thì rollback, dữ liệu không bị lệch.
 */
public class OrderDAO {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public void create(Order order, List<OrderItem> items) {
        String sqlOrder = "INSERT INTO orders (code, user_id, receiver_name, phone, address, note, " +
                "subtotal, shipping_fee, voucher_code, discount_amount, points_used, total, status, payment_method) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlItem = "INSERT INTO order_items (order_id, product_id, product_name, unit_price, quantity) " +
                "VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE products SET stock = stock - ?, sold_count = sold_count + ? WHERE id = ?";
        String sqlPoints = "UPDATE users SET points = points + ? WHERE id = ?";

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); // bắt đầu transaction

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
                    psStock.addBatch();
                }
                psItem.executeBatch();
                psStock.executeBatch();
            }

            // Điểm: trừ điểm khách đã tiêu ở đơn này, cộng điểm tích luỹ từ tổng tiền phải trả
            // (10.000đ = 1 điểm). Làm ngay trong transaction nên không lo trừ 2 lần hay mất điểm.
            int earnedPoints = order.getTotal() / 10000;
            try (PreparedStatement ps = conn.prepareStatement(sqlPoints)) {
                ps.setInt(1, earnedPoints - order.getPointsUsed());
                ps.setInt(2, order.getUserId());
                ps.executeUpdate();
            }

            conn.commit();
            order.setId(orderId);
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignored) {
                    // không làm gì được nữa
                }
            }
            throw new RuntimeException("Lỗi tạo đơn hàng", e);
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

    public Order findByCode(String code) {
        String sql = "SELECT * FROM orders WHERE code = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, code);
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

    public void updateStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, orderId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật trạng thái đơn", e);
        }
    }

    // ------------------- Thống kê cho dashboard -------------------

    public int countAll() {
        return countQuery("SELECT COUNT(*) FROM orders");
    }

    public int countByStatus(String status) {
        return countQuery("SELECT COUNT(*) FROM orders WHERE status = '" + status + "'");
    }

    public long totalRevenue() {
        String sql = "SELECT COALESCE(SUM(total), 0) FROM orders WHERE status <> 'CANCELLED'";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            rs.next();
            return rs.getLong(1);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi tính doanh thu", e);
        }
    }

    /** Đếm số đơn theo từng trạng thái để hiện trên dashboard. */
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
        return order;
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
}
