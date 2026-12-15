package controller;

import dal.AddressDAO;
import filter.AuthFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.List;
import java.util.regex.Pattern;
import model.Address;
import sercurity.SessionUser;

@WebServlet(name = "AddressController", urlPatterns = {"/addresses"})
public class AddressController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{9,15}$");
    private final AddressDAO addressDAO = new AddressDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUser user = currentUser(request, response);
        if (user == null) return;

        String editId = request.getParameter("edit");
        if (editId != null) {
            try {
                Address editing = addressDAO.findByIdAndUserId(
                        Integer.parseInt(editId), Math.toIntExact(user.getId()));
                if (editing == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("editingAddress", editing);
            } catch (NumberFormatException ex) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }
        }

        List<Address> addresses = addressDAO.findAllByUserId(Math.toIntExact(user.getId()));
        request.setAttribute("addresses", addresses);
        HttpSession session = request.getSession(false);
        if (session != null) {
            request.setAttribute("success", session.getAttribute("addressSuccess"));
            request.setAttribute("error", session.getAttribute("addressError"));
            session.removeAttribute("addressSuccess");
            session.removeAttribute("addressError");
        }
        request.getRequestDispatcher("address-book.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        SessionUser user = currentUser(request, response);
        if (user == null) return;

        int userId = Math.toIntExact(user.getId());
        String action = request.getParameter("action");
        try {
            if ("add".equals(action) || "update".equals(action)) {
                Address address = readAndValidate(request);
                if (address == null) {
                    redirectWithError(request, response, "Vui lòng kiểm tra lại các trường thông tin.");
                    return;
                }
                boolean makeDefault = "on".equals(request.getParameter("isDefault"));
                if ("add".equals(action)) {
                    addressDAO.insert(address, userId, makeDefault);
                    redirectWithSuccess(request, response, "Đã thêm địa chỉ mới.");
                } else {
                    int id = parsePositiveId(request.getParameter("addressId"));
                    address.setAddressId(id);
                    if (addressDAO.update(address, userId, makeDefault)) {
                        redirectWithSuccess(request, response, "Đã cập nhật địa chỉ.");
                    } else {
                        redirectWithError(request, response, "Không tìm thấy địa chỉ cần cập nhật.");
                    }
                }
            } else if ("delete".equals(action)) {
                int id = parsePositiveId(request.getParameter("addressId"));
                if (addressDAO.delete(id, userId)) redirectWithSuccess(request, response, "Đã xóa địa chỉ.");
                else redirectWithError(request, response, "Không tìm thấy địa chỉ cần xóa.");
            } else if ("default".equals(action)) {
                int id = parsePositiveId(request.getParameter("addressId"));
                if (addressDAO.setDefault(id, userId)) redirectWithSuccess(request, response, "Đã đặt địa chỉ mặc định.");
                else redirectWithError(request, response, "Không tìm thấy địa chỉ cần đặt mặc định.");
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            }
        } catch (IllegalArgumentException ex) {
            redirectWithError(request, response, "Dữ liệu không hợp lệ.");
        } catch (RuntimeException ex) {
            getServletContext().log("Lỗi xử lý sổ địa chỉ", ex);
            redirectWithError(request, response, "Có lỗi xảy ra khi lưu địa chỉ. Vui lòng thử lại.");
        }
    }

    private Address readAndValidate(HttpServletRequest req) {
        String receiver = clean(req.getParameter("receiverName"));
        String phone = clean(req.getParameter("phone"));
        String province = clean(req.getParameter("province"));
        String district = clean(req.getParameter("district"));
        String ward = clean(req.getParameter("ward"));
        String detail = clean(req.getParameter("detailAddress"));

        if (receiver.isEmpty() || receiver.length() > 100
                || !PHONE.matcher(phone).matches()
                || province.isEmpty() || province.length() > 100
                || district.length() > 100
                || ward.isEmpty() || ward.length() > 100
                || detail.isEmpty() || detail.length() > 255) return null;

        Address a = new Address();
        a.setReceiverName(receiver);
        a.setPhone(phone);
        a.setProvince(province);
        a.setDistrict(district);
        a.setWard(ward);
        a.setDetailAddress(detail);
        return a;
    }

    private String clean(String value) { return value == null ? "" : value.trim(); }

    private int parsePositiveId(String value) {
        int id = Integer.parseInt(value);
        if (id <= 0) throw new IllegalArgumentException();
        return id;
    }

    private SessionUser currentUser(HttpServletRequest req, HttpServletResponse res) throws IOException {
        HttpSession session = req.getSession(false);
        SessionUser user = session == null ? null
                : (SessionUser) session.getAttribute(AuthFilter.SESSION_USER);
        if (user == null) {
            res.sendRedirect(req.getContextPath() + "/login");
            return null;
        }
        return user;
    }

    private void redirectWithSuccess(HttpServletRequest req, HttpServletResponse res, String message)
            throws IOException {
        req.getSession().setAttribute("addressSuccess", message);
        res.sendRedirect(req.getContextPath() + "/addresses");
    }

    private void redirectWithError(HttpServletRequest req, HttpServletResponse res, String message)
            throws IOException {
        req.getSession().setAttribute("addressError", message);
        res.sendRedirect(req.getContextPath() + "/addresses");
    }
}
