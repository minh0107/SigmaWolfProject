
package controller;

import dal.ProductDAO;
import dao.AddressDAO;
import dao.OrderDAO;
import dao.VoucherDAO;

import model.Product;
import model.Address;
import model.Voucher;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Date: 15/12/2026
 * Author: MinhTQ
 * Description: Xu ly mua ngay va checkout COD rieng
 */
public class BuyNowController extends HttpServlet {

    private ProductDAO productDAO;
    private AddressDAO addressDAO;
    private OrderDAO orderDAO;
    private VoucherDAO voucherDAO;

    @Override
    public void init() {
        productDAO = new ProductDAO();
        addressDAO = new AddressDAO();
        orderDAO = new OrderDAO();
        voucherDAO = new VoucherDAO();
    }

    // Tiep nhan Mua ngay va hien thi Checkout
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if (path == null || !"/checkout".equals(path)) {
            response.sendError(
                HttpServletResponse.SC_NOT_FOUND
            );
            return;
        }

        HttpSession session = request.getSession(false);

        if (session == null ||
            session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/products"
            );
            return;
        }

        Integer userId = (Integer) session.getAttribute("userId");

        showCheckoutPage(
            request,
            response,
            userId,
            getSessionProductId(session),
            getSessionQuantity(session),
            null,
            null
        );
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession();

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            session.setAttribute(
                "flashError",
                "Vui lòng đăng nhập để mua hàng."
            );

            response.sendRedirect(
                request.getContextPath() + "/products"
            );
            return;
        }

        String path = request.getPathInfo();

        // 1. Yeu cau Mua ngay tu trang chi tiet
        if (path == null || "/".equals(path)) {
            handleBuyNow(request, response, session);
            return;
        }

        // 2. Xu ly Checkout
        if ("/checkout".equals(path)) {
            handleCheckoutPost(request, response, userId, session);
            return;
        }

        response.sendError(
            HttpServletResponse.SC_NOT_FOUND
        );
    }

    private void handleBuyNow(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpSession session)
            throws ServletException, IOException {

        try {

            int productId = Integer.parseInt(
                request.getParameter("productId")
            );

            int quantity = Integer.parseInt(
                request.getParameter("quantity")
            );

            if (productId <= 0 || quantity <= 0) {
                throw new IllegalArgumentException();
            }

            Product product =
                productDAO.getProductDetailById(productId);

            if (product == null || !product.isStatus()) {
                session.setAttribute(
                    "flashError",
                    "Sản phẩm không tồn tại hoặc đã ngừng kinh doanh."
                );

                response.sendRedirect(
                    request.getContextPath() + "/products"
                );
                return;
            }

            if (product.getStockQuantity() < quantity) {
                session.setAttribute(
                    "flashError",
                    "Số lượng vượt quá tồn kho."
                );

                response.sendRedirect(
                    request.getContextPath()
                    + "/products/detail?id=" + productId
                );
                return;
            }

            // Luu thong tin mua ngay
            session.setAttribute("buyNowProductId", productId);
            session.setAttribute("buyNowQuantity", quantity);
            session.setAttribute("checkoutMode", "BUY_NOW");

            // Xoa voucher cu neu bat dau lan mua moi
            session.removeAttribute("buyNowVoucherCode");

            response.sendRedirect(
                request.getContextPath()
                + "/buy-now/checkout"
            );

        } catch (NumberFormatException |
                 IllegalArgumentException e) {

            session.setAttribute(
                "flashError",
                "Thông tin sản phẩm không hợp lệ."
            );

            response.sendRedirect(
                request.getContextPath() + "/products"
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Không thể kiểm tra sản phẩm.", e
            );
        }
    }

    private void handleCheckoutPost(
            HttpServletRequest request,
            HttpServletResponse response,
            int userId,
            HttpSession session)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        int productId = getSessionProductId(session);
        int quantity = getSessionQuantity(session);

        String voucherCode =
            request.getParameter("voucherCode");

        if ("applyVoucher".equals(action)) {

            session.setAttribute(
                "buyNowVoucherCode",
                voucherCode == null ? "" : voucherCode.trim()
            );

            showCheckoutPage(
                request,
                response,
                userId,
                productId,
                quantity,
                voucherCode,
                null
            );

            return;
        }

        if ("placeOrder".equals(action)) {

            String addressParam =
                request.getParameter("addressId");

            if (addressParam == null ||
                addressParam.trim().isEmpty()) {

                showCheckoutPage(
                    request, response, userId,
                    productId, quantity,
                    voucherCode,
                    "Vui lòng chọn địa chỉ nhận hàng."
                );

                return;
            }

            try {

                int addressId =
                    Integer.parseInt(addressParam);

                StringBuilder errOut = new StringBuilder();

                int orderId =
                    orderDAO.placeSingleProductOrderCOD(
                        userId,
                        addressId,
                        productId,
                        quantity,
                        voucherCode,
                        errOut
                    );

                if (orderId == -1) {

                    showCheckoutPage(
                        request,
                        response,
                        userId,
                        productId,
                        quantity,
                        voucherCode,
                        errOut.toString()
                    );

                    return;
                }

                // Xoa thong tin mua ngay sau khi dat hang
                session.removeAttribute("buyNowProductId");
                session.removeAttribute("buyNowQuantity");
                session.removeAttribute("buyNowVoucherCode");
                session.removeAttribute("checkoutMode");

                // Khong thay doi cartCount
                session.setAttribute(
                    "flashSuccess",
                    "Đặt hàng thành công! Mã đơn hàng: #" + orderId
                );

                response.sendRedirect(
                    request.getContextPath()
                    + "/orders?action=detail&id=" + orderId
                );

            } catch (NumberFormatException e) {

                showCheckoutPage(
                    request,
                    response,
                    userId,
                    productId,
                    quantity,
                    voucherCode,
                    "Địa chỉ nhận hàng không hợp lệ."
                );

            } catch (SQLException e) {

                throw new ServletException(
                    "Không thể tạo đơn hàng COD.", e
                );
            }

            return;
        }

        response.sendRedirect(
            request.getContextPath() + "/buy-now/checkout"
        );
    }

    private void showCheckoutPage(
            HttpServletRequest request,
            HttpServletResponse response,
            int userId,
            int productId,
            int quantity,
            String voucherCode,
            String orderError)
            throws ServletException, IOException {

        try {

            Product product =
                productDAO.getProductDetailById(productId);

            if (product == null || !product.isStatus()) {
                response.sendRedirect(
                    request.getContextPath() + "/products"
                );
                return;
            }

            if (quantity <= 0 ||
                product.getStockQuantity() < quantity) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/products/detail?id=" + productId
                );
                return;
            }

            List<Address> addresses =
                addressDAO.getAddressesByUserId(userId);

            double totalAmount =
                product.getPrice().doubleValue() * quantity;

            double shippingFee =
                orderDAO.calcShippingFee(totalAmount);

            double discountAmount = 0;

            Voucher appliedVoucher = null;

            if (voucherCode != null &&
                !voucherCode.trim().isEmpty()) {

                StringBuilder errVoucher =
                    new StringBuilder();

                appliedVoucher =
                    voucherDAO.getAndCheckVoucher(
                        voucherCode.trim(),
                        userId,
                        totalAmount,
                        errVoucher
                    );

                if (appliedVoucher != null) {

                    discountAmount =
                        voucherDAO.calculateDiscount(
                            appliedVoucher,
                            totalAmount
                        );

                    request.setAttribute(
                        "voucherSuccess",
                        "Áp dụng mã giảm giá thành công."
                    );

                } else {

                    request.setAttribute(
                        "voucherError",
                        errVoucher.toString()
                    );
                }
            }

            double finalAmount =
                totalAmount - discountAmount + shippingFee;

            request.setAttribute("product", product);
            request.setAttribute("quantity", quantity);

            request.setAttribute("addresses", addresses);

            request.setAttribute("voucherCode",
                voucherCode == null ? "" : voucherCode.trim());

            request.setAttribute("appliedVoucher", appliedVoucher);

            request.setAttribute("totalAmount", totalAmount);
            request.setAttribute("shippingFee", shippingFee);
            request.setAttribute("discountAmount", discountAmount);
            request.setAttribute("finalAmount", finalAmount);

            request.setAttribute("error", orderError);

            request.getRequestDispatcher(
                "/buy-now-checkout.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                "Không thể tải Checkout mua ngay.", e
            );
        }
    }

    private int getSessionProductId(HttpSession session) {
        Object value = session.getAttribute("buyNowProductId");
        return value instanceof Integer ? (Integer) value : -1;
    }

    private int getSessionQuantity(HttpSession session) {
        Object value = session.getAttribute("buyNowQuantity");
        return value instanceof Integer ? (Integer) value : 0;
    }

    @Override
    public String getServletInfo() {
        return "SigmaWolf Buy Now Controller";
    }
}
