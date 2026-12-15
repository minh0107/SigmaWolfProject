/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dal;

/**
 * Date: 12/12/2026
 * Author: MinhTQ
 * Description: DAO san pham
 */

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;
import model.Product;

public class ProductDAO {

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

    // Mapping ResultSet sang Product
    private Product mapResultSetToProduct(ResultSet rs)
            throws SQLException {

        Product product = new Product();

        product.setProductId(rs.getInt("product_id"));
        product.setBrandId(rs.getInt("brand_id"));
        product.setCategoryId(rs.getInt("category_id"));

        product.setProductName(rs.getString("product_name"));
        product.setDescription(rs.getString("description"));
        product.setColor(rs.getString("color"));
        product.setStorage(rs.getString("storage"));

        product.setPrice(rs.getBigDecimal("price"));
        product.setOriginalPrice(
            rs.getBigDecimal("original_price")
        );

        product.setStockQuantity(
            rs.getInt("stock_quantity")
        );

        product.setImageUrl(rs.getString("image_url"));

        product.setStatus(rs.getBoolean("status"));

        Timestamp timestamp = rs.getTimestamp("created_at");

        if (timestamp != null) {
            product.setCreatedAt(timestamp.toLocalDateTime());
        }

        product.setFeatured(rs.getBoolean("is_featured"));

        return product;
    }

    // Cac cot PRODUCT duoc su dung chung
    private static final String PRODUCT_COLUMNS =
            "product_id, brand_id, category_id, "
          + "product_name, description, color, storage, "
          + "price, original_price, stock_quantity, "
          + "image_url, status, created_at, is_featured";


    // 1. Lay tat ca san pham
    public List<Product> getAllProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT " + PRODUCT_COLUMNS
                   + " FROM PRODUCT "
                   + "ORDER BY product_id DESC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }

