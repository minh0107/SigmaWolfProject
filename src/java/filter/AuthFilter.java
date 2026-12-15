/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package filter;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import sercurity.SessionUser;
import util.RequestUtil;
import exception.BusinessException;
/**
 *
 * @author Vu Duc Hai
 */
public class AuthFilter implements Filter{
    public static final String SESSION_USER = "currentUser";
    public static final String REDIRECT_AFTER_LOGIN = "redirectAfterLogin";

    private ServletContext ctx;

    private final List<String> publicPaths = Arrays.asList(
            "/login","/register","/home", "/logout", "/css/", "/js/", "/assets/", "/favicon.ico");

    
    private final Map<String, Set<String>> roleRules = new LinkedHashMap<String, Set<String>>();

    @Override
    public void init(FilterConfig cfg) {
        ctx = cfg.getServletContext();
        roleRules.put("/admin/",   roles("ADMIN"));
        roleRules.put("/user/", roles("ADMIN", "CUSTOMER"));
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = RequestUtil.path(request);
        if (isPublic(path)) {
            chain.doFilter(req, res);
            return;
        }

        HttpSession session = request.getSession(false);
        SessionUser user = session == null ? null
                : (SessionUser) session.getAttribute(SESSION_USER);

        // 1. Not login 
        if (user == null) {
            if (RequestUtil.isAcceptRequest(request)) {
                throw new BusinessException("Chưa đăng nhập", 401);
            }
            if ("GET".equals(request.getMethod())) {
                String qs = request.getQueryString();
                request.getSession(true).setAttribute(REDIRECT_AFTER_LOGIN,
                        path + (qs != null ? "?" + qs : ""));
            }
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        // 2. Not Authentication
        Set<String> required = requiredRoles(path);
        if (required != null && !user.hasAnyRole(required)) {
            ctx.log("Từ chối truy cập: user=" + user.getUsername() + " path=" + path);
            throw new BusinessException("Bạn không có quyền truy cập", 403);
        }

        // 3. Validation session, block return page after log out
        response.setHeader("Cache-Control", "no-store, no-cache, must-revalidate");
        response.setHeader("Pragma", "no-cache");
        chain.doFilter(req, res);
    }

    private boolean isPublic(String path) {
        for (String p : publicPaths) {
            if (p.equals("/") ? path.equals("/")
                    : p.endsWith("/") ? path.startsWith(p) : path.equals(p)) return true;
        }
        return false;
    }

    private Set<String> requiredRoles(String path) {
        for (Map.Entry<String, Set<String>> e : roleRules.entrySet()) {
            if (path.startsWith(e.getKey())) return e.getValue();
        }
        return null;
    }

    private Set<String> roles(String... r) { return new HashSet<String>(Arrays.asList(r)); }

    @Override public void destroy() {}
}