package vn.pawmart.dao;

import vn.pawmart.model.Category;
import vn.pawmart.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Truy vấn bảng Categories (SQL Server).
 */
public class CategoryDAO {

    private static final String BASE =
            "SELECT CategoryID, CategoryName, Description FROM Categories";

    public List<Category> findAll() {
        List<Category> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + " ORDER BY CategoryID");
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapCategory(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh mục", e);
        }
        return list;
    }

    public Category findById(String id) {
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(BASE + " WHERE CategoryID = ?")) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapCategory(rs) : null;
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh mục id=" + id, e);
        }
    }

    private Category mapCategory(ResultSet rs) throws SQLException {
        Category c = new Category();
        c.setId(rs.getString("CategoryID"));
        c.setName(rs.getString("CategoryName"));
        c.setDescription(rs.getString("Description"));
        return c;
    }
}
