<%-- 
    Document   : orders
    Created on : Dec 13, 2026, 1:33:55 PM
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
        <title>Quản lý đơn hàng (Admin) - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="../includes/icons.jsp" %>
        <%@ include file="../includes/header.jsp" %>

        <main class="container main">
            <jsp:include page="../includes/admin-nav.jsp">
                <jsp:param name="activeTab" value="orders"/>
            </jsp:include>
            <section class="page-card">
                <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-bottom:16px">
                    <h1 class="page-title" style="margin:0">Quản lý đơn hàng (Admin)</h1>
                    <form action="${pageContext.request.contextPath}/admin/orders" method="get" style="display:flex;gap:8px;align-items:center">
                        <label for="stFilter">Lọc trạng thái:</label>
                        <select id="stFilter" name="status" onchange="this.form.submit()">
                            <option value="ALL" ${currentStatus == 'ALL' ? 'selected' : ''}>Tất cả</option>
                            <option value="PENDING" ${currentStatus == 'PENDING' ? 'selected' : ''}>PENDING</option>
                            <option value="CONFIRMED" ${currentStatus == 'CONFIRMED' ? 'selected' : ''}>CONFIRMED</option>
                            <option value="SHIPPING" ${currentStatus == 'SHIPPING' ? 'selected' : ''}>SHIPPING</option>
                            <option value="COMPLETED" ${currentStatus == 'COMPLETED' ? 'selected' : ''}>COMPLETED</option>
                            <option value="CANCELLED" ${currentStatus == 'CANCELLED' ? 'selected' : ''}>CANCELLED</option>
                        </select>
                    </form>
                </div>
                <c:if test="${not empty sessionScope.flashError}">
                    <div class="alert alert--error">${sessionScope.flashError}</div>
                    <c:remove var="flashError" scope="session"/>
                </c:if>
                <c:if test="${not empty sessionScope.flashSuccess}">
                    <div class="alert alert--success">${sessionScope.flashSuccess}</div>
                    <c:remove var="flashSuccess" scope="session"/>
                </c:if>

                <div style="overflow-x:auto">
                    <table class="data-table">
                        <thead>
                            <tr><th>Mã</th><th>Khách nhận</th><th>Ngày đặt</th><th>Tổng tiền</th><th>TT thanh toán</th><th>Trạng thái</th><th>Cập nhật</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="o" items="${orders}">
                            <tr>
                                <td><b>#${o.orderId}</b></td>
                                <td>${o.receiverName}<br><small style="color:var(--muted)">${o.receiverPhone}</small></td>
                                <td><fmt:formatDate value="${o.orderDate}" pattern="dd/MM/yyyy HH:mm"/></td>
                            <td><b><fmt:formatNumber value="${o.finalAmount}" type="number" groupingUsed="true"/>đ</b></td>
                            <td>${o.paymentStatus}</td>
                            <td><span class="status-badge st-${o.orderStatus}">${o.orderStatus}</span></td>
                            <td>
                            <c:choose>
                                <c:when test="${o.orderStatus == 'PENDING'}">
                                    <form action="${pageContext.request.contextPath}/admin/orders" method="post" style="display:flex;gap:6px">
                                        <input type="hidden" name="action" value="updateStatus">
                                        <input type="hidden" name="orderId" value="${o.orderId}">
                                        <input type="hidden" name="filterStatus" value="${currentStatus}">
                                        <button type="submit" name="newStatus" value="CONFIRMED" class="btn btn--primary btn--sm">Xác nhận</button>
                                        <button type="submit" name="newStatus" value="CANCELLED" class="btn btn--danger btn--sm">Hủy</button>
                                    </form>
                                </c:when>
                                <c:when test="${o.orderStatus == 'CONFIRMED'}">
                                    <form action="${pageContext.request.contextPath}/admin/orders" method="post" style="display:flex;gap:6px">
                                        <input type="hidden" name="action" value="updateStatus">
                                        <input type="hidden" name="orderId" value="${o.orderId}">
                                        <input type="hidden" name="filterStatus" value="${currentStatus}">
                                        <button type="submit" name="newStatus" value="SHIPPING" class="btn btn--primary btn--sm">Giao hàng</button>
                                        <button type="submit" name="newStatus" value="CANCELLED" class="btn btn--danger btn--sm">Hủy</button>
                                    </form>
                                </c:when>
                                <c:when test="${o.orderStatus == 'SHIPPING'}">
                                    <form action="${pageContext.request.contextPath}/admin/orders" method="post">
                                        <input type="hidden" name="action" value="updateStatus">
                                        <input type="hidden" name="orderId" value="${o.orderId}">
                                        <input type="hidden" name="filterStatus" value="${currentStatus}">
                                        <button type="submit" name="newStatus" value="COMPLETED" class="btn btn--accent btn--sm">Hoàn thành</button>
                                    </form>
                                </c:when>
                                <c:otherwise><span style="color:var(--muted);font-size:12px">Đã kết thúc</span></c:otherwise>
                            </c:choose>
                            </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </section>
        </main>

        <%@ include file="../includes/footer.jsp" %>
    </body>
</html>
