<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đổi mật khẩu | SigmaWolf</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap" rel="stylesheet">
    <style>
        * { box-sizing: border-box; }
        body {
            margin: 0; min-height: 100vh; display: grid; place-items: center;
            padding: 24px; background: #f4f6fb; color: #202536;
            font-family: Inter, Arial, sans-serif;
        }
        .card {
            width: min(100%, 470px); background: #fff; padding: 34px;
            border: 1px solid #e9edf4; border-radius: 16px;
            box-shadow: 0 10px 35px rgba(35,49,80,.07);
        }
        h1 { margin: 0 0 8px; font-size: 25px; }
        .sub { margin: 0 0 25px; color: #778198; font-size: 13px; line-height: 1.6; }
        label { display: block; margin: 17px 0 8px; font-size: 13px; font-weight: 600; }
        input {
            width: 100%; padding: 12px 13px; border: 1px solid #dce2ed;
            border-radius: 9px; font: inherit; font-size: 14px; outline: none;
        }
        input:focus { border-color: #315ee7; box-shadow: 0 0 0 3px rgba(49,94,231,.1); }
        button {
            width: 100%; margin-top: 24px; padding: 13px; border: 0;
            border-radius: 9px; background: #315ee7; color: white;
            font-size: 14px; font-weight: 700; cursor: pointer;
        }
        button:hover { background: #244dcc; }
        .message { padding: 11px 13px; border-radius: 8px; font-size: 13px; line-height: 1.5; }
        .error { color: #a52834; background: #fff0f1; }
        .success { color: #167344; background: #eaf8f0; }
        .back { display: inline-block; margin-top: 20px; color: #315ee7; font-size: 13px; text-decoration: none; }
        .hint { margin: 12px 0 0; color: #8992a5; font-size: 11px; line-height: 1.6; }
    </style>
</head>
<body>
    <main class="card">
        <h1>Đổi mật khẩu</h1>
        <p class="sub">Nhập mật khẩu hiện tại, sau đó tạo mật khẩu mới cho tài khoản SigmaWolf.</p>

        <c:if test="${not empty error}">
            <div class="message error" role="alert"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${param.changed eq '1'}">
            <div class="message success" role="status">Đổi mật khẩu thành công.</div>
        </c:if>

        <form action="${pageContext.request.contextPath}/change-password" method="post">
            <label for="currentPassword">Mật khẩu hiện tại</label>
            <input type="password" id="currentPassword" name="currentPassword"
                   autocomplete="current-password" maxlength="128" required>

            <label for="newPassword">Mật khẩu mới</label>
            <input type="password" id="newPassword" name="newPassword"
                   autocomplete="new-password" minlength="8" maxlength="128" required>

            <label for="confirmPassword">Xác nhận mật khẩu mới</label>
            <input type="password" id="confirmPassword" name="confirmPassword"
                   autocomplete="new-password" minlength="8" maxlength="128" required>

            <p class="hint">Mật khẩu mới phải từ 8–128 ký tự, có ít nhất một chữ cái và một chữ số.</p>
            <button type="submit">Cập nhật mật khẩu</button>
        </form>

        <a class="back" href="${pageContext.request.contextPath}/profile">← Quay lại hồ sơ</a>
    </main>
</body>
</html>
