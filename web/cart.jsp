<%-- 
    Description: cart
    Date: Dec 13, 2026, 1:26:26 PM
    Author     : nh.duyanh
--%>

<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Giỏ hàng - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="includes/icons.jsp" %>
        <%@ include file="includes/header.jsp" %>

        <main class="container main">
            <section class="page-card">
                <h1 class="page-title">Giỏ hàng của bạn</h1>
                <c:if test="${not empty sessionScope.flashError}">
                    <div class="alert alert--error">${sessionScope.flashError}</div>
                    <c:remove var="flashError" scope="session"/>
                </c:if>
                <c:if test="${not empty sessionScope.flashSuccess}">
                    <div class="alert alert--success">${sessionScope.flashSuccess}</div>
                    <c:remove var="flashSuccess" scope="session"/>
                </c:if>
                <c:if test="${not empty error}"><div class="alert alert--error">${error}</div></c:if>

                <c:choose>
                    <c:when test="${empty cartItems}">
                        <p class="empty">Giỏ hàng đang trống. <a class="link" href="${pageContext.request.contextPath}/home">Tiếp tục mua sắm</a></p>
                    </c:when>
                    <c:otherwise>
                        <div style="overflow-x:auto">
                            <table class="data-table">
                                <thead>
                                    <tr><th>Sản phẩm</th><th>Phân loại</th><th>Đơn giá</th><th>Số lượng</th><th>Tạm tính</th><th>Thao tác</th></tr>
                                </thead>
                                <tbody>
                                <c:forEach var="item" items="${cartItems}">
                                    <tr>
                                        <td><b>${item.productName}</b><div style="font-size:12px;color:var(--muted)">Tồn kho: ${item.stockQuantity}</div></td>
                                        <td>${item.color} / ${item.storage}</td>
                                        <td><fmt:formatNumber value="${item.price}" type="number" groupingUsed="true"/>đ</td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/cart" method="post" style="display:flex;gap:6px;align-items:center">
                                            <input type="hidden" name="action" value="update">
                                            <input type="hidden" name="cartId" value="${item.cartId}">
                                            <input type="number" name="quantity" value="${item.quantity}" min="1" max="${item.stockQuantity}"
                                                   style="width:68px;height:32px;padding:0 6px;border:1px solid var(--border);border-radius:6px">
                                            <button type="submit" class="btn btn--primary btn--sm">Cập nhật</button>
                                        </form>
                                    </td>
                                    <td><b><fmt:formatNumber value="${item.subtotal}" type="number" groupingUsed="true"/>đ</b></td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/cart" method="post">
                                            <input type="hidden" name="action" value="remove">
                                            <input type="hidden" name="cartId" value="${item.cartId}">
                                            <button type="submit" class="btn btn--danger btn--sm">Xóa</button>
                                        </form>
                                    </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                        <div style="display:flex;justify-content:space-between;align-items:center;margin-top:20px;flex-wrap:wrap;gap:12px">
                            <a href="${pageContext.request.contextPath}/home" class="link">← Tiếp tục chọn sản phẩm</a>
                            <div style="display:flex;align-items:center;gap:16px">
                                <span>Tổng tiền hàng: <b style="color:var(--danger);font-size:20px"><fmt:formatNumber value="${cartTotal}" type="number" groupingUsed="true"/>đ</b></span>
                                <a href="${pageContext.request.contextPath}/checkout" class="btn btn--accent">Tiến hành đặt hàng COD</a>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>

        <%@ include file="includes/footer.jsp" %>
    </body>
</html>