        return products;
    }


    // 2. Lay san pham dang hoat dong
    public List<Product> getActiveProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT " + PRODUCT_COLUMNS
                   + " FROM PRODUCT "
                   + "WHERE status = 1 "
                   + "ORDER BY product_id DESC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }

        return products;
    }


    // 3. Lay san pham theo ID
    public Product getProductById(int productId)
            throws SQLException {

        String sql = "SELECT " + PRODUCT_COLUMNS
                   + " FROM PRODUCT "
                   + "WHERE product_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToProduct(rs);
                }
            }
        }

        return null;
    }


    // 4. Them san pham
    // Tra ve product_id neu thanh cong, -1 neu that bai
    public int insertProduct(Product product) throws SQLException {

        String sql = "INSERT INTO PRODUCT "
                   + "(brand_id, category_id, product_name, "
                   + "description, color, storage, price, "
                   + "original_price, stock_quantity, image_url, "
                   + "status, is_featured) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(
                 sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, product.getBrandId());
            ps.setInt(2, product.getCategoryId());

            ps.setNString(3, product.getProductName());
            ps.setNString(4, product.getDescription());
            ps.setNString(5, product.getColor());
            ps.setString(6, product.getStorage());

            ps.setBigDecimal(7, product.getPrice());

            if (product.getOriginalPrice() != null) {
                ps.setBigDecimal(8, product.getOriginalPrice());
            } else {
                ps.setNull(8, Types.DECIMAL);
            }

            ps.setInt(9, product.getStockQuantity());
            ps.setNString(10, product.getImageUrl());

            ps.setBoolean(11, product.isStatus());
            ps.setBoolean(12, product.isFeatured());

            int affectedRows = ps.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        }

        return -1;
    }


    // 5. Cap nhat san pham
    public boolean updateProduct(Product product)
            throws SQLException {

        String sql = "UPDATE PRODUCT SET "
                   + "brand_id = ?, "
                   + "category_id = ?, "
                   + "product_name = ?, "
                   + "description = ?, "
                   + "color = ?, "
                   + "storage = ?, "
                   + "price = ?, "
                   + "original_price = ?, "
                   + "stock_quantity = ?, "
                   + "image_url = ?, "
                   + "status = ?, "
                   + "is_featured = ? "
                   + "WHERE product_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, product.getBrandId());
            ps.setInt(2, product.getCategoryId());

            ps.setNString(3, product.getProductName());
            ps.setNString(4, product.getDescription());
            ps.setNString(5, product.getColor());
            ps.setString(6, product.getStorage());

            ps.setBigDecimal(7, product.getPrice());

            if (product.getOriginalPrice() != null) {
                ps.setBigDecimal(8, product.getOriginalPrice());
            } else {
                ps.setNull(8, Types.DECIMAL);
            }

            ps.setInt(9, product.getStockQuantity());
            ps.setNString(10, product.getImageUrl());

            ps.setBoolean(11, product.isStatus());
            ps.setBoolean(12, product.isFeatured());

            ps.setInt(13, product.getProductId());

            return ps.executeUpdate() > 0;
        }
    }


    // 6. An / hien san pham
    public boolean updateStatus(int productId, boolean status)
            throws SQLException {

        String sql = "UPDATE PRODUCT "
                   + "SET status = ? "
                   + "WHERE product_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, status);
            ps.setInt(2, productId);

            return ps.executeUpdate() > 0;
        }
    }


    // 7. Cap nhat so luong ton kho
    public boolean updateStock(int productId, int quantity)
            throws SQLException {

        if (quantity < 0) {
            throw new IllegalArgumentException(
                "So luong ton kho khong duoc am."
            );
        }

        String sql = "UPDATE PRODUCT "
                   + "SET stock_quantity = ? "
                   + "WHERE product_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, productId);

            return ps.executeUpdate() > 0;
        }
    }


    // 8. Cap nhat trang thai noi bat
    public boolean updateFeatured(int productId, boolean featured)
            throws SQLException {

        String sql = "UPDATE PRODUCT "
                   + "SET is_featured = ? "
                   + "WHERE product_id = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, featured);
            ps.setInt(2, productId);

            return ps.executeUpdate() > 0;
        }
    }


    // 9. Kiem tra bien the da ton tai
    public boolean existsVariant(
            int brandId,
            String productName,
            String color,
            String storage) throws SQLException {

        String sql = "SELECT COUNT(*) FROM PRODUCT "
                   + "WHERE brand_id = ? "
                   + "AND product_name = ? "
                   + "AND color = ? "
                   + "AND storage = ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, brandId);
            ps.setNString(2, productName.trim());
            ps.setNString(3, color.trim());
            ps.setString(4, storage.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }


    // 10. Kiem tra bien the trung, loai tru san pham dang sua
    public boolean existsVariant(
            int brandId,
            String productName,
            String color,
            String storage,
            int excludeProductId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM PRODUCT "
                   + "WHERE brand_id = ? "
                   + "AND product_name = ? "
                   + "AND color = ? "
                   + "AND storage = ? "
                   + "AND product_id <> ?";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, brandId);
            ps.setNString(2, productName.trim());
            ps.setNString(3, color.trim());
            ps.setString(4, storage.trim());
            ps.setInt(5, excludeProductId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }

        return false;
    }


    // 11. Kiem tra san pham co du lieu lien quan hay khong
    public boolean hasReferences(int productId) throws SQLException {

        String sql =
            "SELECT CASE WHEN "
          + "EXISTS (SELECT 1 FROM CART WHERE product_id = ?) "
          + "OR EXISTS (SELECT 1 FROM ORDER_ITEM WHERE product_id = ?) "
          + "OR EXISTS (SELECT 1 FROM REVIEW WHERE product_id = ?) "
          + "THEN 1 ELSE 0 END";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setInt(2, productId);
            ps.setInt(3, productId);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean(1);
                }
            }
        }

        return false;
    }


    // 12. Lay cac mau sac cua cung mot dong san pham va dung luong
    public List<Product> getVariants(
            int brandId,
            String productName,
            String storage) throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT " + PRODUCT_COLUMNS
                   + " FROM PRODUCT "
                   + "WHERE brand_id = ? "
                   + "AND product_name = ? "
                   + "AND storage = ? "
                   + "AND status = 1 "
                   + "ORDER BY product_id ASC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, brandId);
            ps.setNString(2, productName.trim());
            ps.setString(3, storage.trim());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    products.add(mapResultSetToProduct(rs));
                }
            }
        }

        return products;
    }
    
    //13 Lay danh sach san pham kem ten hang va loai may
