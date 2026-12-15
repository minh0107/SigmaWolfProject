package controller;

import dao.UserDAO;
import filter.AuthFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import model.User;
import sercurity.SessionUser;
import util.Validator;

@WebServlet(name = "ProfileController", urlPatterns = {"/profile"})
public class ProfileController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO userDao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        SessionUser current = currentUser(request);
        if (current == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        try {
            User profile = userDao.findById(Math.toIntExact(current.getId()));
            if (profile == null || !profile.isStatus()) {
                HttpSession session = request.getSession(false);
                if (session != null) session.invalidate();
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            request.setAttribute("profile", profile);
            request.setAttribute("updated", "1".equals(request.getParameter("updated")));
            request.getRequestDispatcher("/profile.jsp").forward(request, response);
        } catch (RuntimeException ex) {
            getServletContext().log("Không thể tải hồ sơ người dùng", ex);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Không thể tải thông tin hồ sơ. Vui lòng thử lại sau.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        SessionUser current = currentUser(request);
        if (current == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        final int userId;
        try {
            userId = Math.toIntExact(current.getId());
        } catch (ArithmeticException ex) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        User profile = userDao.findById(userId);
        if (profile == null || !profile.isStatus()) {
            HttpSession session = request.getSession(false);
            if (session != null) session.invalidate();
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String fullName = Validator.clean(request.getParameter("fullName"));
        String email = Validator.normalizeEmail(request.getParameter("email"));
        String phone = Validator.clean(request.getParameter("phone"));
        if (phone.isEmpty()) phone = null;

        Map<String, String> errors = new HashMap<>();
        Validator.fullName(errors, "fullName", fullName);
        Validator.email(errors, "email", email);
        Validator.phone(errors, "phone", phone == null ? "" : phone, false);

        // Giữ lại role, status và created_at từ DB khi forward lại form có lỗi.
        profile.setFullName(fullName);
        profile.setEmail(email);
        profile.setPhone(phone);

        if (!errors.containsKey("email") && userDao.existsByEmail(email, userId)) {
            errors.put("email", "Email này đã được sử dụng bởi tài khoản khác.");
        }
        if (!errors.isEmpty()) {
            request.setAttribute("profile", profile);
            request.setAttribute("errors", errors);
            request.getRequestDispatcher("/profile.jsp").forward(request, response);
            return;
        }

        try {
            if (!userDao.updateProfile(userId, fullName, email, phone)) {
                request.setAttribute("profile", profile);
                request.setAttribute("error", "Không tìm thấy tài khoản hoặc thông tin chưa được cập nhật.");
                request.getRequestDispatcher("/profile.jsp").forward(request, response);
                return;
            }

            // SessionUser immutable: thay bằng instance mới để đồng bộ email đăng nhập.
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.setAttribute(AuthFilter.SESSION_USER,
                        new SessionUser(current.getId(), email, current.getRoles()));
            }
            response.sendRedirect(request.getContextPath() + "/profile?updated=1");
        } catch (RuntimeException ex) {
            getServletContext().log("Lỗi cập nhật hồ sơ người dùng id=" + userId, ex);
            request.setAttribute("profile", profile);
            request.setAttribute("error", "Đã xảy ra lỗi khi cập nhật hồ sơ. Vui lòng thử lại.");
            request.getRequestDispatcher("/profile.jsp").forward(request, response);
        }
    }

    private SessionUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session == null) return null;
        Object value = session.getAttribute(AuthFilter.SESSION_USER);
        return value instanceof SessionUser ? (SessionUser) value : null;
    }
}
