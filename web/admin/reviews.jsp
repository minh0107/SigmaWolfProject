<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Quản lý đánh giá sản phẩm (Admin) - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="../includes/icons.jsp" %>
        <%@ include file="../includes/header.jsp" %>

        <main class="container main">
            <jsp:include page="../includes/admin-nav.jsp">
                <jsp:param name="activeTab" value="reviews"/>
            </jsp:include>

            <c:if test="${not empty editingReview}">
                <section class="page-card">
                    <h2 class="page-title">Chỉnh sửa đánh giá #${editingReview.reviewId} — <c:out value="${editingReview.productName}"/></h2>
                    <form action="${pageContext.request.contextPath}/admin/reviews" method="post" class="form-grid">
                        <input type="hidden" name="action" value="update">
                        <input type="hidden" name="reviewId" value="${editingReview.reviewId}">
                        <input type="hidden" name="filterQ" value="<c:out value='${keyword}'/>">
                        <input type="hidden" name="filterRating" value="${selectedRating}">
                        <input type="hidden" name="filterStatus" value="${currentStatus}">

                        <div class="form-field">
                            <label for="editRating">Số sao *</label>
                            <select id="editRating" name="rating" class="form-control">
                                <c:forEach begin="1" end="5" var="s">
                                    <option value="${s}" ${editingReview.rating == s ? 'selected' : ''}>${s} sao</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-field form-field--full">
                            <label for="editComment">Nội dung đánh giá *</label>
                            <textarea id="editComment" name="comment" class="form-control" maxlength="1000" required><c:out value="${editingReview.comment}"/></textarea>
                        </div>
                        <div class="form-field form-field--full" style="flex-direction:row;gap:8px">
                            <button type="submit" class="btn btn--primary btn--sm">Lưu thay đổi</button>
                            <a href="${pageContext.request.contextPath}/admin/reviews" class="btn btn--danger btn--sm">Hủy</a>
                        </div>
                    </form>
                </section>
            </c:if>

            <section class="page-card">
                <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-bottom:16px">
                    <h1 class="page-title" style="margin:0">Quản lý đánh giá sản phẩm (Admin)</h1>
                    <form action="${pageContext.request.contextPath}/admin/reviews" method="get" style="display:flex;gap:8px;flex-wrap:wrap;align-items:center">
                        <input type="text" name="q" value="<c:out value='${keyword}'/>" placeholder="Tìm sản phẩm, nội dung, khách..." class="form-control" style="width:220px;height:36px">
                        <select name="rating" onchange="this.form.submit()">
                            <option value="0" ${selectedRating == 0 ? 'selected' : ''}>Tất cả sao</option>
                            <c:forEach begin="1" end="5" var="s">
                                <option value="${s}" ${selectedRating == s ? 'selected' : ''}>${s} sao</option>
                            </c:forEach>
                        </select>
                        <select name="status" onchange="this.form.submit()">
                            <option value="ALL" ${currentStatus == 'ALL' ? 'selected' : ''}>Tất cả trạng thái</option>
                            <option value="VISIBLE" ${currentStatus == 'VISIBLE' ? 'selected' : ''}>Đang hiển thị</option>
                            <option value="HIDDEN" ${currentStatus == 'HIDDEN' ? 'selected' : ''}>Đã ẩn</option>
                        </select>
                        <button type="submit" class="btn btn--primary btn--sm">Lọc</button>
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

                <c:choose>
                    <c:when test="${empty reviews}">
                        <p class="empty">Không có đánh giá nào phù hợp.</p>
                    </c:when>
                    <c:otherwise>
                        <div style="overflow-x:auto">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>Sản phẩm</th>
                                        <th>Khách hàng</th>
                                        <th>Số sao</th>
                                        <th>Nội dung</th>
                                        <th>Ngày tạo</th>
                                        <th>Trạng thái</th>
                                        <th>Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="r" items="${reviews}">
                                        <tr>
                                            <td><b>#${r.reviewId}</b></td>
                                            <td>
                                                <a class="link" href="${pageContext.request.contextPath}/reviews?productId=${r.productId}">
                                                    <b><c:out value="${r.productName}"/></b>
                                                </a>
                                                <div style="font-size:12px;color:var(--muted)"><c:out value="${r.productColor}"/> / <c:out value="${r.productStorage}"/></div>
                                            </td>
                                            <td>
                                                <c:out value="${r.reviewerName}"/>
                                                <c:if test="${not empty r.orderId}">
                                                    <div style="font-size:12px;color:var(--muted)">Đơn #${r.orderId}</div>
                                                </c:if>
                                            </td>
                                            <td><span class="star-text">${r.rating} ★</span></td>
                                            <td style="max-width:280px"><c:out value="${r.comment}"/></td>
                                            <td style="font-size:12px">
                                                <fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                            </td>
                                            <td>
                                                <span class="status-badge ${r.status ? 'st-COMPLETED' : 'st-CANCELLED'}">
                                                    ${r.status ? 'Hiển thị' : 'Đã ẩn'}
                                                </span>
                                            </td>
                                            <td>
                                                <div style="display:flex;gap:6px;flex-wrap:wrap">
                                                    <a href="${pageContext.request.contextPath}/admin/reviews?editId=${r.reviewId}&q=<c:out value='${keyword}'/>&rating=${selectedRating}&status=${currentStatus}"
                                                       class="btn btn--primary btn--sm">Sửa</a>
                                                    <form action="${pageContext.request.contextPath}/admin/reviews" method="post">
                                                        <input type="hidden" name="action" value="toggleStatus">
                                                        <input type="hidden" name="reviewId" value="${r.reviewId}">
                                                        <input type="hidden" name="filterQ" value="<c:out value='${keyword}'/>">
                                                        <input type="hidden" name="filterRating" value="${selectedRating}">
                                                        <input type="hidden" name="filterStatus" value="${currentStatus}">
                                                        <button type="submit" class="btn btn--accent btn--sm">${r.status ? 'Ẩn' : 'Hiện'}</button>
                                                    </form>
                                                    <form action="${pageContext.request.contextPath}/admin/reviews" method="post"
                                                          onsubmit="return confirm('Xóa vĩnh viễn đánh giá #${r.reviewId}?');">
                                                        <input type="hidden" name="action" value="delete">
                                                        <input type="hidden" name="reviewId" value="${r.reviewId}">
                                                        <input type="hidden" name="filterQ" value="<c:out value='${keyword}'/>">
                                                        <input type="hidden" name="filterRating" value="${selectedRating}">
                                                        <input type="hidden" name="filterStatus" value="${currentStatus}">
                                                        <button type="submit" class="btn btn--danger btn--sm">Xóa</button>
                                                    </form>
                                                </div>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </main>

        <%@ include file="../includes/footer.jsp" %>
        <script src="${pageContext.request.contextPath}/js/main.js"></script>
    </body>
</html>
