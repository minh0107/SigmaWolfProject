<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="vi">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <title>Hồ sơ cá nhân | SigmaWolf</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
        <style>
            *{
                box-sizing:border-box
            }
            body{
                margin:0;
                min-height:100vh;
                background:#f4f6fb;
                color:#202536;
                font-family:Inter,sans-serif
            }
            .wrap{
                width:min(1050px,calc(100% - 32px));
                margin:0 auto;
                padding:34px 0 55px
            }
            .top{
                display:flex;
                justify-content:space-between;
                align-items:center;
                margin-bottom:30px
            }
            .brand{
                color:#202536;
                text-decoration:none;
                font-size:22px;
                font-weight:800
            }
            .back{
                color:#64708a;
                text-decoration:none;
                font-size:13px;
                font-weight:600
            }
            h1{
                margin:0 0 8px;
                font-size:30px;
                letter-spacing:-.7px
            }
            .sub{
                color:#7b8498;
                font-size:14px;
                margin:0 0 24px
            }
            .layout{
                display:grid;
                grid-template-columns:280px minmax(0,1fr);
                gap:22px;
                align-items:start
            }
            .panel{
                background:white;
                border:1px solid #e9edf4;
                border-radius:16px;
                box-shadow:0 10px 35px rgba(35,49,80,.06)
            }
            .summary{
                text-align:center;
                padding:27px 20px
            }
            .avatar{
                width:82px;
                height:82px;
                margin:0 auto 14px;
                display:grid;
                place-items:center;
                border-radius:50%;
                background:#eaf0ff;
                color:#315ee7;
                font-size:28px;
                font-weight:800
            }
            .summary h2{
                font-size:17px;
                margin:0 0 6px;
                overflow-wrap:anywhere
            }
            .summary p{
                color:#7b8498;
                font-size:12px;
                margin:0 0 14px;
                overflow-wrap:anywhere
            }
            .role{
                display:inline-block;
                padding:6px 12px;
                border-radius:20px;
                background:#edf2ff;
                color:#315ee7;
                font-size:11px;
                font-weight:700
            }
            .side-links{
                border-top:1px solid #edf0f5;
                padding:10px;
                display:grid;
                gap:3px
            }
            .side-links a{
                padding:11px 12px;
                border-radius:8px;
                color:#59647a;
                text-decoration:none;
                font-size:13px;
                font-weight:600
            }
            .side-links a.active{
                background:#f0f4ff;
                color:#315ee7
            }
            .content{
                padding:27px 30px
            }
            .content h2{
                margin:0 0 7px;
                font-size:19px
            }
            .hint{
                color:#8992a5;
                font-size:12px;
                margin:0 0 22px
            }
            .notice{
                padding:12px 14px;
                border-radius:9px;
                margin-bottom:17px;
                font-size:13px;
                line-height:1.5
            }
            .success{
                color:#176b42;
                background:#eaf8f0
            }
            .error{
                color:#a12c36;
                background:#fff0f1
            }
            .grid{
                display:grid;
                grid-template-columns:1fr 1fr;
                gap:18px 20px
            }
            label{
                display:block;
                margin-bottom:7px;
                color:#667189;
                font-size:12px;
                font-weight:650
            }
            input{
                width:100%;
                height:44px;
                padding:0 12px;
                border:1px solid #dfe4ee;
                border-radius:8px;
                outline:none;
                color:#293247;
                font:14px Inter,sans-serif
            }
            input:focus{
                border-color:#5578ed;
                box-shadow:0 0 0 3px rgba(49,94,231,.1)
            }
            input[readonly]{
                background:#f6f7fa;
                color:#8a93a5
            }
            .field-error{
                display:block;
                color:#c43b45;
                font-size:11px;
                margin-top:6px
            }
            .actions{
                display:flex;
                justify-content:flex-end;
                margin-top:24px
            }
            button{
                border:0;
                border-radius:8px;
                background:#315ee7;
                color:#fff;
                padding:12px 22px;
                font:600 13px Inter,sans-serif;
                cursor:pointer
            }
            button:hover{
                background:#244bc4
            }
            .readonly-note{
                margin-top:19px;
                color:#8992a5;
                font-size:11px;
                line-height:1.6
            }
            @media(max-width:720px){
                .layout{
                    grid-template-columns:1fr
                }
                .content{
                    padding:23px 19px
                }
            }
            @media(max-width:480px){
                .wrap{
                    padding-top:20px
                }
                .top{
                    margin-bottom:24px
                }
                h1{
                    font-size:25px
                }
                .grid{
                    grid-template-columns:1fr
                }
                .brand{
                    font-size:19px
                }
            }

            .btn {
                display: inline-block;
                padding: 10px 20px;
                background-color: #176b42;
                color: white;
                text-decoration: none;
                border-radius: 5px;
                cursor: pointer;
            }
        </style>
    </head>
    <body>
        <main class="wrap">
            <header class="top">
                <a class="brand" href="${pageContext.request.contextPath}/">SigmaWolf</a>
                <a class="back" href="${pageContext.request.contextPath}/">← Quay lại cửa hàng</a>
            </header>
            <h1>Hồ sơ cá nhân</h1>
            <p class="sub">Xem và cập nhật thông tin tài khoản SigmaWolf của bạn.</p>

            <div class="layout">
                <aside class="panel">
                    <div class="summary">
                        <div class="avatar"><c:out value="${empty profile.fullName ? 'U' : profile.fullName.substring(0,1)}"/></div>
                        <h2><c:out value="${profile.fullName}"/></h2>
                        <p><c:out value="${profile.email}"/></p>
                        <span class="role"><c:out value="${profile.role}"/></span>
                    </div>
                    <nav class="side-links">
                        <a class="active" href="${pageContext.request.contextPath}/profile">Thông tin cá nhân</a>
                        <a href="${pageContext.request.contextPath}/orders">Đơn hàng của tôi</a>
                        <a href="${pageContext.request.contextPath}/addresses">Sổ địa chỉ</a>
                        <a href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
                    </nav>
                </aside>

                <section class="panel content">
                    <h2>Thông tin tài khoản</h2>
                    <p class="hint">Bạn có thể cập nhật họ tên, email và số điện thoại bên dưới.</p>
                    <c:if test="${updated}"><div class="notice success">Cập nhật hồ sơ thành công.</div></c:if>
                    <c:if test="${not empty error}"><div class="notice error"><c:out value="${error}"/></div></c:if>

                        <form method="post" action="${pageContext.request.contextPath}/profile">
                        <div class="grid">
                            <div>
                                <label for="fullName">Họ và tên</label>
                                <input id="fullName" name="fullName" type="text" maxlength="100" value="<c:out value='${profile.fullName}'/>" required>
                                <c:if test="${not empty errors.fullName}"><small class="field-error"><c:out value="${errors.fullName}"/></small></c:if>
                                </div>
                                <div>
                                    <label for="email">Email</label>
                                    <input id="email" name="email" type="email" maxlength="255" value="<c:out value='${profile.email}'/>" required>
                                <c:if test="${not empty errors.email}"><small class="field-error"><c:out value="${errors.email}"/></small></c:if>
                                </div>
                                <div>
                                    <label for="phone">Số điện thoại</label>
                                    <input id="phone" name="phone" type="tel" maxlength="13" placeholder="Ví dụ: 0901234567" value="<c:out value='${profile.phone}'/>">
                                <c:if test="${not empty errors.phone}"><small class="field-error"><c:out value="${errors.phone}"/></small></c:if>
                                </div>
                                <div><label>Vai trò</label><input type="text" value="<c:out value='${profile.role}'/>" readonly></div>
                            <div><label>Ngày tạo tài khoản</label><input type="text" value="<c:out value='${profile.created_at}'/>" readonly></div>
                            <div><label>Trạng thái</label><input type="text" value="${profile.status ? 'Đang hoạt động' : 'Đã khóa'}" readonly></div>
                        </div>
                        <p class="readonly-note">Vai trò, trạng thái và ngày tạo tài khoản chỉ để xem. Mật khẩu không được thay đổi tại trang hồ sơ này.</p>
                        <div style="display: flex;justify-content: space-between">
                            <div class="actions">
                                <a class="btn" href="${pageContext.request.contextPath}/change-password">
                                    Đổi mật khẩu
                                </a>
                            </div>
                            <div class="actions"><button type="submit">Lưu thay đổi</button></div>
                        </div>
                    </form>
                </section>
            </div>
        </main>
    </body>
</html>
