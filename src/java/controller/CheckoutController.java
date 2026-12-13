/**
 * Date:2026/12/13
 * @author: nh.duyanh 
 * Description: Servlet handling voucher application 
 * and COD checkout (/checkout)
 */
package controller;

import dao.AddressDAO;
import dao.CartDAO;
import dao.OrderDAO;
import dao.VoucherDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import model.Address;
import model.CartItem;

public class CheckoutController extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();
    private final AddressDAO addressDAO = new AddressDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();
    private final OrderDAO orderDAO = new OrderDAO();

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
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        renderCheckout(req, resp, userId, null, null);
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
        String voucherCode = req.getParameter("voucherCode");

        if ("applyVoucher".equals(action)) {
            renderCheckout(req, resp, userId, voucherCode, null);
            return;
        }
        if ("placeOrder".equals(action)) {
            String addrParam = req.getParameter("addressId");
            if (addrParam == null || addrParam.isBlank()) {
                renderCheckout(req, resp, userId, voucherCode, "Vui lòng chọn địa chỉ nhận hàng.");
                return;
            }
            try {
                int addressId = Integer.parseInt(addrParam);
                OrderDAO.PlaceOrderResult result = orderDAO.placeOrderCOD(userId, addressId, voucherCode);
                if (!result.isSuccess()) {
                    renderCheckout(req, resp, userId, voucherCode, result.getError());
                    return;
                }
                req.getSession().setAttribute("cartCount", 0);
                req.getSession().setAttribute("flashSuccess",
                        "Đặt hàng Ship COD thành công! Mã đơn hàng: #" + result.getOrderId());
                resp.sendRedirect(req.getContextPath() + "/orders?action=detail&id=" + result.getOrderId());
            } catch (NumberFormatException e) {
                renderCheckout(req, resp, userId, voucherCode, "Địa chỉ nhận hàng không hợp lệ.");
            } catch (SQLException e) {
                throw new ServletException("Lỗi đặt hàng COD", e);
            }
            return;
        }
        resp.sendRedirect(req.getContextPath() + "/checkout");
    }

    private void renderCheckout(HttpServletRequest req, HttpServletResponse resp,
            int userId, String voucherCode, String orderError)
            throws ServletException, IOException {
        try {
            List<CartItem> items = cartDAO.getCartByUserId(userId);
            if (items.isEmpty()) {
                req.getSession().setAttribute("flashError", "Giỏ hàng đang trống, không thể thanh toán.");
                resp.sendRedirect(req.getContextPath() + "/cart");
                return;
            }
            List<Address> addresses = addressDAO.getAddressesByUserId(userId);
            BigDecimal totalAmount = BigDecimal.ZERO;
            for (CartItem item : items) {
                totalAmount = totalAmount.add(item.getSubtotal());
            }
            BigDecimal shippingFee = OrderDAO.calcShippingFee(totalAmount);
            BigDecimal discountAmount = BigDecimal.ZERO;

            if (voucherCode != null && !voucherCode.isBlank()) {
                VoucherDAO.VoucherCheckResult vr = voucherDAO.validateVoucher(voucherCode, userId, totalAmount);
                if (vr.isValid()) {
                    discountAmount = vr.getDiscountAmount();
                    req.setAttribute("appliedVoucher", vr.getVoucher());
                    req.setAttribute("voucherSuccess", "Áp dụng mã " + vr.getVoucher().getCode() + " thành công.");
                } else {
                    req.setAttribute("voucherError", vr.getError());
                }
            }
            req.setAttribute("cartItems", items);
            req.setAttribute("addresses", addresses);
            req.setAttribute("voucherCode", voucherCode == null ? "" : voucherCode.trim().toUpperCase());
            req.setAttribute("totalAmount", totalAmount);
            req.setAttribute("shippingFee", shippingFee);
            req.setAttribute("discountAmount", discountAmount);
            req.setAttribute("finalAmount", totalAmount.subtract(discountAmount).add(shippingFee));
            req.setAttribute("error", orderError);
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải trang thanh toán", e);
        }
    }
}
