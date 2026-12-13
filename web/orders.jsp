<%-- 
    Document   : orders
    Created on : Dec 13, 2026, 1:29:29 PM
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
        <title>Đơn hàng của bạn - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="includes/icons.jsp" %>
        <%@ include file="includes/header.jsp" %>

        <main class="container main">
            <section class="page-card">
                <h1 class="page-title">Đơn hàng của bạn</h1>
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
                    <c:when test="${empty orders}"><p class="empty">Bạn chưa có đơn hàng nào.</p></c:when>
                    <c:otherwise>
                        <div style="overflow-x:auto">
                            <table class="data-table">
                                <thead>
                                    <tr><th>Mã đơn</th><th>Ngày đặt</th><th>Người nhận</th><th>Tổng thanh toán</th><th>Thanh toán</th><th>Trạng thái</th><th>Chi tiết</th></tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="o" items="${orders}">
                                        <tr>
                                            <td><b>#${o.orderId}</b></td>
                                            <td><fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                                            <td>${o.receiverName} (${o.receiverPhone})</td>
                                            <td><b style="color:var(--danger)"><fmt:formatNumber value="${o.finalAmount}" type="number" groupingUsed="true"/>đ</b></td>
                                            <td>${o.paymentStatus}</td>
                                            <td><span class="status-badge st-${o.orderStatus}">${o.orderStatus}</span></td>
                                            <td><a class="btn btn--primary btn--sm" href="${pageContext.request.contextPath}/orders?action=detail&id=${o.orderId}">Xem</a></td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>

        <%@ include file="includes/footer.jsp" %>
    </body>
</html>
