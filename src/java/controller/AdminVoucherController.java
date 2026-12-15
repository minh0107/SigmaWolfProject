/**
 * Date:2026/12/13
 * Description: Servlet handling admin voucher CRUD (/admin/vouchers)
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
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import model.Voucher;

public class AdminVoucherController extends HttpServlet {

    private final VoucherDAO voucherDAO = new VoucherDAO();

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
        String statusFilter = req.getParameter("status");
        if (statusFilter == null || statusFilter.isBlank()) {
            statusFilter = "ALL";
        }
        String action = req.getParameter("action");
        try {
            if ("edit".equals(action)) {
                try {
                    int id = Integer.parseInt(req.getParameter("id"));
                    Voucher editVoucher = voucherDAO.getVoucherById(id);
                    if (editVoucher == null) {
                        req.getSession().setAttribute("flashError", "Không tìm thấy voucher #" + id + ".");
                    } else {
                        req.setAttribute("editVoucher", editVoucher);
                    }
                } catch (NumberFormatException e) {
                    req.getSession().setAttribute("flashError", "Mã voucher không hợp lệ.");
                }
            }
            List<Voucher> vouchers = voucherDAO.getAllVouchers(keyword, statusFilter);
            req.setAttribute("vouchers", vouchers);
            req.setAttribute("keyword", keyword == null ? "" : keyword.trim());
            req.setAttribute("currentStatus", statusFilter.toUpperCase());
            req.getRequestDispatcher("/admin/vouchers.jsp").forward(req, resp);
        } catch (SQLException e) {
            throw new ServletException("Lỗi tải danh sách voucher (Admin)", e);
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
            if ("create".equals(action) || "update".equals(action)) {
                boolean isUpdate = "update".equals(action);
                Voucher v = new Voucher();
                if (isUpdate) {
                    v.setVoucherId(Integer.parseInt(req.getParameter("voucherId")));
                }
                String validationError = parseAndValidateVoucher(req, v, isUpdate);
                if (validationError != null) {
                    req.setAttribute("error", validationError);
                    req.setAttribute(isUpdate ? "editVoucher" : "formVoucher", v);
                    req.setAttribute("vouchers", voucherDAO.getAllVouchers(null, "ALL"));
                    req.setAttribute("currentStatus", "ALL");
                    req.getRequestDispatcher("/admin/vouchers.jsp").forward(req, resp);
                    return;
                }
                if (isUpdate) {
                    boolean updated = voucherDAO.updateVoucher(v);
                    session.setAttribute(updated ? "flashSuccess" : "flashError",
                            updated ? "Đã cập nhật voucher " + v.getCode() + "." : "Không tìm thấy voucher để cập nhật.");
                } else {
                    voucherDAO.createVoucher(v);
                    session.setAttribute("flashSuccess", "Đã tạo voucher " + v.getCode() + " thành công.");
                }
            } else if ("toggleStatus".equals(action)) {
                int voucherId = Integer.parseInt(req.getParameter("voucherId"));
                boolean ok = voucherDAO.toggleStatus(voucherId);
                session.setAttribute(ok ? "flashSuccess" : "flashError",
                        ok ? "Đã đổi trạng thái voucher #" + voucherId + "." : "Không tìm thấy voucher.");
            } else if ("delete".equals(action)) {
                int voucherId = Integer.parseInt(req.getParameter("voucherId"));
                String err = voucherDAO.deleteVoucher(voucherId);
                session.setAttribute(err != null ? "flashError" : "flashSuccess",
                        err != null ? err : "Đã xóa voucher #" + voucherId + ".");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("flashError", "Dữ liệu số không hợp lệ.");
        } catch (SQLException e) {
            throw new ServletException("Lỗi xử lý voucher (Admin)", e);
        }
        resp.sendRedirect(req.getContextPath() + "/admin/vouchers");
    }

    private String parseAndValidateVoucher(HttpServletRequest req, Voucher v, boolean isUpdate) throws SQLException {
        String code = req.getParameter("code");
        String description = req.getParameter("description");
        String discountType = req.getParameter("discountType");
        String discountValRaw = req.getParameter("discountValue");
        String minOrderRaw = req.getParameter("minOrderValue");
        String maxDiscountRaw = req.getParameter("maxDiscount");
        String quantityRaw = req.getParameter("quantity");
        String startRaw = req.getParameter("startDate");
        String endRaw = req.getParameter("endDate");
        boolean status = "on".equalsIgnoreCase(req.getParameter("status")) || "true".equalsIgnoreCase(req.getParameter("status"));

        v.setCode(code == null ? "" : code.trim().toUpperCase());
        v.setDescription(description == null ? "" : description.trim());
        v.setDiscountType(discountType == null ? "FIXED" : discountType.trim().toUpperCase());
        v.setStatus(status);

        if (v.getCode().isEmpty() || !v.getCode().matches("[A-Z0-9_-]{3,30}")) {
            return "Mã voucher phải dài 3-30 ký tự, chỉ gồm chữ cái, số, '-' hoặc '_'.";
        }
        if (v.getDescription().isEmpty()) {
            return "Vui lòng nhập mô tả chương trình giảm giá.";
        }
        if (!"PERCENT".equals(v.getDiscountType()) && !"FIXED".equals(v.getDiscountType())) {
            return "Loại giảm giá không hợp lệ.";
        }

        try {
            v.setDiscountValue(Double.parseDouble(discountValRaw.trim()));
        } catch (Exception e) {
            return "Giá trị giảm không hợp lệ.";
        }
        if (v.getDiscountValue() <= 0) {
            return "Giá trị giảm phải lớn hơn 0.";
        }
        if ("PERCENT".equals(v.getDiscountType()) && v.getDiscountValue() > 100) {
            return "Giảm giá theo phần trăm không được vượt quá 100%.";
        }

        try {
            v.setMinOrderValue(minOrderRaw == null || minOrderRaw.isBlank()
                    ? 0 : Double.parseDouble(minOrderRaw.trim()));
        } catch (Exception e) {
            return "Giá trị đơn tối thiểu không hợp lệ.";
        }
        if (v.getMinOrderValue() < 0) {
            return "Giá trị đơn tối thiểu không được âm.";
        }

        if (maxDiscountRaw != null && !maxDiscountRaw.isBlank() && "PERCENT".equals(v.getDiscountType())) {
            try {
                v.setMaxDiscount(Double.parseDouble(maxDiscountRaw.trim()));
            } catch (Exception e) {
                return "Giảm tối đa không hợp lệ.";
            }
            if (v.getMaxDiscount() <= 0) {
                return "Mức giảm tối đa phải lớn hơn 0.";
            }
        } else {
            v.setMaxDiscount(0);
        }

        try {
            v.setQuantity(Integer.parseInt(quantityRaw.trim()));
        } catch (Exception e) {
            return "Số lượng lượt dùng không hợp lệ.";
        }
        if (v.getQuantity() < 0) {
            return "Số lượng lượt dùng không được âm.";
        }

        Timestamp startTs = parseDateTime(startRaw);
        Timestamp endTs = parseDateTime(endRaw);
        v.setStartDate(startTs);
        v.setEndDate(endTs);
        if (startTs == null || endTs == null) {
            return "Vui lòng chọn đầy đủ ngày bắt đầu và ngày kết thúc.";
        }
        if (!endTs.after(startTs)) {
            return "Ngày kết thúc phải sau ngày bắt đầu.";
        }

        Integer excludeId = isUpdate ? v.getVoucherId() : null;
        if (voucherDAO.existsByCode(v.getCode(), excludeId)) {
            return "Mã voucher '" + v.getCode() + "' đã tồn tại.";
        }
        return null;
    }

    private Timestamp parseDateTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            LocalDateTime ldt = LocalDateTime.parse(raw.trim());
            return Timestamp.valueOf(ldt);
        } catch (DateTimeParseException e) {
            return null;
        }
    }
}
