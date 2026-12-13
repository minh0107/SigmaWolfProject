/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Servlet handling admin order management 
 * and status updates (/admin/orders)
 */
package controller;

import dao.OrderDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import model.Order;


public class AdminOrderController extends HttpServlet {

    private final OrderDAO orderDAO = new OrderDAO();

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
        String status = req.getParameter("status");
        if (status == null || status.isBlank()) {
            status = "ALL";
        }
        try {
            List<Order> orders = orderDAO.getAllOrders(status);
            req.setAttribute("orders", orders);
            req.setAttribute("currentStatus", status.toUpperCase());
            req.getRequestDispatcher("/admin/orders.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách đơn hàng (Admin)", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!isAdmin(req)) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Bạn không có quyền thực hiện thao tác này.");
            return;
        }
        String statusFilter = req.getParameter("filterStatus");
        HttpSession session = req.getSession();
        if ("updateStatus".equals(req.getParameter("action"))) {
            try {
                int orderId = Integer.parseInt(req.getParameter("orderId"));
                String newStatus = req.getParameter("newStatus");
                String err = orderDAO.updateOrderStatusByAdmin(orderId, newStatus);
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Đã cập nhật đơn #" + orderId + " sang trạng thái " + newStatus + ".");
            } catch (NumberFormatException e) {
                session.setAttribute("flashError", "Mã đơn hàng không hợp lệ.");
            } catch (SQLException e) {
                throw new ServletException("Lỗi cập nhật trạng thái đơn hàng", e);
            }
        }
        String redirect = req.getContextPath() + "/admin/orders";
        if (statusFilter != null && !statusFilter.isBlank()) {
            redirect += "?status=" + statusFilter;
        }
        resp.sendRedirect(redirect);
    }
}
