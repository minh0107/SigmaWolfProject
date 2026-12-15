/**
 * Date:2026/12/13
 * Description: Servlet handling customer product reviews with completed-order check (/reviews)
 */
package controller;

import dao.ReviewDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import model.PurchasedProduct;
import model.Review;

public class ReviewController extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    private Integer getUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object val = session.getAttribute("userId");
        return (val instanceof Integer) ? (Integer) val : null;
    }

    private String getSessionReviewerName(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object fullName = session.getAttribute("fullName");
        if (fullName != null && !fullName.toString().isBlank()) {
            return fullName.toString();
        }
        Object username = session.getAttribute("username");
        if (username != null && !username.toString().isBlank()) {
            return username.toString();
        }
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer userId = getUserId(req);
        String productIdParam = req.getParameter("productId");
        String editIdParam = req.getParameter("editId");

        try {
            if (userId != null) {
                req.setAttribute("purchasedProducts", reviewDAO.getPurchasedProductsWithReviewStatus(userId));
                req.setAttribute("myReviews", reviewDAO.getReviewsByUserId(userId));

                if (editIdParam != null && !editIdParam.isBlank()) {
                    try {
                        int editId = Integer.parseInt(editIdParam);
                        Review r = reviewDAO.getReviewById(editId);
                        if (r != null && r.getUserId() == userId) {
                            req.setAttribute("editingReview", r);
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            if (productIdParam != null && !productIdParam.isBlank()) {
                try {
                    int productId = Integer.parseInt(productIdParam);
                    PurchasedProduct product = reviewDAO.getProductSummary(productId);
                    if (product == null) {
                        req.setAttribute("error", "Không tìm thấy sản phẩm.");
                    } else {
                        List<Review> productReviews = reviewDAO.getReviewsByProductId(productId, false);
                        Map<Integer, Integer> breakdown = reviewDAO.getRatingBreakdown(productId);
                        int totalReviews = 0;
                        int weightedSum = 0;
                        for (Map.Entry<Integer, Integer> entry : breakdown.entrySet()) {
                            totalReviews += entry.getValue();
                            weightedSum += entry.getKey() * entry.getValue();
                        }
                        double avgRating = totalReviews == 0 ? 0.0 : (double) weightedSum / totalReviews;

                        req.setAttribute("selectedProduct", product);
                        req.setAttribute("productReviews", productReviews);
                        req.setAttribute("ratingBreakdown", breakdown);
                        req.setAttribute("totalReviews", totalReviews);
                        req.setAttribute("averageRating", avgRating);

                        if (userId != null) {
                            boolean hasPurchased = reviewDAO.hasPurchasedProduct(userId, productId);
                            Review userReview = reviewDAO.getReviewByUserAndProduct(userId, productId);
                            req.setAttribute("canReviewProduct", hasPurchased && userReview == null);
                            req.setAttribute("hasPurchasedProduct", hasPurchased);
                            req.setAttribute("userProductReview", userReview);
                        }
                    }
                } catch (NumberFormatException e) {
                    req.setAttribute("error", "Mã sản phẩm không hợp lệ.");
                }
            } else {
                req.setAttribute("recentReviews", reviewDAO.getRecentPublicReviews(12));
            }

            req.getRequestDispatcher("/reviews.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải trang đánh giá sản phẩm", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Integer userId = getUserId(req);
        HttpSession session = req.getSession();
        String productIdParam = req.getParameter("productId");

        if (userId == null) {
            session.setAttribute("flashError", "Vui lòng đăng nhập để thực hiện đánh giá sản phẩm.");
            resp.sendRedirect(buildRedirectUrl(req, productIdParam));
            return;
        }

        String action = req.getParameter("action");
        try {
            if ("create".equals(action)) {
                int productId = Integer.parseInt(productIdParam);
                int rating = Integer.parseInt(req.getParameter("rating"));
                String comment = req.getParameter("comment");
                String err = reviewDAO.createReview(userId, productId, rating, comment, getSessionReviewerName(req));
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Cảm ơn bạn! Đánh giá sản phẩm đã được ghi nhận.");
            } else if ("update".equals(action)) {
                int reviewId = Integer.parseInt(req.getParameter("reviewId"));
                int rating = Integer.parseInt(req.getParameter("rating"));
                String comment = req.getParameter("comment");
                String err = reviewDAO.updateReview(reviewId, userId, rating, comment, false);
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Đã cập nhật đánh giá của bạn.");
            } else if ("delete".equals(action)) {
                int reviewId = Integer.parseInt(req.getParameter("reviewId"));
                String err = reviewDAO.deleteReview(reviewId, userId, false);
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Đã xóa đánh giá.");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Dữ liệu đánh giá không hợp lệ.");
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý đánh giá sản phẩm", e);
        }
        resp.sendRedirect(buildRedirectUrl(req, productIdParam));
    }

    private String buildRedirectUrl(HttpServletRequest req, String productIdParam) {
        String base = req.getContextPath() + "/reviews";
        if (productIdParam != null && !productIdParam.isBlank()) {
            return base + "?productId=" + productIdParam.trim();
        }
        return base;
    }
}
