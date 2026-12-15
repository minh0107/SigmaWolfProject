<%-- 
    Document   : checkout
    Created on : Dec 13, 2026, 1:28:17 PM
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
        <title>Thanh toán Ship COD - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="includes/icons.jsp" %>
        <%@ include file="includes/header.jsp" %>

        <main class="container main">
            <h1 class="page-title">Xác nhận đặt hàng (Ship COD)</h1>
            <c:if test="${not empty error}"><div class="alert alert--error">${error}</div></c:if>

                <div class="checkout-grid">
                    <section class="page-card">
                        <h2 style="margin-bottom:12px">1. Chọn địa chỉ nhận hàng</h2>
                    <c:choose>
                        <c:when test="${empty addresses}">
                            <div class="alert alert--error">Bạn chưa có địa chỉ nhận hàng nào trong hệ thống.</div>
                        </c:when>
                        <c:otherwise>
                            <form id="placeOrderForm" action="${pageContext.request.contextPath}/checkout" method="post">
                                <input type="hidden" name="action" value="placeOrder">
                                <input type="hidden" name="voucherCode" value="${appliedVoucher != null ? appliedVoucher.code : ''}">
                                <c:forEach var="addr" items="${addresses}" varStatus="st">
                                    <label class="addr-item">
                                        <input type="radio" name="addressId" value="${addr.addressId}" ${addr.defaultAddress || st.first ? 'checked' : ''}>
                                        <div>
                                            <b>${addr.receiverName}</b> - ${addr.phone}
                                            <c:if test="${addr.defaultAddress}"><span style="color:var(--primary);font-size:12px;font-weight:600"> [Mặc định]</span></c:if>
                                            <div style="color:var(--muted);font-size:13px">${addr.fullAddress}</div>
                                        </div>
                                    </label>
                                </c:forEach>
                            </form>
                        </c:otherwise>
                    </c:choose>

                    <h2 style="margin:20px 0 12px">2. Phương thức thanh toán</h2>
                    <p style="padding:12px;border:1px solid var(--primary);border-radius:var(--radius-btn);background:#f0f9ff">
                        <b>Thanh toán khi nhận hàng (Ship COD)</b> — Kiểm tra hàng trước khi thanh toán.
                    </p>

                    <h2 style="margin:20px 0 12px">3. Sản phẩm đặt mua</h2>
                    <table class="data-table">
                        <thead><tr><th>Sản phẩm</th><th>SL</th><th>Thành tiền</th></tr></thead>
                        <tbody>
                            <c:forEach var="item" items="${cartItems}">
                                <tr>
                                    <td><b>${item.productName}</b> (${item.color} / ${item.storage})</td>
                                    <td>x${item.quantity}</td>
                                    <td><fmt:formatNumber value="${item.subtotal}" type="number" groupingUsed="true"/>đ</td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </section>

                <aside class="page-card">
                    <h2 style="margin-bottom:12px">Mã giảm giá (Voucher)</h2>
                    <form action="${pageContext.request.contextPath}/checkout" method="post" style="display:flex;gap:8px;margin-bottom:10px">
                        <input type="hidden" name="action" value="applyVoucher">
                        <input type="text" name="voucherCode" value="${voucherCode}" placeholder="Nhập mã voucher..."
                               style="flex:1;height:40px;padding:0 10px;border:1px solid var(--border);border-radius:var(--radius-btn)">
                        <button type="submit" class="btn btn--primary">Áp dụng</button>
                    </form>
                    <c:if test="${not empty voucherError}"><div class="alert alert--error">${voucherError}</div></c:if>
                    <c:if test="${not empty voucherSuccess}"><div class="alert alert--success">${voucherSuccess}</div></c:if>
                    <c:if test="${not empty availableVouchers}">
                        <div class="voucher-chip-list">
                            <div style="font-size:12px;font-weight:600;color:var(--muted)">Voucher khả dụng cho bạn:</div>
                            <c:forEach var="av" items="${availableVouchers}">
                                <div class="voucher-chip">
                                    <div>
                                        <b><c:out value="${av.code}"/></b>
                                        <span style="color:var(--muted)">
                                            —
                                            <c:choose>
                                                <c:when test="${av.discountType == 'PERCENT'}">Giảm <fmt:formatNumber value="${av.discountValue}" maxFractionDigits="0"/>%</c:when>
                                                <c:otherwise>Giảm <fmt:formatNumber value="${av.discountValue}" type="number" groupingUsed="true"/>đ</c:otherwise>
                                            </c:choose>
                                            (Đơn từ <fmt:formatNumber value="${av.minOrderValue}" type="number" groupingUsed="true"/>đ)
                                        </span>
                                    </div>
                                    <form action="${pageContext.request.contextPath}/checkout" method="post">
                                        <input type="hidden" name="action" value="applyVoucher">
                                        <input type="hidden" name="voucherCode" value="<c:out value='${av.code}'/>">
                                        <button type="submit" class="btn btn--primary btn--sm">Chọn</button>
                                    </form>
                                </div>
                            </c:forEach>
                        </div>
                    </c:if>
                        <hr style="border:0;border-top:1px solid var(--border);margin:14px 0">
                        <div class="summary-row"><span>Tạm tính:</span><span><fmt:formatNumber value="${totalAmount}" type="number" groupingUsed="true"/>đ</span></div>
                    <div class="summary-row"><span>Phí vận chuyển:</span><span><fmt:formatNumber value="${shippingFee}" type="number" groupingUsed="true"/>đ</span></div>
                    <div class="summary-row"><span>Giảm giá:</span><span>-<fmt:formatNumber value="${discountAmount}" type="number" groupingUsed="true"/>đ</span></div>
                    <div class="summary-row summary-row--total">
                        <span>Tổng thanh toán:</span>
                        <span><fmt:formatNumber value="${finalAmount}" type="number" groupingUsed="true"/>đ</span>
                    </div>
                    <button type="submit" form="placeOrderForm" class="btn btn--accent"
                            style="width:100%;margin-top:16px;height:44px" ${empty addresses ? 'disabled' : ''}>
                        Xác nhận đặt hàng Ship COD
                    </button>
                    <a href="${pageContext.request.contextPath}/cart" class="link" style="margin-top:12px">← Quay lại giỏ hàng</a>
                </aside>
            </div>
        </main>

        <%@ include file="includes/footer.jsp" %>
    </body>
</html>
