/**
 * Date:2026/12/13
 * Description: Data access for product reviews with completed-order purchase verification
 */
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.PurchasedProduct;
import model.Review;
import utils.DBContext;

public class ReviewDAO {

    private static final String REVIEWER_NAME_EXPR = """
        COALESCE(
            NULLIF(r.reviewer_name, N''),
            (SELECT TOP 1 o2.receiver_name FROM ORDERS o2 WHERE o2.user_id = r.user_id ORDER BY o2.order_id DESC),
            N'Khách hàng #' + CAST(r.user_id AS NVARCHAR(20))
        )
    """;

    public Integer findCompletedOrderIdForProduct(Connection conn, int userId, int productId) throws SQLException {
        String sql = """
            SELECT TOP 1 o.order_id
            FROM ORDERS o
            INNER JOIN ORDER_ITEM oi ON o.order_id = oi.order_id
            WHERE o.user_id = ? AND oi.product_id = ? AND o.order_status = 'COMPLETED'
            ORDER BY o.completed_at DESC, o.order_id DESC
        """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("order_id");
                }
            }
        }
        return null;
    }

    public boolean hasPurchasedProduct(int userId, int productId) throws SQLException {
        try (Connection conn = DBContext.getConnection()) {
            return findCompletedOrderIdForProduct(conn, userId, productId) != null;
        }
    }

    public PurchasedProduct getProductSummary(int productId) throws SQLException {
        String sql = "SELECT product_id, product_name, color, storage, image_url FROM PRODUCT WHERE product_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    PurchasedProduct pp = new PurchasedProduct();
                    pp.setProductId(rs.getInt("product_id"));
                    pp.setProductName(rs.getNString("product_name"));
                    pp.setColor(rs.getNString("color"));
                    pp.setStorage(rs.getString("storage"));
                    pp.setImageUrl(rs.getNString("image_url"));
                    return pp;
                }
            }
        }
        return null;
    }

    public List<PurchasedProduct> getPurchasedProductsWithReviewStatus(int userId) throws SQLException {
        List<PurchasedProduct> list = new ArrayList<>();
        String sql = """
            WITH RankedPurchases AS (
                SELECT oi.product_id,
                       o.order_id,
                       COALESCE(p.product_name, oi.product_name) AS product_name,
                       COALESCE(p.color, oi.color) AS color,
                       COALESCE(p.storage, oi.storage) AS storage,
                       p.image_url,
                       o.completed_at,
                       ROW_NUMBER() OVER (
                           PARTITION BY oi.product_id
                           ORDER BY o.completed_at DESC, o.order_id DESC
                       ) AS rn
                FROM ORDERS o
                INNER JOIN ORDER_ITEM oi ON o.order_id = oi.order_id
                LEFT JOIN PRODUCT p ON oi.product_id = p.product_id
                WHERE o.user_id = ? AND o.order_status = 'COMPLETED'
            )
            SELECT rp.product_id, rp.order_id, rp.product_name, rp.color, rp.storage,
                   rp.image_url, rp.completed_at,
                   r.review_id, r.user_id, r.order_id AS rev_order_id, r.reviewer_name,
                   r.rating, r.comment, r.created_at, r.updated_at, r.status AS rev_status
            FROM RankedPurchases rp
            LEFT JOIN REVIEW r ON r.user_id = ? AND r.product_id = rp.product_id
            WHERE rp.rn = 1
            ORDER BY rp.completed_at DESC, rp.order_id DESC
        """;
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    PurchasedProduct pp = new PurchasedProduct();
                    pp.setProductId(rs.getInt("product_id"));
                    pp.setOrderId(rs.getInt("order_id"));
                    pp.setProductName(rs.getNString("product_name"));
                    pp.setColor(rs.getNString("color"));
                    pp.setStorage(rs.getString("storage"));
                    pp.setImageUrl(rs.getNString("image_url"));
                    pp.setCompletedAt(rs.getTimestamp("completed_at"));

                    int revId = rs.getInt("review_id");
                    if (!rs.wasNull()) {
                        Review r = new Review();
                        r.setReviewId(revId);
                        r.setUserId(rs.getInt("user_id"));
                        r.setProductId(pp.getProductId());
                        int rOrderId = rs.getInt("rev_order_id");
                        r.setOrderId(rs.wasNull() ? null : rOrderId);
                        r.setReviewerName(rs.getNString("reviewer_name"));
                        r.setRating(rs.getInt("rating"));
                        r.setComment(rs.getNString("comment"));
                        r.setCreatedAt(rs.getTimestamp("created_at"));
                        r.setUpdatedAt(rs.getTimestamp("updated_at"));
                        r.setStatus(rs.getBoolean("rev_status"));
                        pp.setExistingReview(r);
                    }
                    list.add(pp);
                }
            }
        }
        return list;
    }

    public Map<Integer, Review> getReviewedProductMapByUser(int userId) throws SQLException {
        Map<Integer, Review> map = new HashMap<>();
        for (Review r : getReviewsByUserId(userId)) {
            map.put(r.getProductId(), r);
        }
        return map;
    }

    public List<Review> getReviewsByProductId(int productId, boolean includeHidden) throws SQLException {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT r.review_id, r.user_id, r.product_id, r.order_id, "
                + REVIEWER_NAME_EXPR + " AS display_name, "
                + "p.product_name, p.color, p.storage, p.image_url, "
                + "r.rating, r.comment, r.created_at, r.updated_at, r.status "
                + "FROM REVIEW r "
                + "LEFT JOIN PRODUCT p ON r.product_id = p.product_id "
                + "WHERE r.product_id = ? "
                + (includeHidden ? "" : "AND r.status = 1 ")
                + "ORDER BY r.created_at DESC, r.review_id DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Map<Integer, Integer> getRatingBreakdown(int productId) throws SQLException {
        Map<Integer, Integer> counts = new LinkedHashMap<>();
        for (int star = 5; star >= 1; star--) {
            counts.put(star, 0);
        }
        String sql = "SELECT rating, COUNT(*) AS cnt FROM REVIEW WHERE product_id = ? AND status = 1 GROUP BY rating";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int rating = rs.getInt("rating");
                    if (counts.containsKey(rating)) {
                        counts.put(rating, rs.getInt("cnt"));
                    }
                }
            }
        }
        return counts;
    }

    public List<Review> getReviewsByUserId(int userId) throws SQLException {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT r.review_id, r.user_id, r.product_id, r.order_id, "
                + REVIEWER_NAME_EXPR + " AS display_name, "
                + "p.product_name, p.color, p.storage, p.image_url, "
                + "r.rating, r.comment, r.created_at, r.updated_at, r.status "
                + "FROM REVIEW r "
                + "LEFT JOIN PRODUCT p ON r.product_id = p.product_id "
                + "WHERE r.user_id = ? "
                + "ORDER BY r.created_at DESC, r.review_id DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Review> getRecentPublicReviews(int limit) throws SQLException {
        List<Review> list = new ArrayList<>();
        String sql = "SELECT TOP (?) r.review_id, r.user_id, r.product_id, r.order_id, "
                + REVIEWER_NAME_EXPR + " AS display_name, "
                + "p.product_name, p.color, p.storage, p.image_url, "
                + "r.rating, r.comment, r.created_at, r.updated_at, r.status "
                + "FROM REVIEW r "
                + "LEFT JOIN PRODUCT p ON r.product_id = p.product_id "
                + "WHERE r.status = 1 "
                + "ORDER BY r.created_at DESC, r.review_id DESC";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Review> getAllReviewsForAdmin(String keyword, Integer ratingFilter, String statusFilter) throws SQLException {
        List<Review> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT r.review_id, r.user_id, r.product_id, r.order_id, "
                + REVIEWER_NAME_EXPR + " AS display_name, "
                + "p.product_name, p.color, p.storage, p.image_url, "
                + "r.rating, r.comment, r.created_at, r.updated_at, r.status "
                + "FROM REVIEW r "
                + "LEFT JOIN PRODUCT p ON r.product_id = p.product_id "
                + "WHERE 1=1 "
        );
        List<Object> params = new ArrayList<>();
        if (keyword != null && !keyword.isBlank()) {
            sql.append(" AND (p.product_name LIKE ? OR r.comment LIKE ? OR " + REVIEWER_NAME_EXPR + " LIKE ?)");
            String kw = "%" + keyword.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        if (ratingFilter != null && ratingFilter >= 1 && ratingFilter <= 5) {
            sql.append(" AND r.rating = ?");
            params.add(ratingFilter);
        }
        if ("VISIBLE".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND r.status = 1");
        } else if ("HIDDEN".equalsIgnoreCase(statusFilter)) {
            sql.append(" AND r.status = 0");
        }
        sql.append(" ORDER BY r.created_at DESC, r.review_id DESC");

        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                Object val = params.get(i);
                if (val instanceof Integer) {
                    ps.setInt(i + 1, (Integer) val);
                } else {
                    ps.setNString(i + 1, val.toString());
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Review getReviewById(int reviewId) throws SQLException {
        String sql = "SELECT r.review_id, r.user_id, r.product_id, r.order_id, "
                + REVIEWER_NAME_EXPR + " AS display_name, "
                + "p.product_name, p.color, p.storage, p.image_url, "
                + "r.rating, r.comment, r.created_at, r.updated_at, r.status "
                + "FROM REVIEW r "
                + "LEFT JOIN PRODUCT p ON r.product_id = p.product_id "
                + "WHERE r.review_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Review getReviewByUserAndProduct(int userId, int productId) throws SQLException {
        String sql = "SELECT r.review_id, r.user_id, r.product_id, r.order_id, "
                + REVIEWER_NAME_EXPR + " AS display_name, "
                + "p.product_name, p.color, p.storage, p.image_url, "
                + "r.rating, r.comment, r.created_at, r.updated_at, r.status "
                + "FROM REVIEW r "
                + "LEFT JOIN PRODUCT p ON r.product_id = p.product_id "
                + "WHERE r.user_id = ? AND r.product_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public String createReview(int userId, int productId, int rating, String comment, String reviewerName) throws SQLException {
        if (rating < 1 || rating > 5) {
            return "Số sao đánh giá phải từ 1 đến 5.";
        }
        if (comment == null || comment.isBlank()) {
            return "Vui lòng nhập nội dung đánh giá.";
        }
        String cleanComment = comment.trim();
        if (cleanComment.length() > 1000) {
            return "Nội dung đánh giá tối đa 1000 ký tự.";
        }

        try (Connection conn = DBContext.getConnection()) {
            Integer orderId = findCompletedOrderIdForProduct(conn, userId, productId);
            if (orderId == null) {
                return "Bạn chỉ có thể đánh giá sản phẩm sau khi đơn hàng chứa sản phẩm này đã hoàn thành.";
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT 1 FROM REVIEW WHERE user_id = ? AND product_id = ?")) {
                ps.setInt(1, userId);
                ps.setInt(2, productId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return "Bạn đã đánh giá sản phẩm này rồi. Vui lòng chỉnh sửa đánh giá hiện có.";
                    }
                }
            }

            String resolvedName = (reviewerName != null && !reviewerName.isBlank()) ? reviewerName.trim() : null;
            if (resolvedName == null) {
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT receiver_name FROM ORDERS WHERE order_id = ?")) {
                    ps.setInt(1, orderId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            resolvedName = rs.getNString("receiver_name");
                        }
                    }
                }
            }

            String insertSql = """
                INSERT INTO REVIEW (user_id, product_id, order_id, reviewer_name, rating, comment, status)
                VALUES (?, ?, ?, ?, ?, ?, 1)
            """;
            try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, userId);
                ps.setInt(2, productId);
                ps.setInt(3, orderId);
                ps.setNString(4, resolvedName);
                ps.setInt(5, rating);
                ps.setNString(6, cleanComment);
                ps.executeUpdate();
            }
            return null;
        }
    }

    public String updateReview(int reviewId, Integer userId, int rating, String comment, boolean isAdmin) throws SQLException {
        if (rating < 1 || rating > 5) {
            return "Số sao đánh giá phải từ 1 đến 5.";
        }
        if (comment == null || comment.isBlank()) {
            return "Vui lòng nhập nội dung đánh giá.";
        }
        String cleanComment = comment.trim();
        if (cleanComment.length() > 1000) {
            return "Nội dung đánh giá tối đa 1000 ký tự.";
        }

        String sql = isAdmin
                ? "UPDATE REVIEW SET rating = ?, comment = ?, updated_at = SYSDATETIME() WHERE review_id = ?"
                : "UPDATE REVIEW SET rating = ?, comment = ?, updated_at = SYSDATETIME() WHERE review_id = ? AND user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, rating);
            ps.setNString(2, cleanComment);
            ps.setInt(3, reviewId);
            if (!isAdmin) {
                if (userId == null) {
                    return "Không xác định được người dùng.";
                }
                ps.setInt(4, userId);
            }
            if (ps.executeUpdate() == 0) {
                return "Không tìm thấy đánh giá hoặc bạn không có quyền chỉnh sửa.";
            }
            return null;
        }
    }

    public boolean toggleReviewStatus(int reviewId) throws SQLException {
        String sql = "UPDATE REVIEW SET status = CASE WHEN status = 1 THEN 0 ELSE 1 END WHERE review_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            return ps.executeUpdate() > 0;
        }
    }

    public String deleteReview(int reviewId, Integer userId, boolean isAdmin) throws SQLException {
        String sql = isAdmin
                ? "DELETE FROM REVIEW WHERE review_id = ?"
                : "DELETE FROM REVIEW WHERE review_id = ? AND user_id = ?";
        try (Connection conn = DBContext.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, reviewId);
            if (!isAdmin) {
                if (userId == null) {
                    return "Không xác định được người dùng.";
                }
                ps.setInt(2, userId);
            }
            if (ps.executeUpdate() == 0) {
                return "Không tìm thấy đánh giá hoặc bạn không có quyền xóa.";
            }
            return null;
        }
    }

    private Review mapRow(ResultSet rs) throws SQLException {
        Review r = new Review();
        r.setReviewId(rs.getInt("review_id"));
        r.setUserId(rs.getInt("user_id"));
        r.setProductId(rs.getInt("product_id"));
        int orderId = rs.getInt("order_id");
        r.setOrderId(rs.wasNull() ? null : orderId);
        r.setReviewerName(rs.getNString("display_name"));
        r.setProductName(rs.getNString("product_name"));
        r.setProductColor(rs.getNString("color"));
        r.setProductStorage(rs.getString("storage"));
        r.setProductImageUrl(rs.getNString("image_url"));
        r.setRating(rs.getInt("rating"));
        r.setComment(rs.getNString("comment"));
        r.setCreatedAt(rs.getTimestamp("created_at"));
        r.setUpdatedAt(rs.getTimestamp("updated_at"));
        r.setStatus(rs.getBoolean("status"));
        return r;
    }
}
