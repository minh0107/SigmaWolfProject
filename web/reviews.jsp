<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<!doctype html>
<html lang="vi">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Đánh giá sản phẩm - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="includes/icons.jsp" %>
        <%@ include file="includes/header.jsp" %>

        <main class="container main">
            <c:if test="${not empty sessionScope.flashError}">
                <div class="alert alert--error">${sessionScope.flashError}</div>
                <c:remove var="flashError" scope="session"/>
            </c:if>
            <c:if test="${not empty sessionScope.flashSuccess}">
                <div class="alert alert--success">${sessionScope.flashSuccess}</div>
                <c:remove var="flashSuccess" scope="session"/>
            </c:if>
            <c:if test="${not empty error}"><div class="alert alert--error">${error}</div></c:if>

            <c:if test="${not empty selectedProduct}">
                <section class="page-card">
                    <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-bottom:16px">
                        <div>
                            <h1 class="page-title" style="margin:0">Đánh giá: <c:out value="${selectedProduct.productName}"/></h1>
                            <p style="color:var(--muted);font-size:13px;margin:4px 0 0 14px">
                                Phân loại: <c:out value="${selectedProduct.color}"/> / <c:out value="${selectedProduct.storage}"/>
                            </p>
                        </div>
                        <a href="${pageContext.request.contextPath}/reviews" class="link">← Tất cả đánh giá</a>
                    </div>

                    <div class="checkout-grid" style="margin-bottom:20px">
                        <div style="padding:16px;border:1px solid var(--border);border-radius:var(--radius-btn);background:#fafcff">
                            <div style="display:flex;align-items:center;gap:20px;flex-wrap:wrap">
                                <div style="text-align:center;min-width:110px">
                                    <div style="font-size:36px;font-weight:800;color:var(--star)">
                                        <fmt:formatNumber value="${averageRating}" maxFractionDigits="1" minFractionDigits="1"/>
                                    </div>
                                    <div class="star-text">★★★★★</div>
                                    <div style="font-size:12px;color:var(--muted)">${totalReviews} đánh giá</div>
                                </div>
                                <div style="flex:1;min-width:200px">
                                    <c:forEach var="entry" items="${ratingBreakdown}">
                                        <c:set var="pct" value="${totalReviews > 0 ? (entry.value * 100 / totalReviews) : 0}"/>
                                        <div class="rating-bar-row">
                                            <span style="width:28px">${entry.key} ★</span>
                                            <div class="rating-bar-track">
                                                <div class="rating-bar-fill" style="width:${pct}%"></div>
                                            </div>
                                            <span style="width:28px;text-align:right;color:var(--muted)">${entry.value}</span>
                                        </div>
                                    </c:forEach>
                                </div>
                            </div>
                        </div>

                        <div style="padding:16px;border:1px solid var(--border);border-radius:var(--radius-btn)">
                            <c:choose>
                                <c:when test="${empty sessionScope.userId}">
                                    <p style="color:var(--muted)">Vui lòng đăng nhập để kiểm tra lịch sử mua hàng và gửi đánh giá sản phẩm.</p>
                                </c:when>
                                <c:when test="${canReviewProduct}">
                                    <h3 style="margin-bottom:8px">Viết đánh giá của bạn</h3>
                                    <form action="${pageContext.request.contextPath}/reviews" method="post">
                                        <input type="hidden" name="action" value="create">
                                        <input type="hidden" name="productId" value="${selectedProduct.productId}">
                                        <div style="margin-bottom:8px">
                                            <div class="star-picker">
                                                <input type="radio" id="r5" name="rating" value="5" checked><label for="r5" title="5 sao">★</label>
                                                <input type="radio" id="r4" name="rating" value="4"><label for="r4" title="4 sao">★</label>
                                                <input type="radio" id="r3" name="rating" value="3"><label for="r3" title="3 sao">★</label>
                                                <input type="radio" id="r2" name="rating" value="2"><label for="r2" title="2 sao">★</label>
                                                <input type="radio" id="r1" name="rating" value="1"><label for="r1" title="1 sao">★</label>
                                            </div>
                                        </div>
                                        <textarea name="comment" class="form-control" style="width:100%;margin-bottom:10px"
                                                  maxlength="1000" required placeholder="Chia sẻ trải nghiệm của bạn về sản phẩm..."></textarea>
                                        <button type="submit" class="btn btn--primary">Gửi đánh giá</button>
                                    </form>
                                </c:when>
                                <c:when test="${not empty userProductReview}">
                                    <h3 style="margin-bottom:8px">Đánh giá của bạn (Đã xác thực mua hàng)</h3>
                                    <form action="${pageContext.request.contextPath}/reviews" method="post">
                                        <input type="hidden" name="action" value="update">
                                        <input type="hidden" name="reviewId" value="${userProductReview.reviewId}">
                                        <input type="hidden" name="productId" value="${selectedProduct.productId}">
                                        <div style="margin-bottom:8px">
                                            <div class="star-picker">
                                                <input type="radio" id="u5" name="rating" value="5" ${userProductReview.rating == 5 ? 'checked' : ''}><label for="u5">★</label>
                                                <input type="radio" id="u4" name="rating" value="4" ${userProductReview.rating == 4 ? 'checked' : ''}><label for="u4">★</label>
                                                <input type="radio" id="u3" name="rating" value="3" ${userProductReview.rating == 3 ? 'checked' : ''}><label for="u3">★</label>
                                                <input type="radio" id="u2" name="rating" value="2" ${userProductReview.rating == 2 ? 'checked' : ''}><label for="u2">★</label>
                                                <input type="radio" id="u1" name="rating" value="1" ${userProductReview.rating == 1 ? 'checked' : ''}><label for="u1">★</label>
                                            </div>
                                        </div>
                                        <textarea name="comment" class="form-control" style="width:100%;margin-bottom:10px"
                                                  maxlength="1000" required><c:out value="${userProductReview.comment}"/></textarea>
                                        <div style="display:flex;gap:8px">
                                            <button type="submit" class="btn btn--primary btn--sm">Lưu chỉnh sửa</button>
                                        </div>
                                    </form>
                                    <form action="${pageContext.request.contextPath}/reviews" method="post" style="margin-top:8px"
                                          onsubmit="return confirm('Xóa đánh giá của bạn?');">
                                        <input type="hidden" name="action" value="delete">
                                        <input type="hidden" name="reviewId" value="${userProductReview.reviewId}">
                                        <input type="hidden" name="productId" value="${selectedProduct.productId}">
                                        <button type="submit" class="btn btn--danger btn--sm">Xóa đánh giá</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <p style="color:var(--muted)">
                                        Bạn chỉ có thể đánh giá sau khi đã mua sản phẩm này và đơn hàng chuyển sang trạng thái <b>COMPLETED</b>.
                                    </p>
                                    <a href="${pageContext.request.contextPath}/orders" class="link" style="margin-top:8px">Kiểm tra đơn hàng của bạn →</a>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <h2 style="margin-bottom:12px">Nhận xét từ khách hàng (${totalReviews})</h2>
                    <c:choose>
                        <c:when test="${empty productReviews}">
                            <p class="empty">Chưa có đánh giá nào cho sản phẩm này.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="review-list">
                                <c:forEach var="r" items="${productReviews}">
                                    <article class="review-item">
                                        <div class="review-item__head">
                                            <div>
                                                <b><c:out value="${r.reviewerName}"/></b>
                                                <span style="margin-left:8px;color:#0ca58b;font-size:12px;font-weight:600">✓ Đã mua hàng</span>
                                            </div>
                                            <span style="color:var(--muted);font-size:12px">
                                                <fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                                <c:if test="${not empty r.updatedAt}"> (đã sửa)</c:if>
                                            </span>
                                        </div>
                                        <div class="star-text" style="margin-bottom:6px">
                                            <c:forEach begin="1" end="${r.rating}">★</c:forEach><c:if test="${r.rating < 5}"><c:forEach begin="${r.rating + 1}" end="5"><span style="color:#cbd5e1">★</span></c:forEach></c:if>
                                        </div>
                                        <p><c:out value="${r.comment}"/></p>
                                    </article>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:if>

            <c:if test="${not empty sessionScope.userId}">
                <c:if test="${not empty editingReview}">
                    <section class="page-card">
                        <h2 class="page-title">Chỉnh sửa đánh giá: <c:out value="${editingReview.productName}"/></h2>
                        <form action="${pageContext.request.contextPath}/reviews" method="post">
                            <input type="hidden" name="action" value="update">
                            <input type="hidden" name="reviewId" value="${editingReview.reviewId}">
                            <div style="margin-bottom:8px">
                                <div class="star-picker">
                                    <input type="radio" id="e5" name="rating" value="5" ${editingReview.rating == 5 ? 'checked' : ''}><label for="e5">★</label>
                                    <input type="radio" id="e4" name="rating" value="4" ${editingReview.rating == 4 ? 'checked' : ''}><label for="e4">★</label>
                                    <input type="radio" id="e3" name="rating" value="3" ${editingReview.rating == 3 ? 'checked' : ''}><label for="e3">★</label>
                                    <input type="radio" id="e2" name="rating" value="2" ${editingReview.rating == 2 ? 'checked' : ''}><label for="e2">★</label>
                                    <input type="radio" id="e1" name="rating" value="1" ${editingReview.rating == 1 ? 'checked' : ''}><label for="e1">★</label>
                                </div>
                            </div>
                            <textarea name="comment" class="form-control" style="width:100%;margin-bottom:10px"
                                      maxlength="1000" required><c:out value="${editingReview.comment}"/></textarea>
                            <div style="display:flex;gap:8px">
                                <button type="submit" class="btn btn--primary btn--sm">Lưu thay đổi</button>
                                <a href="${pageContext.request.contextPath}/reviews" class="btn btn--danger btn--sm">Hủy</a>
                            </div>
                        </form>
                    </section>
                </c:if>

                <section class="page-card">
                    <h2 class="page-title">Sản phẩm bạn đã mua (Đơn hàng hoàn thành)</h2>
                    <c:choose>
                        <c:when test="${empty purchasedProducts}">
                            <p class="empty">Bạn chưa có sản phẩm nào từ đơn hàng hoàn thành để đánh giá.</p>
                        </c:when>
                        <c:otherwise>
                            <div style="overflow-x:auto">
                                <table class="data-table">
                                    <thead>
                                        <tr><th>Sản phẩm</th><th>Phân loại</th><th>Đơn hàng</th><th>Trạng thái đánh giá</th><th>Thao tác</th></tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach var="pp" items="${purchasedProducts}">
                                            <tr>
                                                <td><b><c:out value="${pp.productName}"/></b></td>
                                                <td><c:out value="${pp.color}"/> / <c:out value="${pp.storage}"/></td>
                                                <td>
                                                    <a class="link" href="${pageContext.request.contextPath}/orders?action=detail&id=${pp.orderId}">#${pp.orderId}</a>
                                                </td>
                                                <td>
                                                    <c:choose>
                                                        <c:when test="${not empty pp.existingReview}">
                                                            <span class="star-text">${pp.existingReview.rating} ★</span>
                                                            <small style="color:var(--muted)">Đã đánh giá</small>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <span style="color:var(--primary);font-weight:600">Chưa đánh giá</span>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </td>
                                                <td>
                                                    <a class="btn btn--primary btn--sm"
                                                       href="${pageContext.request.contextPath}/reviews?productId=${pp.productId}">
                                                        ${not empty pp.existingReview ? 'Xem / Sửa' : 'Đánh giá ngay'}
                                                    </a>
                                                </td>
                                            </tr>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>

                <section class="page-card">
                    <h2 class="page-title">Đánh giá của tôi</h2>
                    <c:choose>
                        <c:when test="${empty myReviews}">
                            <p class="empty">Bạn chưa gửi đánh giá nào.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="review-list">
                                <c:forEach var="r" items="${myReviews}">
                                    <article class="review-item">
                                        <div class="review-item__head">
                                            <div>
                                                <a class="link" href="${pageContext.request.contextPath}/reviews?productId=${r.productId}">
                                                    <b><c:out value="${r.productName}"/></b>
                                                </a>
                                                <span class="star-text" style="margin-left:8px">${r.rating} ★</span>
                                                <c:if test="${!r.status}">
                                                    <span style="margin-left:6px;color:var(--danger);font-size:12px">[Đang bị ẩn bởi Admin]</span>
                                                </c:if>
                                            </div>
                                            <div style="display:flex;gap:6px">
                                                <a href="${pageContext.request.contextPath}/reviews?editId=${r.reviewId}" class="btn btn--primary btn--sm">Sửa</a>
                                                <form action="${pageContext.request.contextPath}/reviews" method="post"
                                                      onsubmit="return confirm('Xóa đánh giá này?');">
                                                    <input type="hidden" name="action" value="delete">
                                                    <input type="hidden" name="reviewId" value="${r.reviewId}">
                                                    <button type="submit" class="btn btn--danger btn--sm">Xóa</button>
                                                </form>
                                            </div>
                                        </div>
                                        <p><c:out value="${r.comment}"/></p>
                                    </article>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:if>

            <c:if test="${empty selectedProduct}">
                <section class="page-card">
                    <h1 class="page-title">Đánh giá mới nhất từ khách hàng</h1>
                    <c:choose>
                        <c:when test="${empty recentReviews}">
                            <p class="empty">Chưa có đánh giá sản phẩm nào trong hệ thống.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="review-list">
                                <c:forEach var="r" items="${recentReviews}">
                                    <article class="review-item">
                                        <div class="review-item__head">
                                            <div>
                                                <b><c:out value="${r.reviewerName}"/></b>
                                                <span style="color:var(--muted);font-size:12px"> đã đánh giá </span>
                                                <a class="link" href="${pageContext.request.contextPath}/reviews?productId=${r.productId}">
                                                    <c:out value="${r.productName}"/>
                                                </a>
                                            </div>
                                            <span style="color:var(--muted);font-size:12px">
                                                <fmt:formatDate value="${r.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                            </span>
                                        </div>
                                        <div class="star-text" style="margin-bottom:6px">
                                            <c:forEach begin="1" end="${r.rating}">★</c:forEach><c:if test="${r.rating < 5}"><c:forEach begin="${r.rating + 1}" end="5"><span style="color:#cbd5e1">★</span></c:forEach></c:if>
                                        </div>
                                        <p><c:out value="${r.comment}"/></p>
                                    </article>
                                </c:forEach>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:if>
        </main>

        <%@ include file="includes/footer.jsp" %>
        <script src="${pageContext.request.contextPath}/js/main.js"></script>
    </body>
</html>