public List<Product> getAllProductsForAdmin() throws SQLException {

    List<Product> products = new ArrayList<>();

    String sql = "SELECT p.product_id, p.brand_id, p.category_id, "
               + "p.product_name, p.description, p.color, "
               + "p.storage, p.price, p.original_price, "
               + "p.stock_quantity, p.image_url, p.status, "
               + "p.created_at, p.is_featured, "
               + "b.brand_name, c.category_name "
               + "FROM PRODUCT p "
               + "JOIN BRAND b ON p.brand_id = b.brand_id "
               + "JOIN CATEGORY c ON p.category_id = c.category_id "
               + "ORDER BY p.product_id DESC";

    try (Connection conn = openConnection();
         PreparedStatement ps = conn.prepareStatement(sql);
         ResultSet rs = ps.executeQuery()) {

        while (rs.next()) {

            Product product = mapResultSetToProduct(rs);

            product.setBrandName(rs.getString("brand_name"));
            product.setCategoryName(rs.getString("category_name"));

            products.add(product);
        }
    }

    return products;
}

// 14 Lay tat ca bien the cho Admin, bao gom ca bien the da an
public List<Product> getVariantsForAdmin(
        int brandId,
        String productName,
        String storage) throws SQLException {

    List<Product> products = new ArrayList<>();

    String sql = "SELECT " + PRODUCT_COLUMNS
               + " FROM PRODUCT "
               + "WHERE brand_id = ? "
               + "AND product_name = ? "
               + "AND storage = ? "
               + "ORDER BY product_id ASC";

    try (Connection conn = openConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, brandId);
        ps.setNString(2, productName.trim());
        ps.setString(3, storage.trim());

        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
    }

    return products;
}

    // 15. Lay san pham theo nhom, gop cac mau sac
    private List<Product> getCustomerProductGroups(
            int limit,
            boolean featuredOnly) throws SQLException {

        List<Product> products = new ArrayList<>();

        if (limit <= 0) {
            return products;
        }

        String sql =
            "WITH ProductGroups AS ( "
          + "    SELECT p.*, "
          + "           b.brand_name, "
          + "           c.category_name, "

          + "           ROW_NUMBER() OVER ( "
          + "               PARTITION BY p.brand_id, "
          + "                            p.product_name, "
          + "                            p.storage "
          + "               ORDER BY "
          + "                   CASE WHEN p.stock_quantity > 0 "
          + "                        THEN 0 ELSE 1 END, "
          + "                   p.product_id ASC "
          + "           ) AS rn, "

          + "           MAX(CASE WHEN p.is_featured = 1 "
          + "                    THEN 1 ELSE 0 END) "
          + "           OVER ( "
          + "               PARTITION BY p.brand_id, "
          + "                            p.product_name, "
          + "                            p.storage "
          + "           ) AS group_featured, "

          + "           MAX(p.created_at) OVER ( "
          + "               PARTITION BY p.brand_id, "
          + "                            p.product_name, "
          + "                            p.storage "
          + "           ) AS group_created_at "

          + "    FROM PRODUCT p "
          + "    INNER JOIN BRAND b "
          + "        ON p.brand_id = b.brand_id "
          + "    INNER JOIN CATEGORY c "
          + "        ON p.category_id = c.category_id "

          + "    WHERE p.status = 1 "
          + "      AND b.status = 1 "
          + "      AND c.status = 1 "
          + ") "

          + "SELECT TOP (?) * "
          + "FROM ProductGroups "
          + "WHERE rn = 1 ";

        if (featuredOnly) {
            sql += "AND group_featured = 1 ";
        }

        sql += "ORDER BY group_created_at DESC, product_id DESC";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Product product = mapResultSetToProduct(rs);

                    product.setBrandName(
                        rs.getString("brand_name")
                    );

                    product.setCategoryName(
                        rs.getString("category_name")
                    );

                    product.setFeatured(
                        rs.getBoolean("group_featured")
                    );

                    Timestamp groupDate =
                        rs.getTimestamp("group_created_at");

                    if (groupDate != null) {
                        product.setCreatedAt(
                            groupDate.toLocalDateTime()
                        );
                    }

                    products.add(product);
                }
            }
        }

        return products;
    }


    // 16. Lay san pham noi bat cho trang chu
    public List<Product> getFeaturedProducts(int limit)
            throws SQLException {

        return getCustomerProductGroups(limit, true);
    }


    // 17. Lay san pham moi cho trang chu
    public List<Product> getNewestProducts(int limit)
            throws SQLException {

        return getCustomerProductGroups(limit, false);
    }
    
    
    // 18. Tao CTE chung cho tim kiem, loc va phan trang
    private String getCustomerProductCte() {

        return
            "WITH RankedProducts AS ( "
          + " SELECT p.*, "
          + "        b.brand_name, "
          + "        c.category_name, "

          + "        ROW_NUMBER() OVER ( "
          + "            PARTITION BY p.brand_id, "
          + "                         p.product_name, "
          + "                         p.storage "
          + "            ORDER BY "
          + "                CASE WHEN p.stock_quantity > 0 "
          + "                     THEN 0 ELSE 1 END, "
          + "                p.product_id ASC "
          + "        ) AS rn, "

          + "        MIN(p.price) OVER ( "
          + "            PARTITION BY p.brand_id, "
          + "                         p.product_name, "
          + "                         p.storage "
          + "        ) AS group_min_price, "

          + "        MAX(p.created_at) OVER ( "
          + "            PARTITION BY p.brand_id, "
          + "                         p.product_name, "
          + "                         p.storage "
          + "        ) AS group_created_at, "

          + "        MAX(CASE WHEN p.is_featured = 1 "
          + "                 THEN 1 ELSE 0 END) OVER ( "
          + "            PARTITION BY p.brand_id, "
          + "                         p.product_name, "
          + "                         p.storage "
          + "        ) AS group_featured "

          + " FROM PRODUCT p "
          + " INNER JOIN BRAND b "
          + "     ON p.brand_id = b.brand_id "
          + " INNER JOIN CATEGORY c "
          + "     ON p.category_id = c.category_id "

          + " WHERE p.status = 1 "
          + "   AND b.status = 1 "
          + "   AND c.status = 1 "
          + "), "

          + "GroupedProducts AS ( "
          + " SELECT * FROM RankedProducts "
          + " WHERE rn = 1 "
          + ") ";
    }


    // 19. Tao dieu kien loc chung
    private String getCustomerProductFilter(
            String keyword,
            Integer brandId,
            Integer categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        StringBuilder sql = new StringBuilder(" WHERE 1 = 1 ");

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append(" AND product_name LIKE ? ");
        }

        if (brandId != null) {
            sql.append(" AND brand_id = ? ");
        }

        if (categoryId != null) {
            sql.append(" AND category_id = ? ");
        }

        if (minPrice != null) {
            sql.append(" AND group_min_price >= ? ");
        }

        if (maxPrice != null) {
            sql.append(" AND group_min_price <= ? ");
        }

        return sql.toString();
    }


    // 20. Gan tham so cho truy van loc san pham
    private int bindCustomerProductFilter(
            PreparedStatement ps,
            String keyword,
            Integer brandId,
            Integer categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice) throws SQLException {

        int index = 1;

        if (keyword != null && !keyword.trim().isEmpty()) {
            ps.setNString(index++, "%" + keyword.trim() + "%");
        }

        if (brandId != null) {
            ps.setInt(index++, brandId);
        }

        if (categoryId != null) {
            ps.setInt(index++, categoryId);
        }

        if (minPrice != null) {
            ps.setBigDecimal(index++, minPrice);
        }

        if (maxPrice != null) {
            ps.setBigDecimal(index++, maxPrice);
        }

        return index;
    }


    // 21. Lay danh sach san pham cho khach hang
    public List<Product> getCustomerProducts(
            String keyword,
            Integer brandId,
            Integer categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            String sort,
            int page,
            int pageSize) throws SQLException {

        List<Product> products = new ArrayList<>();

        if (page < 1 || pageSize < 1) {
            throw new IllegalArgumentException(
                "Trang va kich thuoc trang khong hop le."
            );
        }

        String orderBy;

        // Chi chap nhan cac lua chon sap xep hop le
        switch (sort == null ? "newest" : sort) {

            case "price-asc":
                orderBy = "group_min_price ASC, product_id DESC";
                break;

            case "price-desc":
                orderBy = "group_min_price DESC, product_id DESC";
                break;

            case "featured":
                orderBy = "group_featured DESC, group_created_at DESC";
                break;

            default:
                orderBy = "group_created_at DESC, product_id DESC";
                break;
        }

        String sql = getCustomerProductCte()
                   + " SELECT * FROM GroupedProducts "
                   + getCustomerProductFilter(
                        keyword, brandId, categoryId,
                        minPrice, maxPrice
                     )
                   + " ORDER BY " + orderBy
                   + " OFFSET ? ROWS "
                   + " FETCH NEXT ? ROWS ONLY";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            int index = bindCustomerProductFilter(
                ps, keyword, brandId, categoryId,
                minPrice, maxPrice
            );

            ps.setInt(index++, (page - 1) * pageSize);
            ps.setInt(index, pageSize);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Product product = mapResultSetToProduct(rs);

                    product.setBrandName(
                        rs.getString("brand_name")
                    );

                    product.setCategoryName(
                        rs.getString("category_name")
                    );

                    product.setFeatured(
                        rs.getBoolean("group_featured")
                    );

                    Timestamp timestamp =
                        rs.getTimestamp("group_created_at");

                    if (timestamp != null) {
                        product.setCreatedAt(
                            timestamp.toLocalDateTime()
                        );
                    }

                    products.add(product);
                }
            }
        }

        return products;
    }


    // 22. Dem tong so nhom san pham sau khi loc
    public int countCustomerProducts(
            String keyword,
            Integer brandId,
            Integer categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice) throws SQLException {

        String sql = getCustomerProductCte()
                   + " SELECT COUNT(*) "
                   + " FROM GroupedProducts "
                   + getCustomerProductFilter(
                        keyword, brandId, categoryId,
                        minPrice, maxPrice
                     );

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            bindCustomerProductFilter(
                ps, keyword, brandId, categoryId,
                minPrice, maxPrice
            );

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }

    
    // 23. Lay cac phien ban dung luong cua cung dong dien thoai
    
