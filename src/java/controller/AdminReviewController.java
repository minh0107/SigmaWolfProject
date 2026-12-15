/**
 * Date:2026/12/13
 * Description: Servlet handling admin review moderation (/admin/reviews)
 */
package controller;

import dao.ReviewDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import model.Review;

public class AdminReviewController extends HttpServlet {

    private final ReviewDAO reviewDAO = new ReviewDAO();

    private boolean isAdmin(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return false;
        }
        Object role = session.getAttribute("role");
        return role != null && "ADMIN".equalsIgnoreCase(role.toString());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền truy cập trang quản trị.");
            return;
        }
        req.setCharacterEncoding("UTF-8");
        String keyword = req.getParameter("q");
        String ratingParam = req.getParameter("rating");
        String statusFilter = req.getParameter("status");
        if (statusFilter == null || statusFilter.isBlank()) {
            statusFilter = "ALL";
        }
        Integer ratingFilter = null;
        if (ratingParam != null && !ratingParam.isBlank()) {
            try {
                int r = Integer.parseInt(ratingParam);
                if (r >= 1 && r <= 5) {
                    ratingFilter = r;
                }
            } catch (NumberFormatException ignored) {
            }
        }

        try {
            String editIdParam = req.getParameter("editId");
            if (editIdParam != null && !editIdParam.isBlank()) {
                try {
                    int editId = Integer.parseInt(editIdParam);
                    Review editing = reviewDAO.getReviewById(editId);
                    if (editing != null) {
                        req.setAttribute("editingReview", editing);
                    }
                } catch (NumberFormatException ignored) {
                }
            }

            List<Review> reviews = reviewDAO.getAllReviewsForAdmin(keyword, ratingFilter, statusFilter);
            req.setAttribute("reviews", reviews);
            req.setAttribute("keyword", keyword == null ? "" : keyword.trim());
            req.setAttribute("selectedRating", ratingFilter == null ? 0 : ratingFilter);
            req.setAttribute("currentStatus", statusFilter.toUpperCase());
            req.getRequestDispatcher("/admin/reviews.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách đánh giá (Admin)", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền thực hiện thao tác này.");
            return;
        }
        req.setCharacterEncoding("UTF-8");
        HttpSession session = req.getSession();
        String action = req.getParameter("action");

        try {
            if ("toggleStatus".equals(action)) {
                int reviewId = Integer.parseInt(req.getParameter("reviewId"));
                boolean ok = reviewDAO.toggleReviewStatus(reviewId);
                session.setAttribute(ok ? "flashSuccess" : "flashError",
                        ok ? "Đã cập nhật trạng thái hiển thị của đánh giá #" + reviewId + "." : "Không tìm thấy đánh giá.");
            } else if ("update".equals(action)) {
                int reviewId = Integer.parseInt(req.getParameter("reviewId"));
                int rating = Integer.parseInt(req.getParameter("rating"));
                String comment = req.getParameter("comment");
                String err = reviewDAO.updateReview(reviewId, null, rating, comment, true);
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Đã cập nhật đánh giá #" + reviewId + ".");
            } else if ("delete".equals(action)) {
                int reviewId = Integer.parseInt(req.getParameter("reviewId"));
                String err = reviewDAO.deleteReview(reviewId, null, true);
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Đã xóa đánh giá #" + reviewId + ".");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Dữ liệu không hợp lệ.");
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý đánh giá (Admin)", e);
        }

        StringBuilder redirect = new StringBuilder(req.getContextPath()).append("/admin/reviews");
        String q = req.getParameter("filterQ");
        String rating = req.getParameter("filterRating");
        String status = req.getParameter("filterStatus");
        String sep = "?";
        if (q != null && !q.isBlank()) {
            redirect.append(sep).append("q=").append(URLEncoder.encode(q.trim(), StandardCharsets.UTF_8));
            sep = "&";
        }
        if (rating != null && !rating.isBlank() && !"0".equals(rating)) {
            redirect.append(sep).append("rating=").append(rating);
            sep = "&";
        }
        if (status != null && !status.isBlank()) {
            redirect.append(sep).append("status=").append(status);
        }
        resp.sendRedirect(redirect.toString());
    }
}
