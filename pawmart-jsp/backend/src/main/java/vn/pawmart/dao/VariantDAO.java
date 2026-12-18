package vn.pawmart.dao;

import vn.pawmart.model.Variant;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng GoodVariants (giá, màu, size, dung tích...).
 */
public class VariantDAO {

    private static final String BASE_SELECT =
            "SELECT gv.VariantID, gv.GoodID, gv.SKU, gv.Color, gv.Size, gv.Capacity, gv.Price, " +
            "gv.IsOutOfStock, gv.IsActive, g.GoodName, g.ImageURL AS GoodImageURL, " +
            "g.GoodDescript AS GoodDescription " +
            "FROM GoodVariants gv JOIN Goods g ON g.GoodID = gv.GoodID ";

    /** Các biến thể đang hoạt động của một sản phẩm (chọn size/dung tích khi xem chi tiết). */
    public List<Variant> findActiveByGoodId(String goodId) {
        String sql = BASE_SELECT + "WHERE g.GoodID = ? AND gv.IsActive = 1 ORDER BY gv.VariantID";
        List<Variant> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, goodId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapVariant(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy biến thể sản phẩm", e);
        }
        return list;
    }

    public Variant findByVariantId(String variantId) {
        String sql = BASE_SELECT + "WHERE gv.VariantID = ? AND gv.IsActive = 1";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, variantId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapVariant(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy biến thể id=" + variantId, e);
        }
    }

    /** Thêm một biến thể cho sản phẩm mới (id do app sinh, dạng V0001...). */
    public void insert(Variant v) {
        String sql = "INSERT INTO GoodVariants (VariantID, GoodID, SKU, Color, Size, Capacity, Price, IsActive) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, 1)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, v.getId());
            ps.setString(2, v.getGoodId());
            ps.setString(3, v.getSku());
            ps.setString(4, v.getColor());
            ps.setString(5, v.getSize());
            ps.setString(6, v.getCapacity());
            ps.setDouble(7, v.getPrice());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi thêm biến thể sản phẩm", e);
        }
    }

    private Variant mapVariant(ResultSet rs) throws SQLException {
        Variant v = new Variant();
        v.setId(rs.getString("VariantID"));
        v.setGoodId(rs.getString("GoodID"));
        v.setSku(rs.getString("SKU"));
        v.setColor(rs.getString("Color"));
        v.setSize(rs.getString("Size"));
        v.setCapacity(rs.getString("Capacity"));
        v.setPrice(rs.getInt("Price"));
        v.setOutOfStock(rs.getBoolean("IsOutOfStock"));
        v.setActive(rs.getBoolean("IsActive"));
        v.setGoodName(rs.getString("GoodName"));
        v.setGoodImageUrl(rs.getString("GoodImageURL"));
        v.setGoodDescription(rs.getString("GoodDescription"));
        return v;
    }
}