public List<Product> getStorageVariants(
        int brandId,
        String productName) throws SQLException {

    List<Product> products = new ArrayList<>();

    String sql =
        "WITH RankedStorage AS ( "
      + "SELECT p.*, "
      + "ROW_NUMBER() OVER ( "
      + "PARTITION BY p.storage "
      + "ORDER BY CASE WHEN p.stock_quantity > 0 "
      + "THEN 0 ELSE 1 END, p.product_id ASC "
      + ") AS rn "
      + "FROM PRODUCT p "
      + "INNER JOIN BRAND b ON p.brand_id = b.brand_id "
      + "INNER JOIN CATEGORY c ON p.category_id = c.category_id "
      + "WHERE p.brand_id = ? "
      + "AND p.product_name = ? "
      + "AND p.status = 1 "
      + "AND b.status = 1 "
      + "AND c.status = 1 "
      + ") "
      + "SELECT " + PRODUCT_COLUMNS
      + " FROM RankedStorage "
      + "WHERE rn = 1 "
      + "ORDER BY storage ASC";

    try (Connection conn = openConnection();
         PreparedStatement ps = conn.prepareStatement(sql)) {

        ps.setInt(1, brandId);
        ps.setNString(2, productName.trim());

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapResultSetToProduct(rs));
            }
        }
    }

    return products;
}


    // 24. Lay chi tiet san pham kem ten hang va loai may
    public Product getProductDetailById(int productId)
            throws SQLException {

        String sql =
            "SELECT p.*, "
          + "b.brand_name, "
          + "c.category_name "
          + "FROM PRODUCT p "
          + "INNER JOIN BRAND b "
          + "ON p.brand_id = b.brand_id "
          + "INNER JOIN CATEGORY c "
          + "ON p.category_id = c.category_id "
          + "WHERE p.product_id = ? "
          + "AND b.status = 1 "
          + "AND c.status = 1";

        try (Connection conn = openConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Product product =
                            mapResultSetToProduct(rs);

                    product.setBrandName(
                        rs.getString("brand_name")
                    );

                    product.setCategoryName(
                        rs.getString("category_name")
                    );

                    return product;
                }
            }
        }

        return null;
    }

    
}