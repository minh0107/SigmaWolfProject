<%--
    Document   : register
    Description: Trang đăng ký, dùng chung giao diện với login.jsp
    Dữ liệu từ RegisterController: errors (Map lỗi theo trường), form (giá trị đã nhập). Escape bằng c:out.
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Đăng ký tài khoản</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/login.css">
        <style>
            /* Điều chỉnh riêng cho form đăng ký có nhiều trường hơn form đăng nhập. */
            .register-card {
                padding-top: 28px;
                padding-bottom: 28px;
            }

            .register-card h2 {
                margin-top: 24px;
            }

            .register-card form label {
                display: block;
                margin-bottom: 8px;
            }

            .register-card form .field {
                margin-bottom: 16px;
            }

            .register-card .field {
                position: relative;
            }

            .register-card .field input {
                width: 100%;
                box-sizing: border-box;
            }

            .register-card .icon.eye {
                cursor: pointer;
                flex: 0 0 auto;
            }

            .register-card .btn-primary {
                margin-top: 8px;
            }

            .register-card .signup {
                margin-top: 20px;
            }

            .field-error {
                margin: -10px 0 12px 2px;
                color: #b3261e;
                font-size: 13px;
            }

            .field-error[hidden] {
                display: none;
            }

            @media (max-height: 850px) {
                .register-card {
                    padding-top: 20px;
                    padding-bottom: 20px;
                }

                .register-card h2 {
                    margin-top: 16px;
                }

                .register-card form .field {
                    margin-bottom: 11px;
                }

                .field-error {
                    margin-top: -6px;
                }
            }
        </style>
    </head>
    <body>
        <!-- Bộ icon dùng chung với trang đăng nhập -->
        <svg xmlns="http://www.w3.org/2000/svg" style="display:none">
            <symbol id="i-badge" viewBox="0 0 24 24"><circle cx="12" cy="9" r="6"/><circle cx="12" cy="9" r="2"/><path d="M8.5 14l-1.5 7 5-3 5 3-1.5-7"/></symbol>
            <symbol id="i-truck" viewBox="0 0 24 24"><path d="M2 6h12v10H2zM14 10h4.5l3.5 3.5V16h-8"/><circle cx="6.5" cy="17" r="2"/><circle cx="17.5" cy="17" r="2"/></symbol>
            <symbol id="i-refresh" viewBox="0 0 24 24"><path d="M20 11a8 8 0 0 0-14.5-4.5L4 9M4 4v5h5M4 13a8 8 0 0 0 14.500 4.500L20 15M20 20v-5h-5"/></symbol>
            <symbol id="i-user" viewBox="0 0 24 24"><circle cx="12" cy="8" r="4"/><path d="M4 21a8 8 0 0 1 16 0"/></symbol>
            <symbol id="i-mail" viewBox="0 0 24 24"><rect x="3" y="5" width="18" height="14" rx="1.5"/><path d="M3.5 6.5L12 13l8.5-6.5"/></symbol>
            <symbol id="i-phone" viewBox="0 0 24 24"><path d="M5 3h4l2 5-3 2a12 12 0 0 0 6 6l2-3 5 2v4a2 2 0 0 1-2 2A16 16 0 0 1 3 5a2 2 0 0 1 2-2z"/></symbol>
            <symbol id="i-lock" viewBox="0 0 24 24"><rect x="5" y="10" width="14" height="11" rx="2"/><path d="M8 10V7a4 4 0 0 1 8 0v3"/></symbol>
            <symbol id="i-eye-off" viewBox="0 0 24 24"><path d="M2 12s3.5-6 10-6 10 6 10 6-3.5 6-10 6S2 12 2 12z"/><circle cx="12" cy="12" r="3"/><path d="M4 4l16 16"/></symbol>
        </svg>

        <main class="page">
            <!-- CỘT TRÁI: GIỮ NGUYÊN PHẦN GIỚI THIỆU TỪ LOGIN -->
            <section class="intro">
                <div class="brand">
                    <img src="${pageContext.request.contextPath}/assets/logo.png" alt="SigmaWolf">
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

            <!-- CỘT PHẢI: FORM ĐĂNG KÝ -->
            <section class="card register-card">
                <nav class="tabs">
                    <a href="${pageContext.request.contextPath}/login" class="tab">Đăng nhập</a>
                    <a href="${pageContext.request.contextPath}/register" class="tab active" aria-current="page">Đăng ký</a>
                </nav>

                <h2>Tạo tài khoản SigmaWolf</h2>
                <p class="card-sub">Đăng ký để bắt đầu trải nghiệm mua sắm cùng SigmaWolf.</p>

                <form id="registerForm" action="${pageContext.request.contextPath}/register" method="POST">
                    <label for="fullName">Họ và Tên <em>*</em></label>
                    <div class="field">
                        <svg class="icon"><use href="#i-user"/></svg>
                        <input type="text" id="fullName" name="fullName" value="<c:out value='${form.fullName}'/>"
                               placeholder="Nhập họ và tên" autocomplete="name"
                               maxlength="100" required autofocus>
                    </div>
                    <c:if test="${not empty errors.fullName}"><div class="field-error" role="alert"><c:out value="${errors.fullName}"/></div></c:if>

                    <label for="email">Email <em>*</em></label>
                    <div class="field">
                        <svg class="icon"><use href="#i-mail"/></svg>
                        <input type="email" id="email" name="email" value="<c:out value='${form.email}'/>"
                               placeholder="example@email.com" autocomplete="email"
                               maxlength="255" required>
                    </div>
                    <c:if test="${not empty errors.email}"><div class="field-error" role="alert"><c:out value="${errors.email}"/></div></c:if>

                    <label for="phone">Số điện thoại <em>*</em></label>
                    <div class="field">
                        <svg class="icon"><use href="#i-phone"/></svg>
                        <input type="tel" id="phone" name="phone" value="<c:out value='${form.phone}'/>"
                               placeholder="0901234567" autocomplete="tel" inputmode="tel"
                               pattern="(\+84|0)[0-9]{9}" title="Ví dụ: 0901234567 hoặc +84901234567"
                               maxlength="15" required>
                    </div>
                    <c:if test="${not empty errors.phone}"><div class="field-error" role="alert"><c:out value="${errors.phone}"/></div></c:if>

                    <label for="password">Mật khẩu <em>*</em></label>
                    <div class="field">
                        <svg class="icon"><use href="#i-lock"/></svg>
                        <input type="password" id="password" name="password"
                               placeholder="Ít nhất 8 ký tự, có chữ và số" autocomplete="new-password"
                               minlength="8" maxlength="128" required>
                        <svg class="icon eye" data-target="password" role="button" tabindex="0"
                             aria-label="Hiện/ẩn mật khẩu"><use href="#i-eye-off"/></svg>
                    </div>
                    <c:if test="${not empty errors.password}"><div class="field-error" role="alert"><c:out value="${errors.password}"/></div></c:if>

                    <label for="confirmPassword">Xác nhận mật khẩu <em>*</em></label>
                    <div class="field">
                        <svg class="icon"><use href="#i-lock"/></svg>
                        <input type="password" id="confirmPassword" name="confirmPassword"
                               placeholder="Nhập lại mật khẩu" autocomplete="new-password"
                               maxlength="128" required>
                        <svg class="icon eye" data-target="confirmPassword" role="button" tabindex="0"
                             aria-label="Hiện/ẩn xác nhận mật khẩu"><use href="#i-eye-off"/></svg>
                    </div>
                    <c:if test="${not empty errors.confirmPassword}"><div class="field-error" role="alert"><c:out value="${errors.confirmPassword}"/></div></c:if>

                    <button type="submit" class="btn-primary">Đăng ký</button>
                </form>

                <p class="signup">Đã có tài khoản? <a href="${pageContext.request.contextPath}/login">Đăng nhập ngay</a></p>
            </section>
        </main>

        <script>
            (function () {
                // Bật/tắt hiển thị mật khẩu cho từng trường.
                document.querySelectorAll('.register-card .icon.eye').forEach(function (eye) {
                    function toggle() {
                        var input = document.getElementById(eye.getAttribute('data-target'));
                        input.type = input.type === 'password' ? 'text' : 'password';
                    }

                    eye.addEventListener('click', toggle);
                    eye.addEventListener('keydown', function (event) {
                        if (event.key === 'Enter' || event.key === ' ') {
                            event.preventDefault();
                            toggle();
                        }
                    });
                });

                // Kiểm tra nhanh ở trình duyệt; server vẫn kiểm tra lại toàn bộ.
                document.getElementById('registerForm').addEventListener('submit', function (event) {
                    var password = document.getElementById('password');
                    var confirmPassword = document.getElementById('confirmPassword');

                    if (password.value !== confirmPassword.value) {
                        event.preventDefault();
                        confirmPassword.setCustomValidity('Mật khẩu xác nhận không khớp.');
                        confirmPassword.reportValidity();
                        confirmPassword.addEventListener('input', function () {
                            confirmPassword.setCustomValidity('');
                        }, { once: true });
                    }
                });
            })();
        </script>
    </body>
</html>
