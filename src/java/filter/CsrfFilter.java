///*
// * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
// * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
// */
//package filter;
//
//import exception.BusinessException;
//import jakarta.servlet.Filter;
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.FilterConfig;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.ServletRequest;
//import jakarta.servlet.ServletResponse;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpSession;
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import java.security.MessageDigest;
//import java.security.SecureRandom;
//import java.util.Base64;
//
///**
// *
// * @author Vu Duc Hai
// */
//public class CsrfFilter implements Filter {
//    @Override public void init(FilterConfig cfg) {}
//    
//    @Override
//    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
//            throws IOException, ServletException {
//        HttpServletRequest request = (HttpServletRequest) req;
//        HttpSession session = request.getSession(false);
//
//        if (session == null || session.getAttribute(AuthFilter.SESSION_USER) == null) {
//            chain.doFilter(req, res);
//            return;
//        }
//
//        String token = (String) session.getAttribute("csrfToken");
//        if (token == null) {
//            byte[] b = new byte[32];
//            new SecureRandom().nextBytes(b);
//            token = Base64.getUrlEncoder().withoutPadding().encodeToString(b);
//            session.setAttribute("csrfToken", token);
//        }
//
//        String m = request.getMethod();
//        boolean safe = "GET".equals(m) || "HEAD".equals(m) || "OPTIONS".equals(m);
//        if (!safe) {
//            String sent = request.getHeader("X-CSRF-Token");
//            if (sent == null) sent = request.getParameter("_csrf");
//            if (sent == null || !MessageDigest.isEqual(
//                    token.getBytes(StandardCharsets.UTF_8), sent.getBytes(StandardCharsets.UTF_8))) {
//                throw new BusinessException("CSRF token không hợp lệ", 403);
//            }
//        }
//        chain.doFilter(req, res);
//    }
//
//    @Override public void destroy() {}
//}
