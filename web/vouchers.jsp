<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Khuyến mãi &amp; Voucher - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="includes/icons.jsp" %>
        <%@ include file="includes/header.jsp" %>

        <main class="container main">
            <section class="page-card">
                <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-bottom:16px">
                    <h1 class="page-title" style="margin:0">Chương trình khuyến mãi &amp; Mã giảm giá</h1>
                    <a href="${pageContext.request.contextPath}/checkout" class="btn btn--accent btn--sm">Đến trang thanh toán</a>
                </div>

                <c:choose>
                    <c:when test="${empty vouchers}">
                        <p class="empty">Hiện chưa có mã giảm giá nào đang hoạt động.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="voucher-grid">
                            <c:forEach var="v" items="${vouchers}">
                                <article class="voucher-card">
                                    <div style="display:flex;justify-content:space-between;align-items:center;gap:8px">
                                        <span class="voucher-card__code"><c:out value="${v.code}"/></span>
                                        <span style="font-size:12px;color:var(--muted)">Còn ${v.quantity} lượt</span>
                                    </div>
                                    <div style="font-weight:700;font-size:16px;color:var(--danger)">
                                        <c:choose>
                                            <c:when test="${v.discountType == 'PERCENT'}">
                                                Giảm <fmt:formatNumber value="${v.discountValue}" maxFractionDigits="2"/>%F
                                                <c:if test="${v.maxDiscount > 0}">
                                                    (tối đa <fmt:formatNumber value="${v.maxDiscount}" type="number" groupingUsed="true"/>đ)
                                                </c:if>
                                            </c:when>
                                            <c:otherwise>
                                                Giảm <fmt:formatNumber value="${v.discountValue}" type="number" groupingUsed="true"/>đ
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                    <p style="font-size:13px"><c:out value="${v.description}"/></p>
                                    <div style="font-size:12px;color:var(--muted)">
                                        <div>Đơn tối thiểu: <b><fmt:formatNumber value="${v.minOrderValue}" type="number" groupingUsed="true"/>đ</b></div>
                                        <div>HSD: <fmt:formatDate value="${v.endDate}" pattern="dd/MM/yyyy HH:mm"/></div>
                                    </div>
                                    <div style="margin-top:auto;display:flex;justify-content:space-between;align-items:center;gap:8px;padding-top:6px">
                                        <c:choose>
                                            <c:when test="${not empty sessionScope.userId && availableVoucherIds != null && !availableVoucherIds.contains(v.voucherId)}">
                                                <span style="font-size:12px;color:var(--muted);font-weight:600">Bạn đã sử dụng mã này</span>
                                            </c:when>
                                            <c:otherwise>
                                                <button type="button" class="btn btn--primary btn--sm"
                                                        data-code="<c:out value="${v.code}"/>"
                                                        onclick="copyCode(this.dataset.code, this)">
                                                    Sao chép mã
                                                </button>
                                            </c:otherwise>
                                        </c:choose>
                                    </div>
                                </article>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>

        <%@ include file="includes/footer.jsp" %>
        <script src="${pageContext.request.contextPath}/js/main.js"></script>
        <script>
            function copyCode(code, btn) {
                if (navigator.clipboard) {
                    navigator.clipboard.writeText(code).then(function () {
                        var old = btn.textContent;
                        btn.textContent = 'Đã chép: ' + code;
                        setTimeout(function () {
                            btn.textContent = old;
                        }, 1800);
                    });
                } else {
                    prompt('Sao chép mã voucher:', code);
                }
            }
        </script>
    </body>
</html>
