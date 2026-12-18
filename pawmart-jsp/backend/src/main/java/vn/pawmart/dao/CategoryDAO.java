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
 * Truy vấn bảng categories.
 * Mỗi hàm mở connection, chạy SQL, đóng connection (try-with-resources).
 */
public class CategoryDAO {

    public List<Category> findAll() {
        String sql = "SELECT id, name, pet_type, icon, sort_order FROM categories ORDER BY sort_order";
        List<Category> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Category c = new Category();
                c.setId(rs.getInt("id"));
                c.setName(rs.getString("name"));
                c.setPetType(rs.getString("pet_type"));
                c.setIcon(rs.getString("icon"));
                c.setSortOrder(rs.getInt("sort_order"));
                list.add(c);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh mục", e);
        }
        return list;
    }

    public Category findById(int id) {
        String sql = "SELECT id, name, pet_type, icon, sort_order FROM categories WHERE id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Category c = new Category();
                    c.setId(rs.getInt("id"));
                    c.setName(rs.getString("name"));
                    c.setPetType(rs.getString("pet_type"));
                    c.setIcon(rs.getString("icon"));
                    c.setSortOrder(rs.getInt("sort_order"));
                    return c;
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Lỗi lấy danh mục id=" + id, e);
        }
        return null;
    }
}
