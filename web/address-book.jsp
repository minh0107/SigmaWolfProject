<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Sổ địa chỉ | SigmaWolf</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
    <style>
        *{box-sizing:border-box} body{margin:0;min-height:100vh;background:#f4f6fb;color:#202536;font-family:Inter,sans-serif}
        .page{width:min(1080px,calc(100% - 40px));margin:auto;padding:34px 0 56px}
        .top{display:flex;justify-content:space-between;align-items:center;margin-bottom:28px;gap:16px}
        .brand{font-size:21px;font-weight:800;color:#202536;text-decoration:none}.back{color:#56627a;text-decoration:none;font-size:14px;font-weight:600}
        h1{font-size:30px;margin:0 0 8px;letter-spacing:-.6px}.sub{color:#778198;font-size:14px;margin:0 0 22px}
        .layout{display:grid;grid-template-columns:290px minmax(0,1fr);gap:22px;align-items:start}
        .panel{background:white;border:1px solid #e9edf4;border-radius:16px;box-shadow:0 10px 35px rgba(35,49,80,.06)}
        .summary{padding:28px 22px;text-align:center}.avatar{width:76px;height:76px;margin:0 auto 14px;display:grid;place-items:center;border-radius:50%;background:#eaf0ff;color:#315ee7;font-size:28px;font-weight:800}
        .summary h2{font-size:17px;margin:0 0 7px;overflow-wrap:anywhere}.summary p{color:#7b8498;font-size:13px;margin:0}
        nav{padding:10px;border-top:1px solid #edf0f5;display:grid;gap:2px}nav a{padding:12px 13px;border-radius:9px;color:#59647a;text-decoration:none;font-size:13px;font-weight:600}
        nav a:hover,nav a.active{color:#315ee7;background:#f0f4ff}
        .content{padding:25px}.heading{display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:20px}
        .heading h2{font-size:19px;margin:0}.heading p{color:#7b8498;font-size:13px;margin:6px 0 0}
        .btn{border:0;border-radius:9px;padding:11px 15px;background:#315ee7;color:white;font-weight:700;font-size:13px;text-decoration:none;cursor:pointer;display:inline-block}
        .btn:hover{background:#244dcc}.btn.secondary{background:#eef2fb;color:#45516a}.btn.danger{background:#fff0f0;color:#c43d3d}
        .address{border:1px solid #e8ecf3;border-radius:12px;padding:17px;margin-bottom:13px}
        .address-top{display:flex;justify-content:space-between;gap:12px;align-items:flex-start}.receiver{font-weight:700;font-size:15px}.phone{color:#667188;font-size:13px;margin-left:8px}
        .tag{display:inline-block;background:#edf2ff;color:#315ee7;padding:5px 9px;border-radius:20px;font-size:10px;font-weight:800;margin-left:8px}
        .address p{color:#667188;font-size:13px;line-height:1.65;margin:10px 0 13px}
        .actions{display:flex;flex-wrap:wrap;gap:8px}.actions form{display:inline}
        .empty{padding:34px 15px;text-align:center;color:#7b8498;background:#f8faff;border:1px dashed #d9e0ee;border-radius:12px}
        .form-panel{margin-bottom:20px;padding:20px;background:#f8faff;border:1px solid #e4eaf5;border-radius:12px}
        .form-panel h3{margin:0 0 16px;font-size:16px}.grid{display:grid;grid-template-columns:1fr 1fr;gap:13px}
        label{display:block;font-size:12px;font-weight:700;color:#59647a;margin-bottom:7px}
        input{width:100%;padding:11px 12px;border:1px solid #dce2ed;border-radius:8px;font:inherit;font-size:13px;outline:none;background:white}
        input:focus{border-color:#315ee7;box-shadow:0 0 0 3px rgba(49,94,231,.1)}.wide{grid-column:1/-1}
        .check{display:flex;align-items:center;gap:9px;margin:14px 0}.check input{width:auto}.check label{margin:0}
        .notice{padding:12px 14px;border-radius:9px;margin-bottom:16px;font-size:13px}.success{background:#eaf8ef;color:#247443}.error{background:#fff0f0;color:#b83333}
        @media(max-width:760px){.layout{grid-template-columns:1fr}.grid{grid-template-columns:1fr}.wide{grid-column:auto}.content{padding:20px}}
        @media(max-width:480px){.page{width:calc(100% - 24px);padding-top:20px}.heading,.address-top{align-items:flex-start;flex-direction:column}.top{margin-bottom:22px}}
    </style>
</head>
<body>
<main class="page">
    <header class="top">
        <a class="brand" href="${pageContext.request.contextPath}/">SigmaWolf</a>
        <a class="back" href="${pageContext.request.contextPath}/">← Quay lại cửa hàng</a>
    </header>
    <h1>Sổ địa chỉ</h1>
    <p class="sub">Quản lý địa chỉ nhận hàng cho các đơn mua sắm của bạn.</p>

    <div class="layout">
        <aside class="panel">
            <div class="summary">
                <div class="avatar">SW</div>
                <h2>Tài khoản của tôi</h2>
                <p>Quản lý thông tin cá nhân</p>
            </div>
            <nav aria-label="Điều hướng hồ sơ">
                <a href="${pageContext.request.contextPath}/profile.jsp">Thông tin cá nhân</a>
                <a href="${pageContext.request.contextPath}/orders">Đơn hàng của tôi</a>
                <a class="active" href="${pageContext.request.contextPath}/addresses">Sổ địa chỉ</a>
                <a href="${pageContext.request.contextPath}/logout">Đăng xuất</a>
            </nav>
        </aside>

        <section class="panel content">
            <c:if test="${not empty success}"><div class="notice success"><c:out value="${success}"/></div></c:if>
            <c:if test="${not empty error}"><div class="notice error"><c:out value="${error}"/></div></c:if>

            <c:if test="${not empty editingAddress}">
                <div class="form-panel" id="address-form">
                    <h3>Chỉnh sửa địa chỉ</h3>
                    <form method="post" action="${pageContext.request.contextPath}/addresses">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="addressId" value="<c:out value='${editingAddress.addressId}'/>">
                        <div class="grid">
                            <div><label for="receiverName">Tên người nhận *</label><input id="receiverName" name="receiverName" maxlength="100" required value="<c:out value='${editingAddress.receiverName}'/>"></div>
                            <div><label for="phone">Số điện thoại *</label><input id="phone" name="phone" maxlength="15" required value="<c:out value='${editingAddress.phone}'/>"></div>
                            <div><label for="province">Tỉnh / Thành phố *</label><input id="province" name="province" maxlength="100" required value="<c:out value='${editingAddress.province}'/>"></div>
                            <div><label for="district">Quận / Huyện</label><input id="district" name="district" maxlength="100" value="<c:out value='${editingAddress.district}'/>"></div>
                            <div><label for="ward">Phường / Xã *</label><input id="ward" name="ward" maxlength="100" required value="<c:out value='${editingAddress.ward}'/>"></div>
                            <div class="wide"><label for="detailAddress">Địa chỉ chi tiết *</label><input id="detailAddress" name="detailAddress" maxlength="255" required value="<c:out value='${editingAddress.detailAddress}'/>"></div>
                        </div>
                        <div class="check"><input type="checkbox" id="isDefault" name="isDefault" <c:if test="${editingAddress.defaultAddress}">checked</c:if>><label for="isDefault">Đặt làm địa chỉ mặc định</label></div>
                        <button class="btn" type="submit">Lưu thay đổi</button>
                        <a class="btn secondary" href="${pageContext.request.contextPath}/addresses">Hủy</a>
                    </form>
                </div>
            </c:if>

            <div class="heading">
                <div><h2>Địa chỉ nhận hàng</h2><p>Danh sách địa chỉ đã lưu trong tài khoản.</p></div>
                <a class="btn" href="#new-address">+ Thêm địa chỉ</a>
            </div>

            <c:choose>
                <c:when test="${empty addresses}">
                    <div class="empty">Bạn chưa lưu địa chỉ nào. Hãy thêm địa chỉ nhận hàng đầu tiên.</div>
                </c:when>
                <c:otherwise>
                    <c:forEach var="a" items="${addresses}">
                        <article class="address">
                            <div class="address-top">
                                <div><span class="receiver"><c:out value="${a.receiverName}"/></span><span class="phone"><c:out value="${a.phone}"/></span>
                                        <c:if test="${a.defaultAddress}">
                                        <span class="tag">MẶC ĐỊNH</span>
                                    </c:if>
                                </div>
                            </div>
                            <p><c:out value="${a.detailAddress}"/>, <c:out value="${a.ward}"/><c:if test="${not empty a.district}">, <c:out value="${a.district}"/></c:if>, <c:out value="${a.province}"/></p>
                            <div class="actions">
                                <a class="btn secondary" href="${pageContext.request.contextPath}/addresses?edit=${a.addressId}">Sửa</a>
                            <c:if test="${not a.defaultAddress}">
                                <form method="post" action="${pageContext.request.contextPath}/addresses">
                                    <input type="hidden" name="action" value="default">
                                    <input type="hidden" name="addressId" value="${a.addressId}">
                                    <button class="btn secondary" type="submit">Đặt mặc định</button>
                                </form>
                            </c:if>
                                <form method="post" action="${pageContext.request.contextPath}/addresses" onsubmit="return confirm('Bạn có chắc muốn xóa địa chỉ này?');">
                                    <input type="hidden" name="action" value="delete"><input type="hidden" name="addressId" value="${a.addressId}">
                                    <button class="btn danger" type="submit">Xóa</button>
                                </form>
                            </div>
                        </article>
                    </c:forEach>
                </c:otherwise>
            </c:choose>

            <div class="form-panel" id="new-address" style="margin-top:22px">
                <h3>Thêm địa chỉ mới</h3>
                <form method="post" action="${pageContext.request.contextPath}/addresses">
                    <input type="hidden" name="action" value="add">
                    <div class="grid">
                        <div><label for="newReceiver">Tên người nhận *</label><input id="newReceiver" name="receiverName" maxlength="100" required></div>
                        <div><label for="newPhone">Số điện thoại *</label><input id="newPhone" name="phone" maxlength="15" required></div>
                        <div><label for="newProvince">Tỉnh / Thành phố *</label><input id="newProvince" name="province" maxlength="100" required></div>
                        <div><label for="newDistrict">Quận / Huyện</label><input id="newDistrict" name="district" maxlength="100"></div>
                        <div><label for="newWard">Phường / Xã *</label><input id="newWard" name="ward" maxlength="100" required></div>
                        <div class="wide"><label for="newDetail">Địa chỉ chi tiết *</label><input id="newDetail" name="detailAddress" maxlength="255" required placeholder="Số nhà, tên đường..."></div>
                    </div>
                    <div class="check"><input type="checkbox" id="newDefault" name="isDefault" checked><label for="newDefault">Đặt làm địa chỉ mặc định</label></div>
                    <button class="btn" type="submit">Lưu địa chỉ</button>
                </form>
            </div>
        </section>
    </div>
</main>
</body>
</html>
