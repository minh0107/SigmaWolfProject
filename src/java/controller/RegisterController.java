package controller;

import dao.UserDAO;
import exception.DataAccessException;
import filter.AuthFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import model.User;

import util.PasswordUtil;
import util.Validator;

/**
 * Đăng ký tài khoản khách hàng (role CUSTOMER).
 *
 * @author Vu Duc Hai
 */
public class RegisterController extends HttpServlet {

    private static final long serialVersionUID = 1L;

    // Đặt false nếu muốn số điện thoại là tùy chọn
    private static final boolean PHONE_REQUIRED = true;

    private static final String MSG_EMAIL_TAKEN = "Email này đã được đăng ký";
    private static final String MSG_PHONE_TAKEN = "Số điện thoại này đã được đăng ký";

    private final UserDAO userDao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }
        request.getRequestDispatcher("/register.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        if (isLoggedIn(request)) {
            response.sendRedirect(request.getContextPath() + "/");
            return;
        }

        String fullName = Validator.clean(request.getParameter("fullName")).replaceAll("\\s+", " ");
        String email = Validator.normalizeEmail(request.getParameter("email"));
        String phone = normalizePhone(request.getParameter("phone"));
        String password = request.getParameter("password");          // không trim
        String confirm = request.getParameter("confirmPassword");

        Map<String, String> errors = new LinkedHashMap<>();
        Validator.fullName(errors, "fullName", fullName);
        Validator.email(errors, "email", email);
        Validator.phone(errors, "phone", phone, PHONE_REQUIRED);
        Validator.password(errors, "password", password);
        if (!errors.containsKey("password") && !password.equals(confirm)) {
            errors.put("confirmPassword", "Mật khẩu xác nhận không khớp");
        }

        // Kiểm tra trùng sớm để báo được nhiều lỗi cùng lúc (DB vẫn là chốt chặn cuối)
        if (!errors.containsKey("email") && userDao.existsByEmail(email)) {
            errors.put("email", MSG_EMAIL_TAKEN);
        }
        if (!errors.containsKey("phone") && !phone.isEmpty() && userDao.existsByPhone(phone)) {
            errors.put("phone", MSG_PHONE_TAKEN);
        }

        if (!errors.isEmpty()) {
            fail(request, response, errors.containsKey("email") || errors.containsKey("phone")
                    ? 409 : 400, errors, fullName, email, phone);
            return;
        }

        User u = new User();
        u.setFullName(fullName);
        u.setEmail(email);
        u.setPhone(phone.isEmpty() ? null : phone);
        try {
            u.setPassword(PasswordUtil.hash(password));
        } catch (GeneralSecurityException e) {
            throw new ServletException("Không thể mã hóa mật khẩu", e);
        }

        try {
            userDao.insert(u); // role CUSTOMER, status 1 do DAO đặt, không nhận từ client
        } catch (DataAccessException e) {
            if (e.isDuplicateKey()) { // trùng do bấm gửi 2 lần / đăng ký đồng thời
                if (userDao.existsByEmail(email)) {
                    errors.put("email", MSG_EMAIL_TAKEN);
                } else {
                    errors.put("phone", MSG_PHONE_TAKEN);
                }
                fail(request, response, 409, errors, fullName, email, phone);
                return;
            }
            throw e;
        }

        response.sendRedirect(request.getContextPath() + "/login?registered=1");
    }

    /** Bỏ khoảng trắng, dấu chấm, gạch; đổi +84xxxxxxxxx thành 0xxxxxxxxx để lưu thống nhất. */
    private static String normalizePhone(String raw) {
        String p = Validator.clean(raw).replaceAll("[\\s.\\-()]", "");
        return p.startsWith("+84") ? "0" + p.substring(3) : p;
    }

    private void fail(HttpServletRequest req, HttpServletResponse res, int status,
            Map<String, String> errors, String fullName, String email, String phone)
            throws ServletException, IOException {
        Map<String, String> form = new HashMap<>(); // không bao giờ điền lại mật khẩu
        form.put("fullName", fullName);
        form.put("email", email);
        form.put("phone", phone);

        // Giá trị thô: register.jsp escape bằng <c:out>
        req.setAttribute("errors", errors);
        req.setAttribute("form", form);
        res.setStatus(status);
        req.getRequestDispatcher("/register.jsp").forward(req, res);
    }

    private boolean isLoggedIn(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s != null && s.getAttribute(AuthFilter.SESSION_USER) != null;
    }

    @Override
    public String getServletInfo() {
        return "Register controller";
    }
}