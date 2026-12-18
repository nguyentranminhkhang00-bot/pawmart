package vn.pawmart.dao;

import vn.pawmart.model.Product;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng Goods + GoodVariants (SQL Server, database petshop).
 * Giá hiển thị của sản phẩm là giá thấp nhất trong các biến thể đang hoạt động.
 */
public class ProductDAO {

    private static final String BASE_SELECT =
            "g.GoodID, g.CategoryID, g.GoodName, g.GoodDescript, g.ImageURL, " +
            "g.IsDeleted, c.CategoryName AS CategoryName, " +
            "ISNULL((SELECT MIN(v.Price) FROM GoodVariants v " +
            "WHERE v.GoodID = g.GoodID AND v.IsActive = 1), 0) AS MinPrice " +
            "FROM Goods g JOIN Categories c ON c.CategoryID = g.CategoryID ";

    /** Sản phẩm "nổi bật" cho trang chủ: mới nhất (không có cột sold_count). */
    public List<Product> findFeatured(int limit) {
        String sql = "SELECT TOP " + limit + " " + BASE_SELECT +
                "WHERE g.IsDeleted = 0 ORDER BY g.CreatedAt DESC";
        return queryList(sql, List.of());
    }

    public List<String> findBrands() {
        return new ArrayList<>();
    }

    public List<String> findProductNames() {
        String sql = "SELECT GoodName FROM Goods WHERE IsDeleted = 0 ORDER BY GoodName";
        List<String> names = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                names.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy gợi ý tìm kiếm", e);
        }
        return names;
    }

    public List<Product> findRelated(String categoryId, String excludeId, int limit) {
        String sql = "SELECT TOP " + limit + " " + BASE_SELECT +
                "WHERE g.IsDeleted = 0 AND g.CategoryID = ? AND g.GoodID <> ? ORDER BY g.CreatedAt DESC";
        return queryList(sql, List.of(categoryId, excludeId));
    }

    /**
     * Tìm kiếm + lọc + sắp xếp + phân trang cho trang /products (T-SQL).
     */
    public List<Product> search(String keyword, String categoryId, String petType,
                                String sort, int offset, int limit) {

        StringBuilder sql = new StringBuilder("SELECT " + BASE_SELECT + "WHERE g.IsDeleted = 0 ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, categoryId);
        sql.append(orderBy(sort));
        sql.append(" OFFSET ? ROWS FETCH NEXT ? ROWS ONLY");
        params.add(offset);
        params.add(limit);

        return queryList(sql.toString(), params);
    }

    public int count(String keyword, String categoryId, String petType) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM Goods g WHERE g.IsDeleted = 0 ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, categoryId);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm sản phẩm", e);
        }
    }

    public Product findById(String id) {
        List<Product> list = queryList("SELECT " + BASE_SELECT + "WHERE g.GoodID = ?", List.of(id));
        return list.isEmpty() ? null : list.get(0);
    }

    // ------------------- Phần dành cho admin -------------------

    public List<Product> adminSearch(String keyword) {
        StringBuilder sql = new StringBuilder("SELECT " + BASE_SELECT + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND g.GoodName LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }
        sql.append("ORDER BY g.GoodID DESC");

        return queryList(sql.toString(), params);
    }

    public int countAll() {
        return simpleCount("SELECT COUNT(*) FROM Goods WHERE IsDeleted = 0");
    }

    public int countDeleted() {
        return simpleCount("SELECT COUNT(*) FROM Goods WHERE IsDeleted = 1");
    }

    public int countTotal() {
        return simpleCount("SELECT COUNT(*) FROM Goods");
    }

    public int countActiveOnSale() {
        return countAll();
    }

    /** Không có cột bán chạy trong DB petshop => lấy sản phẩm mới nhất cho dashboard. */
    public List<Product> findTopSelling(int limit) {
        String sql = "SELECT TOP " + limit + " " + BASE_SELECT + "WHERE g.IsDeleted = 0 ORDER BY g.CreatedAt DESC";
        return queryList(sql, List.of());
    }

    private int simpleCount(String sql) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đếm sản phẩm", e);
        }
    }

    public String nextGoodId() {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT MAX(CAST(SUBSTRING(GoodID, 2, 5) AS INT)) FROM Goods");
             ResultSet rs = ps.executeQuery()) {
            int next = rs.next() ? rs.getInt(1) : 0;
            return String.format("G%05d", next + 1);
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi sinh mã sản phẩm", e);
        }
    }

    public void insert(Product p) {
        String sql = "INSERT INTO Goods (GoodID, CategoryID, GoodName, GoodDescript, ImageURL, IsDeleted) " +
                "VALUES (?, ?, ?, ?, ?, 0)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getId());
            ps.setString(2, p.getCategoryId());
            ps.setString(3, p.getName());
            ps.setString(4, p.getDescription());
            ps.setString(5, p.getImageUrl());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm sản phẩm", e);
        }
    }

    public void update(Product p) {
        String sql = "UPDATE Goods SET GoodName = ?, GoodDescript = ?, ImageURL = ?, " +
                "CategoryID = ?, UpdatedAt = SYSDATETIME() WHERE GoodID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, p.getName());
            ps.setString(2, p.getDescription());
            ps.setString(3, p.getImageUrl());
            ps.setString(4, p.getCategoryId());
            ps.setString(5, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật sản phẩm", e);
        }
    }

    /** Tắt/bật = đặt IsDeleted (xoá mềm, giữ lịch sử đơn hàng). */
    public void setActive(String goodId, boolean active) {
        String sql = "UPDATE Goods SET IsDeleted = ?, UpdatedAt = SYSDATETIME() WHERE GoodID = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, active ? 0 : 1);
            ps.setString(2, goodId);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đổi trạng thái sản phẩm", e);
        }
    }

    // ------------------- Hàm phụ -------------------

    private void appendFilters(StringBuilder sql, List<Object> params,
                               String keyword, String categoryId) {
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (g.GoodName LIKE ? OR g.GoodDescript LIKE ?) ");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (categoryId != null && !categoryId.isBlank()) {
            sql.append("AND g.CategoryID = ? ");
            params.add(categoryId);
        }
    }

    private String orderBy(String sort) {
        if (sort == null) {
            sort = "";
        }
        switch (sort) {
            case "price_asc":  return "ORDER BY MinPrice ASC";
            case "price_desc": return "ORDER BY MinPrice DESC";
            case "newest":     return "ORDER BY g.CreatedAt DESC";
            default:           return "ORDER BY g.CreatedAt DESC";
        }
    }

    private List<Product> queryList(String sql, List<?> params) {
        List<Product> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bind(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapProduct(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi truy vấn sản phẩm", e);
        }
        return list;
    }

    private void bind(PreparedStatement ps, List<?> params) throws SQLException {
        for (int i = 0; i < params.size(); i++) {
            ps.setObject(i + 1, params.get(i));
        }
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getString("GoodID"));
        p.setName(rs.getString("GoodName"));
        p.setDescription(rs.getString("GoodDescript"));
        p.setImageUrl(rs.getString("ImageURL"));
        p.setPrice(rs.getInt("MinPrice"));
        p.setCategoryId(rs.getString("CategoryID"));
        p.setCategoryName(rs.getString("CategoryName"));
        p.setDeleted(rs.getBoolean("IsDeleted"));
        return p;
    }
}
