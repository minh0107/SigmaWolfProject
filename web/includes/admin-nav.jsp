<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<nav class="admin-nav" aria-label="Quản trị hệ thống">
    <a href="${pageContext.request.contextPath}/admin/dashboard"
       class="${param.activeTab == 'dashboard' ? 'is-active' : ''}">Dashboard &amp; Doanh thu</a>
    <a href="${pageContext.request.contextPath}/admin/orders"
       class="${param.activeTab == 'orders' ? 'is-active' : ''}">Quản lý đơn hàng</a>
    <a href="${pageContext.request.contextPath}/admin/vouchers"
       class="${param.activeTab == 'vouchers' ? 'is-active' : ''}">Quản lý Voucher</a>
    <a href="${pageContext.request.contextPath}/admin/reviews"
       class="${param.activeTab == 'reviews' ? 'is-active' : ''}">Quản lý đánh giá</a>
</nav>
