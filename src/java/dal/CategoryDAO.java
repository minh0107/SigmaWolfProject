package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: DAO cac hang dien thoai
 */

import model.Category;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoryDAO {

    // Tao ket noi theo DBContext hien tai
    private Connection openConnection() throws SQLException {

        DBContext db = new DBContext();

        if (db.connection == null) {
            throw new SQLException(
                "Khong the ket noi database SigmaWolf."
            );
        }

        return db.connection;
    }

    // 1. Lay tat ca loai may
    public List<Category> getAllCategories() throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT category_id, category_name, "
                   + "description, status "
                   + "FROM CATEGORY "
                   + "ORDER BY category_id ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
        }

        return categories;
    }

    // 2. Lay cac loai may dang hoat dong
    public List<Category> getActiveCategories() throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT category_id, category_name, "
                   + "description, status "
                   + "FROM CATEGORY "
                   + "WHERE status = 1 "
                   + "ORDER BY category_name ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                categories.add(mapResultSetToCategory(rs));
            }
        }

        return categories;
    }

    // 3. Lay loai may theo ID
    public Category getCategoryById(int categoryId)
            throws SQLException {

        String sql = "SELECT category_id, category_name, "
                   + "description, status "
                   + "FROM CATEGORY "
                   + "WHERE category_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoryId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToCategory(rs);
                }
            }
        }

        return null;
    }

    // 4. Tim kiem loai may theo ten
    public List<Category> searchCategories(String keyword)
            throws SQLException {

        List<Category> categories = new ArrayList<>();

        String sql = "SELECT category_id, category_name, "
                   + "description, status "
                   + "FROM CATEGORY "
                   + "WHERE category_name LIKE ? "
                   + "ORDER BY category_name ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, "%" + keyword.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    categories.add(mapResultSetToCategory(rs));
                }
            }
        }

        return categories;
    }

    // 5. Them loai may
    public boolean insertCategory(Category category)
            throws SQLException {

        String sql = "INSERT INTO CATEGORY "
                   + "(category_name, description, status) "
                   + "VALUES (?, ?, ?)";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, category.getCategoryName().trim());
            ps.setNString(2, category.getDescription());
            ps.setBoolean(3, category.isStatus());

            return ps.executeUpdate() > 0;
        }
    }

    // 6. Cap nhat loai may
    public boolean updateCategory(Category category)
            throws SQLException {

        String sql = "UPDATE CATEGORY "
                   + "SET category_name = ?, description = ?, "
                   + "status = ? "
                   + "WHERE category_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, category.getCategoryName().trim());
            ps.setNString(2, category.getDescription());
            ps.setBoolean(3, category.isStatus());
            ps.setInt(4, category.getCategoryId());

            return ps.executeUpdate() > 0;
        }
    }

    // 7. An / hien loai may
    public boolean updateStatus(int categoryId, boolean status)
            throws SQLException {

        String sql = "UPDATE CATEGORY "
                   + "SET status = ? "
                   + "WHERE category_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, status);
            ps.setInt(2, categoryId);

            return ps.executeUpdate() > 0;
        }
    }

    // 8. Kiem tra ten loai may da ton tai
    public boolean existsCategoryName(String categoryName)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM CATEGORY "
                   + "WHERE category_name = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, categoryName.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // 9. Kiem tra ten trung, loai tru ID dang sua
    public boolean existsCategoryName(
            String categoryName, int excludeId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM CATEGORY "
                   + "WHERE category_name = ? "
                   + "AND category_id <> ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, categoryName.trim());
            ps.setInt(2, excludeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // 10. Kiem tra loai may co san pham hay khong
    public boolean hasProducts(int categoryId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM PRODUCT "
                   + "WHERE category_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, categoryId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Mapping ResultSet sang Category
    private Category mapResultSetToCategory(ResultSet rs)
            throws SQLException {

        Category category = new Category();

        category.setCategoryId(rs.getInt("category_id"));
        category.setCategoryName(rs.getString("category_name"));
        category.setDescription(rs.getString("description"));
        category.setStatus(rs.getBoolean("status"));

        return category;
    }
}