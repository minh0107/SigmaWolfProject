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
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import model.User;
import sercurity.SessionUser;
import util.PasswordUtil;
import util.Validator;

@WebServlet("/admin/users")
public class AdminUserController extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private final UserDAO dao = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        if (!requireAdmin(req, resp)) return;

        String keyword = Validator.clean(req.getParameter("q"));
        req.setAttribute("keyword", keyword);
        req.setAttribute("users", dao.adminSearch(keyword));

        String editId = req.getParameter("edit");
        if (editId != null) {
            try {
                User editing = dao.adminFindById(Integer.parseInt(editId));
                if (editing != null) req.setAttribute("editingUser", editing);
                else req.setAttribute("error", "Không tìm thấy người dùng.");
            } catch (NumberFormatException ex) {
                req.setAttribute("error", "ID người dùng không hợp lệ.");
            }
        }
        req.getRequestDispatcher("/admin/admin-users.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        if (!requireAdmin(req, resp)) return;

        SessionUser current = currentUser(req);
        String action = Validator.clean(req.getParameter("action"));

        try {
            switch (action) {
                case "create":
                    create(req);
                    break;
                case "update":
                    update(req);
                    break;
                case "softDelete":
                    changeStatus(req, current, false);
                    break;
                case "restore":
                    changeStatus(req, current, true);
                    break;
                default:
                    throw new IllegalArgumentException("Thao tác không hợp lệ.");
            }
            resp.sendRedirect(req.getContextPath() + "/admin/users?success=1");
        } catch (IllegalArgumentException ex) {
            req.setAttribute("error", ex.getMessage());
            showAgain(req, resp);
        } catch (GeneralSecurityException ex) {
            throw new ServletException("Không thể mã hóa mật khẩu.", ex);
        } catch (RuntimeException ex) {
            getServletContext().log("Admin user CRUD failed", ex);
            req.setAttribute("error", "Không thể thực hiện thao tác. Hãy kiểm tra dữ liệu và thử lại.");
            showAgain(req, resp);
        }
    }

    private void create(HttpServletRequest req) throws GeneralSecurityException {
        String name = Validator.clean(req.getParameter("fullName"));
        String email = Validator.normalizeEmail(req.getParameter("email"));
        String phone = Validator.clean(req.getParameter("phone"));
        String password = req.getParameter("password");

        validateUser(name, email, phone);
        Map<String, String> errors = new HashMap<>();
        Validator.password(errors, "password", password);
        if (!errors.isEmpty()) throw new IllegalArgumentException(errors.get("password"));

        if (dao.existsByEmail(email)) throw new IllegalArgumentException("Email đã được sử dụng.");
        if (!phone.isEmpty() && dao.existsByPhone(phone)) {
            throw new IllegalArgumentException("Số điện thoại đã được sử dụng.");
        }

        String role = validRole(req.getParameter("role"));
        User u = new User();
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone.isEmpty() ? null : phone);
        u.setPassword(PasswordUtil.hash(password));
        u.setRole(role);
        u.setStatus(true);
        dao.adminInsert(u);
    }

    private void update(HttpServletRequest req) {
        int id = parseId(req.getParameter("userId"));
        String name = Validator.clean(req.getParameter("fullName"));
        String email = Validator.normalizeEmail(req.getParameter("email"));
        String phone = Validator.clean(req.getParameter("phone"));
        String role = validRole(req.getParameter("role"));

        validateUser(name, email, phone);
        if (dao.adminEmailUsedByOther(id, email)) {
            throw new IllegalArgumentException("Email đã được tài khoản khác sử dụng.");
        }
        if (!phone.isEmpty() && dao.adminPhoneUsedByOther(id, phone)) {
            throw new IllegalArgumentException("Số điện thoại đã được tài khoản khác sử dụng.");
        }
        if (dao.adminFindById(id) == null) throw new IllegalArgumentException("Người dùng không tồn tại.");

        User u = new User();
        u.setUserId(id);
        u.setFullName(name);
        u.setEmail(email);
        u.setPhone(phone.isEmpty() ? null : phone);
        u.setRole(role);
        dao.adminUpdate(u);
    }

    private void changeStatus(HttpServletRequest req, SessionUser current, boolean active) {
        int id = parseId(req.getParameter("userId"));
        if (current.getId() != null && current.getId().longValue() == id && !active) {
            throw new IllegalArgumentException("Bạn không thể tự khóa tài khoản đang đăng nhập.");
        }
        if (dao.adminFindById(id) == null) throw new IllegalArgumentException("Người dùng không tồn tại.");
        dao.adminSetStatus(id, active);
    }

    private void validateUser(String name, String email, String phone) {
        Map<String, String> errors = new HashMap<>();
        Validator.fullName(errors, "fullName", name);
        Validator.email(errors, "email", email);
        if (!phone.isEmpty()) Validator.phone(errors, "phone", phone, false);
        if (!errors.isEmpty()) throw new IllegalArgumentException(errors.values().iterator().next());
    }

    private String validRole(String raw) {
        String role = Validator.clean(raw).toUpperCase();
        if (!"CUSTOMER".equals(role) && !"ADMIN".equals(role)) {
            throw new IllegalArgumentException("Vai trò không hợp lệ.");
        }
        return role;
    }

    private int parseId(String raw) {
        try {
            int id = Integer.parseInt(raw);
            if (id <= 0) throw new NumberFormatException();
            return id;
        } catch (Exception ex) {
            throw new IllegalArgumentException("ID người dùng không hợp lệ.");
        }
    }

    private void showAgain(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String keyword = Validator.clean(req.getParameter("q"));
        req.setAttribute("keyword", keyword);
        req.setAttribute("users", dao.adminSearch(keyword));
        String editId = req.getParameter("userId");
        if (editId != null) {
            try {
                req.setAttribute("editingUser", dao.adminFindById(Integer.parseInt(editId)));
            } catch (NumberFormatException ignored) {}
        }
        req.getRequestDispatcher("/admin/admin-users.jsp").forward(req, resp);
    }

    private boolean requireAdmin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        SessionUser u = currentUser(req);
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return false;
        }
        if (!u.hasAnyRole(Collections.singleton("ADMIN"))) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "Chỉ ADMIN mới được truy cập.");
            return false;
        }
        return true;
    }

    private SessionUser currentUser(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (SessionUser) s.getAttribute(AuthFilter.SESSION_USER);
    }
}
