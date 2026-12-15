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
import java.sql.SQLException;
import java.util.List;
import model.Address;
import model.CartItem;
import model.Voucher;

public class CheckoutController extends HttpServlet {

    private final CartDAO cartDAO = new CartDAO();
    private final AddressDAO addressDAO = new AddressDAO();
    private final VoucherDAO voucherDAO = new VoucherDAO();
    private final OrderDAO orderDAO = new OrderDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        Integer userId = (Integer) req.getSession().getAttribute("userId");
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }
        showCheckoutPage(req, resp, userId, null, null);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession();
        Integer userId = (Integer) session.getAttribute("userId");
        if (userId == null) {
            resp.sendRedirect(req.getContextPath() + "/cart");
            return;
        }

        String action = req.getParameter("action");
        String voucherCode = req.getParameter("voucherCode");

        if ("applyVoucher".equals(action)) {
            showCheckoutPage(req, resp, userId, voucherCode, null);
            return;
        }

        if ("placeOrder".equals(action)) {
            String addrParam = req.getParameter("addressId");
            if (addrParam == null || addrParam.isEmpty()) {
                showCheckoutPage(req, resp, userId, voucherCode, "Vui lòng chọn địa chỉ nhận hàng.");
                return;
            }
            try {
                int addressId = Integer.parseInt(addrParam);
                StringBuilder errOut = new StringBuilder();
                int orderId = orderDAO.placeOrderCOD(userId, addressId, voucherCode, errOut);

                if (orderId == -1) {
                    showCheckoutPage(req, resp, userId, voucherCode, errOut.toString());
                    return;
                }

                session.setAttribute("cartCount", 0);
                session.setAttribute("flashSuccess", "Đặt hàng Ship COD thành công! Mã đơn hàng: #" + orderId);
                resp.sendRedirect(req.getContextPath() + "/orders?action=detail&id=" + orderId);
            } catch (NumberFormatException e) {
                showCheckoutPage(req, resp, userId, voucherCode, "Địa chỉ không hợp lệ.");
            } catch (SQLException e) {
                throw new ServletException("Lỗi đặt hàng COD", e);
            }
            return;
        }

        resp.sendRedirect(req.getContextPath() + "/checkout");
    }

    private void showCheckoutPage(HttpServletRequest req, HttpServletResponse resp,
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
            List<Voucher> availableVouchers = voucherDAO.getAvailableVouchersForUser(userId);
            double totalAmount = 0;
            for (CartItem item : items) {
                totalAmount += item.getSubtotal();
            }
            double shippingFee = orderDAO.calcShippingFee(totalAmount);
            double discountAmount = 0;

            if (voucherCode != null && !voucherCode.trim().isEmpty()) {
                StringBuilder errVoucher = new StringBuilder();
                Voucher v = voucherDAO.getAndCheckVoucher(voucherCode, userId, totalAmount, errVoucher);
                if (v != null) {
                    discountAmount = voucherDAO.calculateDiscount(v, totalAmount);
                    req.setAttribute("appliedVoucher", v);
                    req.setAttribute("voucherSuccess", "Áp dụng mã " + v.getCode() + " thành công.");
                } else {
                    req.setAttribute("voucherError", errVoucher.toString());
                }
            }

            double finalAmount = totalAmount - discountAmount + shippingFee;

            req.setAttribute("cartItems", items);
            req.setAttribute("addresses", addresses);
            req.setAttribute("availableVouchers", availableVouchers);
            req.setAttribute("voucherCode", voucherCode == null ? "" : voucherCode.trim().toUpperCase());
            req.setAttribute("totalAmount", totalAmount);
            req.setAttribute("shippingFee", shippingFee);
            req.setAttribute("discountAmount", discountAmount);
            req.setAttribute("finalAmount", finalAmount);
            req.setAttribute("error", orderError);
            req.getRequestDispatcher("/checkout.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải trang thanh toán", e);
        }
    }
}
