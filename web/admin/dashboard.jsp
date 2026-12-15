<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Admin Dashboard &amp; Thống kê doanh thu - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="../includes/icons.jsp" %>
        <%@ include file="../includes/header.jsp" %>

        <main class="container main">
            <jsp:include page="../includes/admin-nav.jsp">
                <jsp:param name="activeTab" value="dashboard"/>
            </jsp:include>

            <section class="page-card">
                <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px">
                    <div>
                        <h1 class="page-title" style="margin:0">Admin Dashboard — Thống kê doanh thu &amp; bán hàng</h1>
                        <p style="color:var(--muted);font-size:13px;margin:4px 0 0 14px">
                            Số liệu doanh thu &amp; doanh số được tổng hợp từ đơn hàng trạng thái <b>COMPLETED</b> theo ngày hoàn thành (<code>completed_at</code>).
                        </p>
                    </div>
                    <form action="${pageContext.request.contextPath}/admin/dashboard" method="get" style="display:flex;gap:8px;align-items:center;flex-wrap:wrap">
                        <label for="yrSelect">Năm:</label>
                        <select id="yrSelect" name="year" onchange="this.form.submit()">
                            <c:forEach var="yr" items="${availableYears}">
                                <option value="${yr}" ${yr == selectedYear ? 'selected' : ''}>${yr}</option>
                            </c:forEach>
                        </select>
                        <label for="mSelect">Tháng:</label>
                        <select id="mSelect" name="month" onchange="this.form.submit()">
                            <option value="0" ${selectedMonth == 0 ? 'selected' : ''}>Cả năm ${selectedYear}</option>
                            <c:forEach begin="1" end="12" var="m">
                                <option value="${m}" ${m == selectedMonth ? 'selected' : ''}>Tháng ${m}</option>
                            </c:forEach>
                        </select>
                    </form>
                </div>
            </section>

            <section class="kpi-grid" aria-label="Chỉ số tổng quan">
                <article class="kpi-card">
                    <div class="kpi-card__label">Doanh thu năm ${selectedYear}</div>
                    <div class="kpi-card__value kpi-card__value--danger">
                        <fmt:formatNumber value="${summary.totalRevenueYear}" type="number" groupingUsed="true"/>đ
                    </div>
                    <div class="kpi-card__sub">
                        ${summary.completedOrdersYear} đơn hoàn thành · Tổng toàn thời gian:
                        <b><fmt:formatNumber value="${summary.totalRevenueAllTime}" type="number" groupingUsed="true"/>đ</b>
                    </div>
                </article>
                <article class="kpi-card">
                    <div class="kpi-card__label">Doanh thu tháng ${kpiMonth}/${selectedYear}</div>
                    <div class="kpi-card__value kpi-card__value--primary">
                        <fmt:formatNumber value="${summary.totalRevenueMonth}" type="number" groupingUsed="true"/>đ
                    </div>
                    <div class="kpi-card__sub">${summary.completedOrdersMonth} đơn hoàn thành trong tháng ${kpiMonth}</div>
                </article>
                <article class="kpi-card">
                    <div class="kpi-card__label">Doanh số sản phẩm năm ${selectedYear}</div>
                    <div class="kpi-card__value">${summary.totalUnitsSoldYear} máy</div>
                    <div class="kpi-card__sub">Tháng ${kpiMonth}: <b>${summary.totalUnitsSoldMonth}</b> sản phẩm bán ra</div>
                </article>
                <article class="kpi-card">
                    <div class="kpi-card__label">Voucher &amp; Đánh giá</div>
                    <div class="kpi-card__value">${summary.activeVoucherCount} voucher</div>
                    <div class="kpi-card__sub">
                        <span class="star-text">★ <fmt:formatNumber value="${summary.averageRating}" maxFractionDigits="1" minFractionDigits="1"/></span>
                        (${summary.totalReviewCount} đánh giá hiển thị)
                    </div>
                </article>
            </section>

            <section class="page-card" aria-label="Tổng quan trạng thái đơn hàng">
                <h2 style="margin-bottom:12px">Trạng thái toàn bộ đơn hàng</h2>
                <div class="status-strip">
                    <c:forEach var="st" items="${summary.orderStatusCounts}">
                        <a class="status-tile" href="${pageContext.request.contextPath}/admin/orders?status=${st.key}">
                            <span class="status-badge st-${st.key}">${st.key}</span>
                            <span>${st.value} đơn</span>
                        </a>
                    </c:forEach>
                </div>
            </section>

            <section class="page-card" aria-label="Biểu đồ doanh thu theo tháng">
                <h2 style="margin-bottom:12px">Biểu đồ doanh thu theo tháng — Năm ${selectedYear}</h2>
                <div class="chart-wrap">
                    <c:forEach var="mr" items="${monthlyRevenues}">
                        <c:set var="barPct" value="${maxMonthlyRevenue > 0 ? (mr.revenue.doubleValue() * 100.0 / maxMonthlyRevenue.doubleValue()) : 0}"/>
                        <a href="${pageContext.request.contextPath}/admin/dashboard?year=${selectedYear}&month=${mr.month}"
                           class="chart-col ${selectedMonth == mr.month ? 'is-selected' : ''}"
                           title="Tháng ${mr.month}: ${mr.orderCount} đơn - Doanh thu ${mr.revenue}đ">
                            <span class="chart-col__val">
                                <c:choose>
                                    <c:when test="${mr.revenue > 0}">
                                        <fmt:formatNumber value="${mr.revenue / 1000000}" maxFractionDigits="1"/>tr
                                    </c:when>
                                    <c:otherwise>0</c:otherwise>
                                </c:choose>
                            </span>
                            <div class="chart-col__bar-box">
                                <div class="chart-col__bar"
                                     style="height:<fmt:formatNumber value="${barPct}" maxFractionDigits="1" groupingUsed="false"/>%"></div>
                            </div>
                            <span class="chart-col__lbl">T${mr.month}</span>
                        </a>
                    </c:forEach>
                </div>

                <div style="overflow-x:auto;margin-top:16px">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Tháng</th>
                                <th>Đơn hoàn thành</th>
                                <th>Sản phẩm bán ra</th>
                                <th>Tổng giảm giá (Voucher)</th>
                                <th>Doanh thu thực thu</th>
                                <th>Tỷ trọng năm</th>
                                <th>Chi tiết</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach var="mr" items="${monthlyRevenues}">
                                <tr style="${selectedMonth == mr.month ? 'background:#f0f9ff' : ''}">
                                    <td><b>Tháng ${mr.month}/${selectedYear}</b></td>
                                    <td>${mr.orderCount}</td>
                                    <td>${mr.unitsSold}</td>
                                    <td><fmt:formatNumber value="${mr.totalDiscount}" type="number" groupingUsed="true"/>đ</td>
                                    <td><b style="color:var(--danger)"><fmt:formatNumber value="${mr.revenue}" type="number" groupingUsed="true"/>đ</b></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${summary.totalRevenueYear > 0}">
                                                <fmt:formatNumber value="${mr.revenue.doubleValue() * 100.0 / summary.totalRevenueYear.doubleValue()}" maxFractionDigits="1"/>%
                                            </c:when>
                                            <c:otherwise>0%</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <a class="link" href="${pageContext.request.contextPath}/admin/dashboard?year=${selectedYear}&month=${mr.month}">Lọc tháng ${mr.month}</a>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </section>

            <div class="dashboard-split">
                <section class="page-card">
                    <h2 style="margin-bottom:12px">
                        Top sản phẩm bán chạy
                        <c:choose>
                            <c:when test="${selectedMonth > 0}">(Tháng ${selectedMonth}/${selectedYear})</c:when>
                            <c:otherwise>(Năm ${selectedYear})</c:otherwise>
                        </c:choose>
                    </h2>
                    <c:choose>
                        <c:when test="${empty topProducts}">
                            <p class="empty">Chưa có sản phẩm bán ra trong kỳ này.</p>
                        </c:when>
                        <c:otherwise>
                            <div style="overflow-x:auto">
                                <table class="data-table">
                                    <thead>
                                        <tr><th>#</th><th>Sản phẩm</th><th>Đã bán</th><th>Số đơn</th><th>Doanh thu SP</th><th>Tồn kho</th></tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="tp" items="${topProducts}" varStatus="st">
                                            <tr>
                                                <td><b>#${st.index + 1}</b></td>
                                                <td>
                                                    <b><c:out value="${tp.productName}"/></b>
                                                    <div style="font-size:12px;color:var(--muted)"><c:out value="${tp.color}"/> / <c:out value="${tp.storage}"/></div>
                                                </td>
                                                <td><b style="color:var(--primary)">${tp.totalSold}</b></td>
                                                <td>${tp.orderCount}</td>
                                                <td><b><fmt:formatNumber value="${tp.totalRevenue}" type="number" groupingUsed="true"/>đ</b></td>
                                                <td>${tp.stockQuantity}</td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>

                <section class="page-card">
                    <h2 style="margin-bottom:12px">
                        Đơn hoàn thành gần đây
                        <c:choose>
                            <c:when test="${selectedMonth > 0}">(Tháng ${selectedMonth}/${selectedYear})</c:when>
                            <c:otherwise>(Năm ${selectedYear})</c:otherwise>
                        </c:choose>
                    </h2>
                    <c:choose>
                        <c:when test="${empty recentCompletedOrders}">
                            <p class="empty">Chưa có đơn hàng hoàn thành trong kỳ này.</p>
                        </c:when>
                        <c:otherwise>
                            <div style="overflow-x:auto">
                                <table class="data-table">
                                    <thead>
                                        <tr><th>Mã</th><th>Khách hàng</th><th>Hoàn thành lúc</th><th>Doanh thu</th></tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="o" items="${recentCompletedOrders}">
                                            <tr>
                                                <td><b>#${o.orderId}</b></td>
                                                <td><c:out value="${o.receiverName}"/><br><small style="color:var(--muted)">${o.receiverPhone}</small></td>
                                                <td><fmt:formatDate value="${o.completedAt}" pattern="dd/MM/yyyy HH:mm"/></td>
                                                <td><b style="color:var(--danger)"><fmt:formatNumber value="${o.finalAmount}" type="number" groupingUsed="true"/>đ</b></td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </div>
        </main>

        <%@ include file="../includes/footer.jsp" %>
        <script src="${pageContext.request.contextPath}/js/main.js"></script>
    </body>
</html>
