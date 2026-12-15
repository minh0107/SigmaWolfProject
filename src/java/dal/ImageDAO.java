/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: DAO hinh anh
 */

import model.Image;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;

import java.util.ArrayList;
import java.util.List;

public class ImageDAO {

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

    // Mapping ResultSet sang Image
    private Image mapResultSetToImage(ResultSet rs)
            throws SQLException {

        Image image = new Image();

        image.setImageId(rs.getInt("image_id"));

        int productId = rs.getInt("product_id");
        image.setProductId(
            rs.wasNull() ? null : productId
        );

        int userId = rs.getInt("user_id");
        image.setUserId(
            rs.wasNull() ? null : userId
        );

        image.setImageUrl(rs.getString("image_url"));
        image.setImageType(rs.getString("image_type"));
        image.setDisplayOrder(rs.getInt("display_order"));
        image.setStatus(rs.getBoolean("status"));

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            image.setCreatedAt(timestamp.toLocalDateTime());
        }

        return image;
    }

    private static final String IMAGE_COLUMNS =
            "image_id, product_id, user_id, image_url, "
          + "image_type, display_order, status, created_at";


    // 1. Lay album anh cua san pham
    public List<Image> getProductImages(int productId)
            throws SQLException {

        List<Image> images = new ArrayList<>();

        String sql = "SELECT " + IMAGE_COLUMNS
                   + " FROM IMAGE "
                   + "WHERE product_id = ? "
                   + "AND image_type = 'PRODUCT' "
                   + "AND status = 1 "
                   + "ORDER BY display_order ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    images.add(mapResultSetToImage(rs));
                }
            }
        }

        return images;
    }


    // 2. Lay banner dang hoat dong
    public List<Image> getActiveBanners() throws SQLException {

        List<Image> banners = new ArrayList<>();

        String sql = "SELECT " + IMAGE_COLUMNS
                   + " FROM IMAGE "
                   + "WHERE image_type = 'BANNER' "
                   + "AND status = 1 "
                   + "ORDER BY display_order ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                banners.add(mapResultSetToImage(rs));
            }
        }

        return banners;
    }


    // 3. Lay tat ca banner cho Admin
    public List<Image> getAllBanners() throws SQLException {

        List<Image> banners = new ArrayList<>();

        String sql = "SELECT " + IMAGE_COLUMNS
                   + " FROM IMAGE "
                   + "WHERE image_type = 'BANNER' "
                   + "ORDER BY display_order ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                banners.add(mapResultSetToImage(rs));
            }
        }

        return banners;
    }


    // 4. Lay anh theo ID
    public Image getImageById(int imageId) throws SQLException {

        String sql = "SELECT " + IMAGE_COLUMNS
                   + " FROM IMAGE "
                   + "WHERE image_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, imageId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToImage(rs);
                }
            }
        }

        return null;
    }


    // 5. Them anh san pham
    public int insertProductImage(int productId,
                                  String imageUrl,
                                  int displayOrder)
            throws SQLException {

        if (displayOrder <= 0) {
            throw new IllegalArgumentException(
                "Thu tu hinh anh phai lon hon 0."
            );
        }

        String sql = "INSERT INTO IMAGE "
                   + "(product_id, user_id, image_url, "
                   + "image_type, display_order, status) "
                   + "VALUES (?, NULL, ?, 'PRODUCT', ?, 1)";

        return insertImage(sql, productId, imageUrl, displayOrder);
    }


    // 6. Them banner
    public int insertBanner(String imageUrl, int displayOrder)
            throws SQLException {

        if (displayOrder <= 0) {
            throw new IllegalArgumentException(
                "Thu tu banner phai lon hon 0."
            );
        }

        String sql = "INSERT INTO IMAGE "
                   + "(product_id, user_id, image_url, "
                   + "image_type, display_order, status) "
                   + "VALUES (NULL, NULL, ?, 'BANNER', ?, 1)";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setNString(1, imageUrl);
            ps.setInt(2, displayOrder);

            return executeInsert(ps);
        }
    }


    // Ham dung chung de them anh san pham
    private int insertImage(String sql,
                            int productId,
                            String imageUrl,
                            int displayOrder)
            throws SQLException {

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, productId);
            ps.setNString(2, imageUrl);
            ps.setInt(3, displayOrder);

            return executeInsert(ps);
        }
    }


    // Lay ID vua duoc SQL Server tao
    private int executeInsert(PreparedStatement ps)
            throws SQLException {

        int affectedRows = ps.executeUpdate();

        if (affectedRows > 0) {
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return -1;
    }


    // 7. Cap nhat duong dan hinh anh
    public boolean updateImage(int imageId, String imageUrl)
            throws SQLException {

        String sql = "UPDATE IMAGE "
                   + "SET image_url = ? "
                   + "WHERE image_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, imageUrl);
            ps.setInt(2, imageId);

            return ps.executeUpdate() > 0;
        }
    }


    // 8. An / hien anh
    public boolean updateStatus(int imageId, boolean status)
            throws SQLException {

        String sql = "UPDATE IMAGE "
                   + "SET status = ? "
                   + "WHERE image_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, status);
            ps.setInt(2, imageId);

            return ps.executeUpdate() > 0;
        }
    }


    // 9. Cap nhat thu tu hinh anh
    public boolean updateDisplayOrder(int imageId,
                                       int displayOrder)
            throws SQLException {

        if (displayOrder <= 0) {
            throw new IllegalArgumentException(
                "Thu tu hinh anh phai lon hon 0."
            );
        }

        String sql = "UPDATE IMAGE "
                   + "SET display_order = ? "
                   + "WHERE image_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, displayOrder);
            ps.setInt(2, imageId);

            return ps.executeUpdate() > 0;
        }
    }


    // 10. Xoa anh
    public boolean deleteImage(int imageId) throws SQLException {

        String sql = "DELETE FROM IMAGE WHERE image_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, imageId);

            return ps.executeUpdate() > 0;
        }
    }
    
    
//15 Lay tat ca anh PRODUCT cho Admin, ke ca anh da an
public List<Image> getProductImagesForAdmin(int productId)
        throws SQLException {

    List<Image> images = new ArrayList<>();

    String sql = "SELECT " + IMAGE_COLUMNS
               + " FROM IMAGE "
               + "WHERE product_id = ? "
               + "AND image_type = 'PRODUCT' "
               + "ORDER BY display_order ASC";

    try (Connection conn = openConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, productId);

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                images.add(mapResultSetToImage(rs));
            }
        }
    }

    return images;
}

}