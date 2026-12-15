/**
 * Date:2026/12/13
 * Description: Public/customer voucher promotion listing (/vouchers)
 */
package controller;

import dao.VoucherDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import model.Voucher;

public class VoucherController extends HttpServlet {

    private final VoucherDAO voucherDAO = new VoucherDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        try {
            List<Voucher> vouchers = voucherDAO.getActivePublicVouchers();
            req.setAttribute("vouchers", vouchers);

            HttpSession session = req.getSession(false);
            if (session != null && session.getAttribute("userId") instanceof Integer) {
                int userId = (Integer) session.getAttribute("userId");
                Set<Integer> availableIds = new HashSet<>();
                for (Voucher v : voucherDAO.getAvailableVouchersForUser(userId)) {
                    availableIds.add(v.getVoucherId());
                }
                req.setAttribute("availableVoucherIds", availableIds);
            }
            req.getRequestDispatcher("/vouchers.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách khuyến mãi", e);
        }
    }
}
