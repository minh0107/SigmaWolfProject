/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

import model.Brand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: DAO
 */

public class BrandDAO {

    // Tao ket noi moi theo DBContext hien tai cua project
    private Connection openConnection() throws SQLException {
        DBContext db = new DBContext();

        if (db.connection == null) {
            throw new SQLException("Khong the ket noi database SigmaWolf.");
        }

        return db.connection;
    }

    // 1. Lay tat ca thuong hieu
    public List<Brand> getAllBrands() throws SQLException {

        List<Brand> brands = new ArrayList<>();

        String sql = "SELECT brand_id, brand_name, logo, "
                   + "description, status "
                   + "FROM BRAND ORDER BY brand_id ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                brands.add(mapResultSetToBrand(rs));
            }
        }

        return brands;
    }

    // 2. Lay thuong hieu theo ID
    public Brand getBrandById(int brandId) throws SQLException {

        String sql = "SELECT brand_id, brand_name, logo, "
                   + "description, status "
                   + "FROM BRAND WHERE brand_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, brandId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToBrand(rs);
                }
            }
        }

        return null;
    }

    // 3. Tim kiem thuong hieu theo ten
    public List<Brand> searchBrands(String keyword) throws SQLException {

        List<Brand> brands = new ArrayList<>();

        String sql = "SELECT brand_id, brand_name, logo, "
                   + "description, status "
                   + "FROM BRAND "
                   + "WHERE brand_name LIKE ? "
                   + "ORDER BY brand_name ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, "%" + keyword.trim() + "%");

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    brands.add(mapResultSetToBrand(rs));
                }
            }
        }

        return brands;
    }

    // 4. Them thuong hieu moi
    public boolean insertBrand(Brand brand) throws SQLException {

        String sql = "INSERT INTO BRAND "
                   + "(brand_name, logo, description, status) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, brand.getBrandName().trim());
            ps.setString(2, brand.getLogo());
            ps.setNString(3, brand.getDescription());
            ps.setBoolean(4, brand.isStatus());

            return ps.executeUpdate() > 0;
        }
    }

    // 5. Cap nhat thuong hieu
    public boolean updateBrand(Brand brand) throws SQLException {

        String sql = "UPDATE BRAND "
                   + "SET brand_name = ?, logo = ?, "
                   + "description = ?, status = ? "
                   + "WHERE brand_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, brand.getBrandName().trim());
            ps.setString(2, brand.getLogo());
            ps.setNString(3, brand.getDescription());
            ps.setBoolean(4, brand.isStatus());
            ps.setInt(5, brand.getBrandId());

            return ps.executeUpdate() > 0;
        }
    }

    // 6. An / hien thuong hieu
    public boolean updateStatus(int brandId, boolean status)
            throws SQLException {

        String sql = "UPDATE BRAND SET status = ? "
                   + "WHERE brand_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, status);
            ps.setInt(2, brandId);

            return ps.executeUpdate() > 0;
        }
    }

    // 7. Kiem tra ten thuong hieu da ton tai
    public boolean existsBrandName(String brandName)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM BRAND "
                   + "WHERE brand_name = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, brandName.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // 8. Kiem tra ten thuong hieu da ton tai
    // nhung loai tru chinh thuong hieu dang sua
    public boolean existsBrandName(String brandName, int excludeId)
            throws SQLException {

        String sql = "SELECT COUNT(*) FROM BRAND "
                   + "WHERE brand_name = ? AND brand_id <> ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setNString(1, brandName.trim());
            ps.setInt(2, excludeId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // 9. Kiem tra thuong hieu co san pham hay khong
    public boolean hasProducts(int brandId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM PRODUCT "
                   + "WHERE brand_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, brandId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }

    // Chuyen du lieu ResultSet thanh doi tuong Brand
    private Brand mapResultSetToBrand(ResultSet rs)
            throws SQLException {

        Brand brand = new Brand();

        brand.setBrandId(rs.getInt("brand_id"));
        brand.setBrandName(rs.getString("brand_name"));
        brand.setLogo(rs.getString("logo"));
        brand.setDescription(rs.getString("description"));
        brand.setStatus(rs.getBoolean("status"));

        return brand;
    }
}
