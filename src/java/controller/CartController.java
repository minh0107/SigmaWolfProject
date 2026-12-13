/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Servlet handling shopping 
 * cart operations (/cart)
 */
package controller;

import dao.CartDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import model.CartItem;

public class CartController extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();

    private Integer getUserId(HttpServletRequest req) {
        HttpSession session = req.getSession(false);
        if (session == null) {
            return null;
        }
        Object val = session.getAttribute("userId");
        return (val instanceof Integer) ? (Integer) val : null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer userId = getUserId(req);
        if (userId == null) {
            req.setAttribute("error", "Vui lòng đăng nhập để xem giỏ hàng.");
            req.getRequestDispatcher("/cart.jsp").forward(req, resp);
            return;
        }
        try {
            List<CartItem> items = cartDAO.getCartByUserId(userId);
            BigDecimal total = BigDecimal.ZERO;
            int totalQty = 0;
            for (CartItem item : items) {
                total = total.add(item.getSubtotal());
                totalQty += item.getQuantity();
            }
            req.getSession().setAttribute("cartCount", totalQty);
            req.setAttribute("cartItems", items);
            req.setAttribute("cartTotal", total);
            req.getRequestDispatcher("/cart.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải giỏ hàng", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer userId = getUserId(req);
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        String action = req.getParameter("action");
        HttpSession session = req.getSession();
        try {
            if ("add".equals(action)) {
                int productId = Integer.parseInt(req.getParameter("productId"));
                int quantity = Integer.parseInt(req.getParameter("quantity"));
                String err = cartDAO.addToCart(userId, productId, quantity);
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Đã thêm sản phẩm vào giỏ hàng.");
            } else if ("update".equals(action)) {
                int cartId = Integer.parseInt(req.getParameter("cartId"));
                int quantity = Integer.parseInt(req.getParameter("quantity"));
                String err = cartDAO.updateQuantity(userId, cartId, quantity);
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Đã cập nhật số lượng.");
            } else if ("remove".equals(action)) {
                int cartId = Integer.parseInt(req.getParameter("cartId"));
                cartDAO.removeItem(userId, cartId);
                session.setAttribute("flashSuccess", "Đã xóa sản phẩm khỏi giỏ hàng.");
            }
            session.setAttribute("cartCount", cartDAO.countCartItems(userId));
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Dữ liệu số lượng không hợp lệ.");
        } catch (SQLException e) {
            throw new ServletException("Lỗi cập nhật giỏ hàng", e);
        }
        resp.sendRedirect(req.getContextPath() + "/cart");
    }
}
