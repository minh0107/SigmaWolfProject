<%-- 
    Document   : order-detail
    Created on : Dec 13, 2026, 1:30:00 PM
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
        <title>Chi tiết đơn hàng #${order.orderId} - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="includes/icons.jsp" %>
        <%@ include file="includes/header.jsp" %>

        <main class="container main">
            <section class="page-card">
                <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-bottom:16px">
                    <h1 class="page-title" style="margin:0">Chi tiết đơn hàng #${order.orderId}</h1>
                    <span class="status-badge st-${order.orderStatus}">${order.orderStatus}</span>
                </div>
                <c:if test="${not empty sessionScope.flashError}">
                    <div class="alert alert--error">${sessionScope.flashError}</div>
                    <c:remove var="flashError" scope="session"/>
                </c:if>
                <c:if test="${not empty sessionScope.flashSuccess}">
                    <div class="alert alert--success">${sessionScope.flashSuccess}</div>
                    <c:remove var="flashSuccess" scope="session"/>
                </c:if>

                <div style="display:grid;grid-template-columns:1fr 1fr;gap:16px;margin-bottom:20px">
                    <div>
                        <p><b>Người nhận:</b> ${order.receiverName}</p>
                        <p><b>Số điện thoại:</b> ${order.receiverPhone}</p>
                        <p><b>Địa chỉ giao hàng:</b> ${order.shippingAddress}</p>
                    </div>
                    <div>
                        <p><b>Ngày đặt:</b> <fmt:formatDate value="${order.orderDate}" pattern="dd/MM/yyyy HH:mm"/></p>
                        <p><b>Thanh toán (COD):</b> ${order.paymentStatus}</p>
                        <c:if test="${not empty order.completedAt}">
                            <p><b>Hoàn thành lúc:</b> <fmt:formatDate value="${order.completedAt}" pattern="dd/MM/yyyy HH:mm"/></p>
                        </c:if>
                    </div>
                </div>

                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Sản phẩm</th>
                            <th>Phân loại</th>
                            <th>Đơn giá</th>
                            <th>SL</th>
                            <th>Thành tiền</th>
                            <c:if test="${order.orderStatus == 'COMPLETED'}"><th>Đánh giá</th></c:if>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="item" items="${order.items}">
                            <tr>
                                <td><b>${item.productName}</b></td>
                                <td>${item.color} / ${item.storage}</td>
                                <td><fmt:formatNumber value="${item.unitPrice}" type="number" groupingUsed="true"/>đ</td>
                                <td>${item.quantity}</td>
                                <td><fmt:formatNumber value="${item.subtotal}" type="number" groupingUsed="true"/>đ</td>
                                <c:if test="${order.orderStatus == 'COMPLETED'}">
                                    <td>
                                        <c:set var="rev" value="${reviewedMap[item.productId]}"/>
                                        <c:choose>
                                            <c:when test="${not empty rev}">
                                                <span class="star-text">${rev.rating} ★</span>
                                                <a class="link" style="margin-left:6px"
                                                   href="${pageContext.request.contextPath}/reviews?productId=${item.productId}">Xem / Sửa</a>
                                            </c:when>
                                            <c:otherwise>
                                                <a class="btn btn--primary btn--sm"
                                                   href="${pageContext.request.contextPath}/reviews?productId=${item.productId}">Đánh giá SP</a>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </c:if>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>

                <div style="max-width:340px;margin:16px 0 0 auto">
                    <div class="summary-row"><span>Tạm tính:</span><span><fmt:formatNumber value="${order.totalAmount}" type="number" groupingUsed="true"/>đ</span></div>
                    <div class="summary-row"><span>Phí vận chuyển:</span><span><fmt:formatNumber value="${order.shippingFee}" type="number" groupingUsed="true"/>đ</span></div>
                    <div class="summary-row"><span>Giảm giá:</span><span>-<fmt:formatNumber value="${order.discountAmount}" type="number" groupingUsed="true"/>đ</span></div>
                    <div class="summary-row summary-row--total">
                        <span>Tổng thanh toán:</span>
                        <span><fmt:formatNumber value="${order.finalAmount}" type="number" groupingUsed="true"/>đ</span>
                    </div>
                </div>

                <div style="display:flex;justify-content:space-between;align-items:center;margin-top:20px">
                    <a href="${pageContext.request.contextPath}/orders" class="link">← Quay lại danh sách đơn</a>
                    <c:if test="${order.orderStatus == 'PENDING'}">
                        <form action="${pageContext.request.contextPath}/orders" method="post"
                              onsubmit="return confirm('Bạn chắc chắn muốn hủy đơn hàng #${order.orderId}?');">
                            <input type="hidden" name="action" value="cancel">
                            <input type="hidden" name="orderId" value="${order.orderId}">
                            <button type="submit" class="btn btn--danger">Hủy đơn hàng</button>
                        </form>
                    </c:if>
                </div>
            </section>
        </main>

        <%@ include file="includes/footer.jsp" %>
    </body>
</html>
