package controller;

import dao.UserDAO;
import filter.AuthFilter;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.HashMap;
import java.util.Map;
import model.User;
import sercurity.SessionUser;
import util.PasswordUtil;
import util.Validator;

@WebServlet("/change-password")
public class ChangePasswordController extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private final UserDAO userDao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if (currentUser(request) == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        request.getRequestDispatcher("/change-password.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");

        SessionUser sessionUser = currentUser(request);
        if (sessionUser == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        if (currentPassword == null || currentPassword.isEmpty()) {
            fail(request, response, "Vui lòng nhập mật khẩu hiện tại.");
            return;
        }

        Map<String, String> errors = new HashMap<>();
        Validator.password(errors, "newPassword", newPassword);
        if (!errors.isEmpty()) {
            fail(request, response, errors.get("newPassword"));
            return;
        }

        if (confirmPassword == null || !newPassword.equals(confirmPassword)) {
            fail(request, response, "Mật khẩu xác nhận không khớp.");
            return;
        }

        try {
            long userId = sessionUser.getId();
            String storedHash = userDao.findPasswordHashById(userId);

            if (storedHash == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }

            if (!PasswordUtil.verify(currentPassword, storedHash)) {
                fail(request, response, "Mật khẩu hiện tại không chính xác.");
                return;
            }

            if (PasswordUtil.verify(newPassword, storedHash)) {
                fail(request, response, "Mật khẩu mới phải khác mật khẩu hiện tại.");
                return;
            }

            String newHash = PasswordUtil.hash(newPassword);
            int updated = userDao.updatePasswordHash(userId, newHash);

            if (updated != 1) {
                fail(request, response, "Không thể cập nhật mật khẩu. Vui lòng thử lại.");
                return;
            }

            response.sendRedirect(request.getContextPath() + "/change-password?changed=1");
        } catch (GeneralSecurityException | RuntimeException e) {
            getServletContext().log("Lỗi khi đổi mật khẩu", e);
            fail(request, response, "Có lỗi xảy ra khi đổi mật khẩu. Vui lòng thử lại.");
        }
    }

    private SessionUser currentUser(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        return session == null
                ? null
                : (SessionUser) session.getAttribute(AuthFilter.SESSION_USER);
    }

    private void fail(HttpServletRequest request, HttpServletResponse response, String message)
            throws ServletException, IOException {
        request.setAttribute("error", message);
        request.getRequestDispatcher("/change-password.jsp").forward(request, response);
    }
}
