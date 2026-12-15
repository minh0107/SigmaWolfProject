<%-- 
    Document   : login
    Created on : Dec 15, 2026, 5:18:36 AM
    Author     : Vu Duc Hai
--%>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <title>Đăng nhập hệ thống</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
        <style>
            .alert-error {
                margin: 0 0 16px;
                padding: 10px 14px;
                border-radius: 8px;
                background: #fdecea;
                color: #b3261e;
                border: 1px solid #f5c2be;
                font-size: 14px;
            }
            .icon.eye { cursor: pointer; }
        </style>
    </head>
    <body>
        <!-- Bộ icon dùng chung -->
        <svg xmlns="http://www.w3.org/2000/svg" style="display:none">
    <symbol id="i-badge" viewBox="0 0 24 24"><circle cx="12" cy="9" r="6"/><circle cx="12" cy="9" r="2"/><path d="M8.5 14l-1.5 7 5-3 5 3-1.5-7"/></symbol>
    <symbol id="i-truck" viewBox="0 0 24 24"><path d="M2 6h12v10H2zM14 10h4.5l3.5 3.5V16h-8"/><circle cx="6.5" cy="17" r="2"/><circle cx="17.5" cy="17" r="2"/></symbol>
    <symbol id="i-refresh" viewBox="0 0 24 24"><path d="M20 11a8 8 0 0 0-14.5-4.5L4 9M4 4v5h5M4 13a8 8 0 0 0 14.500 4.500L20 15M20 20v-5h-5"/></symbol>
    <symbol id="i-mail" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="14" rx="1.500"/><path d="M3.500 6.500L12 13l8.500-6.500"/></symbol>
    <symbol id="i-lock" viewBox="0 0 24 24"><rect x="5" y="10" width="14" height="11" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></symbol>
    <symbol id="i-eye-off" viewBox="0 0 24 24"><path d="M2 12s3.500-6 10-6 10 6 10 6-3.500 6-10 6S2 12 2 12z"/><circle cx="12" cy="12" r="3"/><path d="M4 4l16 16"/></symbol>
    </svg>

    <main class="page">

        <!-- CỘT TRÁI: GIỚI THIỆU -->
        <section class="intro">
            <div class="brand">
                <img src="${pageContext.request.contextPath}/assets/logo.png" alt="">
                <span>SigmaWolf</span>
            </div>
            <p class="brand-sub">SMARTPHONE STORE</p>
            <div class="brand-line"></div>

            <h1>Cửa hàng <span>smartphone</span><br>chính hãng</h1>
            <p class="intro-text">Khám phá và sở hữu những mẫu điện thoại<br>mới nhất từ các thương hiệu hàng đầu.</p>

            <ul class="features">
                <li>
                    <span class="feature-icon"><svg class="icon"><use href="#i-badge"/></svg></span>
                    <div><strong>100% chính hãng</strong><small>Bảo hành đầy đủ</small></div>
                </li>
                <li>
                    <span class="feature-icon"><svg class="icon"><use href="#i-truck"/></svg></span>
                    <div><strong>Giao hàng nhanh</strong><small>Toàn quốc</small></div>
                </li>
                <li>
                    <span class="feature-icon"><svg class="icon"><use href="#i-refresh"/></svg></span>
                    <div><strong>Đổi trả dễ dàng</strong><small>Trong 7 ngày</small></div>
                </li>
            </ul>

            <img class="phone" src="${pageContext.request.contextPath}/assets/phone.png" alt="Điện thoại thông minh màu xanh">
        </section>

        <!-- CỘT PHẢI: FORM ĐĂNG NHẬP -->
        <section class="card">
            <nav class="tabs">
                <a href="${pageContext.request.contextPath}/login" class="tab active" aria-current="page">Đăng nhập</a>
                <a href="${pageContext.request.contextPath}/register" class="tab">Đăng ký</a>
            </nav>

            <h2>Đăng nhập vào SigmaWolf</h2>
            <p class="card-sub">Quản lý đơn hàng, theo dõi mua sắm và nhận ưu đãi riêng.</p>

            <c:if test="${not empty error}">
                <div class="alert-error" role="alert"><c:out value="${error}"/></div>
            </c:if>

            <form action="${pageContext.request.contextPath}/login" method="POST">
                <label for="account">Tên tài khoản <em>*</em></label>
                <div class="field">
                    <svg class="icon"><use href="#i-mail"/></svg>
                    <input type="text" id="account" name="account" value="<c:out value='${account}'/>"
                           placeholder="Nhập tên tài khoản" autocomplete="username" maxlength="255" required autofocus>
                </div>

                <label for="password">Mật khẩu <em>*</em></label>
                <div class="field">
                    <svg class="icon"><use href="#i-lock"/></svg>
                    <input type="password" id="password" name="password" placeholder="Nhập mật khẩu"
                           autocomplete="current-password" maxlength="128" required>
                    <svg class="icon eye" id="togglePassword" role="button" tabindex="0"
                         aria-label="Hiện/ẩn mật khẩu"><use href="#i-eye-off"/></svg>
                </div>

                <div class="options">
                    <label class="remember"><input type="checkbox" name="remember" checked> Ghi nhớ đăng nhập</label>
<!--                    <a href="#">Quên mật khẩu?</a>-->
                </div>

                <button type="submit" class="btn-primary">Đăng nhập</button>
            </form>

                    <p class="signup">Chưa có tài khoản? <a href="${pageContext.request.contextPath}/register">Đăng ký ngay</a></p>
        </section>

    </main>

    <script>
        (function () {
            var input = document.getElementById('password');
            var eye = document.getElementById('togglePassword');
            function toggle() {
                input.type = input.type === 'password' ? 'text' : 'password';
            }
            eye.addEventListener('click', toggle);
            eye.addEventListener('keydown', function (e) {
                if (e.key === 'Enter' || e.key === ' ') {
                    e.preventDefault();
                    toggle();
                }
            });
        })();
    </script>
</body>
</html>
