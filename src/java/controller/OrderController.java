/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Servlet handling user order history 
 * and cancellation (/orders)
 */
package controller;

import dao.OrderDAO;
import dao.ReviewDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import model.Order;

public class OrderController extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            req.setAttribute("error", "Vui lòng đăng nhập để xem đơn hàng của bạn.");
            req.getRequestDispatcher("/orders.jsp").forward(req, resp);
            return;
        }

        String action = req.getParameter("action");
        try {
            if ("detail".equals(action)) {
                int orderId = Integer.parseInt(req.getParameter("id"));
                Order order = orderDAO.getOrderDetail(orderId, userId);
                if (order == null) {
                    session.setAttribute("flashError", "Không tìm thấy đơn hàng.");
                    resp.sendRedirect(req.getContextPath() + "/orders");
                    return;
                }
                req.setAttribute("order", order);
                if ("COMPLETED".equals(order.getOrderStatus())) {
                    try {
                        req.setAttribute("reviewedMap", reviewDAO.getReviewedProductMapByUser(userId));
                    } catch (SQLException ignored) {
                    }
                }
                req.getRequestDispatcher("/order-detail.jsp").forward(req, resp);
                return;
            }

            List<Order> orders = orderDAO.getOrdersByUserId(userId);
            req.setAttribute("orders", orders);
            req.getRequestDispatcher("/orders.jsp").forward(req, resp);
        } catch (NumberFormatException e) {
            resp.sendRedirect(req.getContextPath() + "/orders");
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải đơn hàng", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/orders");
            return;
        }

        if ("cancel".equals(req.getParameter("action"))) {
            try {
                int orderId = Integer.parseInt(req.getParameter("orderId"));
                String err = orderDAO.cancelOrderByUser(orderId, userId);
                if (err != null) {
                    session.setAttribute("flashError", err);
                } else {
                    session.setAttribute("flashSuccess", "Đã hủy đơn hàng #" + orderId + " và hoàn tồn kho.");
                }
                resp.sendRedirect(req.getContextPath() + "/orders?action=detail&id=" + orderId);
                return;
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã đơn hàng không hợp lệ.");
            } catch (SQLException e) {
                throw new ServletException("Lỗi hủy đơn hàng", e);
            }
        }
        resp.sendRedirect(req.getContextPath() + "/orders");
    }
}
