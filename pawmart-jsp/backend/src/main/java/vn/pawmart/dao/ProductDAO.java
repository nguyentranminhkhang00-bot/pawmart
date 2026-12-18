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
 * Truy vấn bảng products.
 *
 * SELECT dùng JOIN để lấy thêm tên danh mục (category_name) cho tiện hiển thị.
 * Các hàm search/count dựng câu SQL động: chỉ thêm điều kiện khi người dùng có lọc.
 */
public class ProductDAO {

    private static final String BASE_SELECT =
            "SELECT p.id, p.name, p.description, p.price, p.sale_price, p.stock, p.image, p.brand, " +
            "p.pet_type, p.category_id, p.featured, p.active, p.deleted, p.sold_count, p.created_at, c.name AS category_name " +
            "FROM products p JOIN categories c ON c.id = p.category_id ";

    /** Lấy sản phẩm đang bán cho trang chủ (8 sản phẩm nổi bật). */
    public List<Product> findFeatured(int limit) {
        String sql = BASE_SELECT + "WHERE p.active = TRUE AND p.deleted = FALSE AND p.featured = TRUE ORDER BY p.sold_count DESC LIMIT ?";
        return queryList(sql, List.of(limit));
    }

    /** Danh sách thương hiệu đang có sản phẩm được bán, xếp A–Z (cho mục "Thương hiệu nổi bật" ở trang chủ). */
    public List<String> findBrands() {
        String sql = "SELECT DISTINCT brand FROM products " +
                "WHERE active = TRUE AND deleted = FALSE AND brand IS NOT NULL AND brand <> '' ORDER BY brand";
        List<String> brands = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                brands.add(rs.getString(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh sách thương hiệu", e);
        }
        return brands;
    }

    /** Tên mọi sản phẩm đang bán, dùng làm gợi ý tự điền (datalist) cho ô tìm kiếm. */
    public List<String> findProductNames() {
        String sql = "SELECT name FROM products WHERE active = TRUE AND deleted = FALSE ORDER BY name";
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

    /** Sản phẩm cùng danh mục để gợi ý ở trang chi tiết. */
    public List<Product> findRelated(int categoryId, int excludeId, int limit) {
        String sql = BASE_SELECT +
                "WHERE p.active = TRUE AND p.deleted = FALSE AND p.category_id = ? AND p.id <> ? ORDER BY p.sold_count DESC LIMIT ?";
        return queryList(sql, List.of(categoryId, excludeId, limit));
    }

    /**
     * Tìm kiếm + lọc + sắp xếp + phân trang cho trang /products.
     *
     * @param keyword    từ khoá (có thể null)
     * @param categoryId mã danh mục (có thể null)
     * @param petType    CAT / DOG / ALL (có thể null)
     * @param sort       price_asc, price_desc, best_selling, newest
     * @param offset     bỏ qua bao nhiêu dòng (page * size)
     * @param limit      số dòng mỗi trang
     */
    public List<Product> search(String keyword, Integer categoryId, String petType,
                                String sort, int offset, int limit) {

        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE p.active = TRUE AND p.deleted = FALSE ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, categoryId, petType);
        sql.append(orderBy(sort));
        sql.append(" LIMIT ? OFFSET ?");
        params.add(limit);
        params.add(offset);

        return queryList(sql.toString(), params);
    }

    /** Đếm tổng số sản phẩm khớp bộ lọc, dùng để tính số trang. */
    public int count(String keyword, Integer categoryId, String petType) {
        StringBuilder sql = new StringBuilder("SELECT COUNT(*) FROM products p WHERE p.active = TRUE AND p.deleted = FALSE ");
        List<Object> params = new ArrayList<>();
        appendFilters(sql, params, keyword, categoryId, petType);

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

    public Product findById(int id) {
        String sql = BASE_SELECT + "WHERE p.id = ?";
        List<Product> list = queryList(sql, List.of(id));
        return list.isEmpty() ? null : list.get(0);
    }

    // ------------------- Phần dành cho admin -------------------

    /** Admin thấy cả sản phẩm đã ngừng bán. */
    public List<Product> adminSearch(String keyword) {
        StringBuilder sql = new StringBuilder(BASE_SELECT + "WHERE 1 = 1 ");
        List<Object> params = new ArrayList<>();

        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND p.name LIKE ? ");
            params.add("%" + keyword.trim() + "%");
        }
        sql.append("ORDER BY p.id DESC");

        return queryList(sql.toString(), params);
    }

    /** Số sản phẩm chưa xoá mềm (dùng cho dashboard). */
    public int countAll() {
        return simpleCount("SELECT COUNT(*) FROM products WHERE deleted = FALSE");
    }

    /** Số sản phẩm đang trong thùng rác (đã xoá mềm). */
    public int countDeleted() {
        return simpleCount("SELECT COUNT(*) FROM products WHERE deleted = TRUE");
    }

    /** Tổng số sản phẩm kể cả đã xoá mềm. */
    public int countTotal() {
        return simpleCount("SELECT COUNT(*) FROM products");
    }

    /** Số sản phẩm chưa xoá mềm và đang mở bán. */
    public int countActiveOnSale() {
        return simpleCount("SELECT COUNT(*) FROM products WHERE deleted = FALSE AND active = TRUE");
    }

    /** Top sản phẩm bán chạy theo sold_count (chưa xoá mềm), dùng cho dashboard. */
    public List<Product> findTopSelling(int limit) {
        String sql = BASE_SELECT + "WHERE p.deleted = FALSE ORDER BY p.sold_count DESC, p.id DESC LIMIT ?";
        return queryList(sql, List.of(limit));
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

    public void insert(Product p) {
        String sql = "INSERT INTO products (name, description, price, sale_price, stock, image, brand, " +
                "pet_type, category_id, featured, active) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindProduct(ps, p);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm sản phẩm", e);
        }
    }

