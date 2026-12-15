    package controller;

    import dao.UserDAO;
    import filter.AuthFilter;
    import jakarta.servlet.ServletException;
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
    import java.util.concurrent.ConcurrentHashMap;
    import model.User;
    import sercurity.SessionUser;
    import util.PasswordUtil;
    import util.Validator;

    /**
     * Đăng nhập bằng email hoặc số điện thoại.
     *
     * @author Vu Duc Hai
     */
    public class LoginController extends HttpServlet {

        private static final long serialVersionUID = 1L;

        // Trang đích sau khi đăng nhập (sửa theo project của bạn)
        private static final String ADMIN_HOME = "/admin/dashboard";
        private static final String CUSTOMER_HOME = "/";

        private static final int SESSION_DEFAULT_SEC = 30 * 60;            // 30 phút
        private static final int SESSION_REMEMBER_SEC = 7 * 24 * 60 * 60;  // 7 ngày

        // Giới hạn đăng nhập sai: 5 lần / 5 phút theo (IP + tài khoản)
        private static final int MAX_FAILS = 5;
        private static final long LOCK_MS = 5 * 60 * 1000L;
        private static final Map<String, long[]> FAILS = new ConcurrentHashMap<>(); // {số lần, thời điểm sai gần nhất}

        private static final String MSG_BAD_CREDENTIALS = "Email/số điện thoại hoặc mật khẩu không đúng";

        // Hash giả để thời gian phản hồi không lộ việc tài khoản có tồn tại hay không
        private static final String DUMMY_HASH;

        static {
            try {
                DUMMY_HASH = PasswordUtil.hash("timing-dummy-password");
            } catch (GeneralSecurityException e) {
                throw new ExceptionInInitializerError(e);
            }
        }

        private final UserDAO userDao = new UserDAO();

        @Override
        protected void doGet(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            SessionUser current = currentUser(request);
            if (current != null) {
                response.sendRedirect(request.getContextPath() + homeFor(current));
                return;
            }
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }

        @Override
        protected void doPost(HttpServletRequest request, HttpServletResponse response)
                throws ServletException, IOException {
            request.setCharacterEncoding("UTF-8");

            String raw = request.getParameter("account");
            String account = raw != null && raw.contains("@")
                    ? Validator.normalizeEmail(raw) : Validator.clean(raw);
            String password = request.getParameter("password"); // không trim
            boolean remember = request.getParameter("remember") != null;

            String key = request.getRemoteAddr() + "|" + account.toLowerCase();

            if (isLocked(key)) {
                fail(request, response, 429,
                        "Bạn đã nhập sai quá nhiều lần. Vui lòng thử lại sau 5 phút.", account);
                return;
            }

            if (account.isEmpty() || password == null || password.isEmpty()) {
                fail(request, response, 400,
                        "Vui lòng nhập email/số điện thoại và mật khẩu", account);
                return;
            }

            // Sai định dạng thì khỏi truy vấn DB, vẫn trả thông báo chung
            if (password.length() > Validator.PASSWORD_MAX || !validAccountFormat(account)) {
                recordFail(key);
                fail(request, response, 401, MSG_BAD_CREDENTIALS, account);
                return;
            }

            List<User> candidates = userDao.findByAccount(account);
            User matched = null;
            if (candidates.isEmpty()) {
                safeVerify(password, DUMMY_HASH);
            }
            for (User u : candidates) {
                if (safeVerify(password, u.getPassword())) {
                    matched = u;
                    break;
                }
            }

            if (matched == null) {
                recordFail(key);
                fail(request, response, 401, MSG_BAD_CREDENTIALS, account);
                return;
            }

            // Chỉ báo "bị khóa" sau khi đã đúng mật khẩu, tránh lộ tài khoản tồn tại
            if (!matched.isStatus()) {
                fail(request, response, 403, "Tài khoản của bạn đã bị khóa", account);
                return;
            }

            FAILS.remove(key);

            // Lấy URL cần quay lại (do AuthFilter lưu), rồi hủy session cũ để chống session fixation
            HttpSession old = request.getSession(false);
            String redirectAfter = old == null ? null
                    : (String) old.getAttribute(AuthFilter.REDIRECT_AFTER_LOGIN);
            if (old != null) {
                old.invalidate();
            }

            HttpSession session = request.getSession(true);
            session.setAttribute(AuthFilter.SESSION_USER, new SessionUser(
                    Long.valueOf(matched.getUserId()),
                    matched.getEmail(),
                    Collections.singleton(matched.getRole())));
            session.setMaxInactiveInterval(remember ? SESSION_REMEMBER_SEC : SESSION_DEFAULT_SEC);

            String target = isSafeRedirect(redirectAfter)
                    ? redirectAfter : homeFor(currentUser(request));
            response.sendRedirect(request.getContextPath() + target);
        }

        // ----------------------------------------------------------------- helpers

        private void fail(HttpServletRequest req, HttpServletResponse res, int status,
                String message, String account) throws ServletException, IOException {
            req.setAttribute("error", message);
            req.setAttribute("account", account);
            res.setStatus(status);
            req.getRequestDispatcher("/login.jsp").forward(req, res);
        }

        private SessionUser currentUser(HttpServletRequest req) {
            HttpSession s = req.getSession(false);
            return s == null ? null : (SessionUser) s.getAttribute(AuthFilter.SESSION_USER);
        }

        private String homeFor(SessionUser u) {
            return u != null && u.hasAnyRole(Collections.singleton("ADMIN")) ? ADMIN_HOME : CUSTOMER_HOME;
        }

        private boolean validAccountFormat(String account) {
            Map<String, String> errors = new HashMap<>();
            if (account.contains("@")) {
                Validator.email(errors, "account", account);
            } else {
                Validator.phone(errors, "account", account, true);
            }
            return errors.isEmpty();
        }

        private boolean safeVerify(String password, String stored) {
            try {
                return stored != null && PasswordUtil.verify(password, stored);
            } catch (GeneralSecurityException | RuntimeException e) {
                getServletContext().log("Hash mật khẩu không hợp lệ hoặc lỗi xác thực", e);
                return false;
            }
        }

        /** Chỉ cho redirect về đường dẫn nội bộ, chặn open redirect. */
        private boolean isSafeRedirect(String p) {
            return p != null
                    && p.startsWith("/")
                    && !p.startsWith("//")
                    && !p.contains("\\")
                    && !p.contains("\r") && !p.contains("\n")
                    && !p.equals("/login");
        }

        private boolean isLocked(String key) {
            long[] f = FAILS.get(key);
            if (f == null) {
                return false;
            }
            if (System.currentTimeMillis() - f[1] > LOCK_MS) {
                FAILS.remove(key);
                return false;
            }
            return f[0] >= MAX_FAILS;
        }

        private void recordFail(String key) {
            long now = System.currentTimeMillis();
            if (FAILS.size() > 10_000) { // dọn các mục đã hết hạn, tránh phình bộ nhớ
                FAILS.entrySet().removeIf(e -> now - e.getValue()[1] > LOCK_MS);
            }
            FAILS.merge(key, new long[]{1, now}, (o, n) -> new long[]{o[0] + 1, now});
        }

        @Override
        public String getServletInfo() {
            return "Login controller";
        }
    }