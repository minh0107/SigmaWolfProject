/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Data access for cart management 
 * and stock checks
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.CartItem;
import utils.DBContext;

public class CartDAO {

    public List<CartItem> getCartByUserId(int userId) throws SQLException {
        List<CartItem> list = new ArrayList<>();
        String sql = """
            SELECT c.cart_id, c.user_id, c.product_id, c.quantity, c.added_at,
                   p.product_name, p.color, p.storage, p.price,
                   p.stock_quantity, p.image_url, p.status AS product_status
            FROM CART c
            INNER JOIN PRODUCT p ON c.product_id = p.product_id
            WHERE c.user_id = ?
            ORDER BY c.added_at DESC
        """;
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CartItem item = new CartItem();
                    item.setCartId(rs.getInt("cart_id"));
                    item.setUserId(rs.getInt("user_id"));
                    item.setProductId(rs.getInt("product_id"));
                    item.setQuantity(rs.getInt("quantity"));
                    item.setAddedAt(rs.getTimestamp("added_at"));
                    item.setProductName(rs.getNString("product_name"));
                    item.setColor(rs.getNString("color"));
                    item.setStorage(rs.getString("storage"));
                    item.setPrice(rs.getBigDecimal("price"));
                    item.setStockQuantity(rs.getInt("stock_quantity"));
                    item.setImageUrl(rs.getNString("image_url"));
                    item.setProductStatus(rs.getBoolean("product_status"));
                    list.add(item);
                }
            }
        }
        return list;
    }

    public int countCartItems(int userId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM CART WHERE user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    public String addToCart(int userId, int productId, int addQty) throws SQLException {
        if (addQty <= 0) {
            return "Số lượng thêm vào giỏ phải lớn hơn 0.";
        }
        try (Connection conn = DBContext.getConnection()) {
            conn.setAutoCommit(false);
            try {
                String productSql = "SELECT stock_quantity, status FROM PRODUCT WITH (UPDLOCK, ROWLOCK) WHERE product_id = ?";
                int stock;
                boolean active;
                try (PreparedStatement ps = conn.prepareStatement(productSql)) {
                    ps.setInt(1, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return "Sản phẩm không tồn tại.";
                        }
                        stock = rs.getInt("stock_quantity");
                        active = rs.getBoolean("status");
                    }
                }
                if (!active) {
                    conn.rollback();
                    return "Sản phẩm hiện đã ngừng kinh doanh.";
                }
                if (stock <= 0) {
                    conn.rollback();
                    return "Sản phẩm đã hết hàng.";
                }

                String checkSql = "SELECT cart_id, quantity FROM CART WHERE user_id = ? AND product_id = ?";
                Integer existingCartId = null;
                int existingQty = 0;
                try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                    ps.setInt(1, userId);
                    ps.setInt(2, productId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            existingCartId = rs.getInt("cart_id");
                            existingQty = rs.getInt("quantity");
                        }
                    }
                }

                int newQty = existingQty + addQty;
                if (newQty > stock) {
                    conn.rollback();
                    return "Số lượng vượt quá tồn kho (còn " + stock + " sản phẩm).";
                }

                if (existingCartId == null) {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "INSERT INTO CART (user_id, product_id, quantity) VALUES (?, ?, ?)")) {
                        ps.setInt(1, userId);
                        ps.setInt(2, productId);
                        ps.setInt(3, newQty);
                        ps.executeUpdate();
                    }
                } else {
                    try (PreparedStatement ps = conn.prepareStatement(
                            "UPDATE CART SET quantity = ? WHERE cart_id = ? AND user_id = ?")) {
                        ps.setInt(1, newQty);
                        ps.setInt(2, existingCartId);
                        ps.setInt(3, userId);
                        ps.executeUpdate();
                    }
                }
                conn.commit();
                return null;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public String updateQuantity(int userId, int cartId, int newQty) throws SQLException {
        if (newQty <= 0) {
            return "Số lượng phải lớn hơn 0.";
        }
        String sql = """
            SELECT p.stock_quantity, p.status
            FROM CART c
            INNER JOIN PRODUCT p ON c.product_id = p.product_id
            WHERE c.cart_id = ? AND c.user_id = ?
        """;
        try (Connection conn = DBContext.getConnection()) {
            int stock;
            boolean active;
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, cartId);
                ps.setInt(2, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return "Không tìm thấy sản phẩm trong giỏ hàng.";
                    }
                    stock = rs.getInt("stock_quantity");
                    active = rs.getBoolean("status");
                }
            }
            if (!active) {
                return "Sản phẩm đã ngừng kinh doanh, vui lòng xóa khỏi giỏ.";
            }
            if (newQty > stock) {
                return "Số lượng vượt quá tồn kho (còn " + stock + " sản phẩm).";
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "UPDATE CART SET quantity = ? WHERE cart_id = ? AND user_id = ?")) {
                ps.setInt(1, newQty);
                ps.setInt(2, cartId);
                ps.setInt(3, userId);
                ps.executeUpdate();
            }
            return null;
        }
    }

    public boolean removeItem(int userId, int cartId) throws SQLException {
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM CART WHERE cart_id = ? AND user_id = ?")) {
            ps.setInt(1, cartId);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        }
    }
}