    public void update(Product p) {
        String sql = "UPDATE products SET name = ?, description = ?, price = ?, sale_price = ?, stock = ?, " +
                "image = ?, brand = ?, pet_type = ?, category_id = ?, featured = ?, active = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindProduct(ps, p);
            ps.setInt(12, p.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi cập nhật sản phẩm", e);
        }
    }

    /** Bật/tắt bán (xoá mềm, không xoá dữ liệu để giữ lịch sử đơn hàng). */
    public void setActive(int id, boolean active) {
        String sql = "UPDATE products SET active = ? WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, active);
            ps.setInt(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi đổi trạng thái sản phẩm", e);
        }
    }

    // ------------------- Hàm phụ -------------------

    private void appendFilters(StringBuilder sql, List<Object> params,
                               String keyword, Integer categoryId, String petType) {
        if (keyword != null && !keyword.isBlank()) {
            sql.append("AND (p.name LIKE ? OR p.brand LIKE ?) ");
            params.add("%" + keyword.trim() + "%");
            params.add("%" + keyword.trim() + "%");
        }
        if (categoryId != null) {
            sql.append("AND p.category_id = ? ");
            params.add(categoryId);
        }
        if (petType != null && !"ALL".equals(petType)) {
            sql.append("AND (p.pet_type = ? OR p.pet_type = 'ALL') ");
            params.add(petType);
        }
    }

    private String orderBy(String sort) {
        if (sort == null) {
            sort = "";
        }
        switch (sort) {
            case "price_asc":   return "ORDER BY p.price ASC";
            case "price_desc":  return "ORDER BY p.price DESC";
            case "best_selling": return "ORDER BY p.sold_count DESC";
            case "newest":      return "ORDER BY p.created_at DESC";
            default:            return "ORDER BY p.featured DESC, p.sold_count DESC";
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

    private void bindProduct(PreparedStatement ps, Product p) throws SQLException {
        ps.setString(1, p.getName());
        ps.setString(2, p.getDescription());
        ps.setInt(3, p.getPrice());
        if (p.getSalePrice() == null) {
            ps.setNull(4, java.sql.Types.INTEGER);
        } else {
            ps.setInt(4, p.getSalePrice());
        }
        ps.setInt(5, p.getStock());
        ps.setString(6, p.getImage());
        ps.setString(7, p.getBrand());
        ps.setString(8, p.getPetType());
        ps.setInt(9, p.getCategoryId());
        ps.setBoolean(10, p.isFeatured());
        ps.setBoolean(11, p.isActive());
    }

    private Product mapProduct(ResultSet rs) throws SQLException {
        Product p = new Product();
        p.setId(rs.getInt("id"));
        p.setName(rs.getString("name"));
        p.setDescription(rs.getString("description"));
        p.setPrice(rs.getInt("price"));

        int sale = rs.getInt("sale_price");
        p.setSalePrice(rs.wasNull() ? null : sale);

        p.setStock(rs.getInt("stock"));
        p.setImage(rs.getString("image"));
        p.setBrand(rs.getString("brand"));
        p.setPetType(rs.getString("pet_type"));
        p.setCategoryId(rs.getInt("category_id"));
        p.setCategoryName(rs.getString("category_name"));
        p.setFeatured(rs.getBoolean("featured"));
        p.setActive(rs.getBoolean("active"));
        p.setDeleted(rs.getBoolean("deleted"));
        p.setSoldCount(rs.getInt("sold_count"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        return p;
    }
}
