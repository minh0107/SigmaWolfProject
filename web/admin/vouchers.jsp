<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<jsp:useBean id="now" class="java.util.Date"/>
<c:set var="vForm" value="${not empty editVoucher ? editVoucher : formVoucher}"/>
<c:set var="isEdit" value="${not empty editVoucher}"/>
<!doctype html>
<html lang="vi">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>Quản lý Voucher (Admin) - SigmaWolf</title>
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="../includes/icons.jsp" %>
        <%@ include file="../includes/header.jsp" %>

        <main class="container main">
            <jsp:include page="../includes/admin-nav.jsp">
                <jsp:param name="activeTab" value="vouchers"/>
            </jsp:include>

            <section class="page-card">
                <h1 class="page-title">${isEdit ? 'Chỉnh sửa Voucher' : 'Tạo Voucher mới'}</h1>

                <c:if test="${not empty sessionScope.flashError}">
                    <div class="alert alert--error">${sessionScope.flashError}</div>
                    <c:remove var="flashError" scope="session"/>
                </c:if>
                <c:if test="${not empty sessionScope.flashSuccess}">
                    <div class="alert alert--success">${sessionScope.flashSuccess}</div>
                    <c:remove var="flashSuccess" scope="session"/>
                </c:if>
                <c:if test="${not empty error}"><div class="alert alert--error">${error}</div></c:if>

                    <form action="${pageContext.request.contextPath}/admin/vouchers" method="post" class="form-grid">
                    <input type="hidden" name="action" value="${isEdit ? 'update' : 'create'}">
                    <c:if test="${isEdit}">
                        <input type="hidden" name="voucherId" value="${vForm.voucherId}">
                    </c:if>

                    <div class="form-field">
                        <label for="vCode">Mã Voucher *</label>
                        <input id="vCode" name="code" class="form-control" required maxlength="50"
                               value="<c:out value='${vForm.code}'/>" placeholder="VD: SIGMA100K">
                    </div>

                    <div class="form-field">
                        <label for="vType">Loại giảm giá *</label>
                        <select id="vType" name="discountType" class="form-control" onchange="toggleMaxDiscount()">
                            <option value="PERCENT" ${vForm.discountType == 'PERCENT' ? 'selected' : ''}>Phần trăm (%)</option>
                            <option value="FIXED" ${vForm.discountType != 'PERCENT' ? 'selected' : ''}>Số tiền cố định (VNĐ)</option>
                        </select>
                    </div>

                    <div class="form-field">
                        <label for="vValue">Giá trị giảm *</label>
                        <input id="vValue" name="discountValue" type="number" step="0.01" min="1" class="form-control" required
                               value="${empty vForm ? '' : vForm.discountValue}" placeholder="VD: 10 hoặc 100000">
                    </div>

                    <div class="form-field">
                        <label for="vMin">Đơn tối thiểu (VNĐ)</label>
                        <input id="vMin" name="minOrderValue" type="number" step="1000" min="0" class="form-control"
                               value="${empty vForm ? 0 : vForm.minOrderValue}">
                    </div>

                    <div class="form-field">
                        <label for="vMax">Giảm tối đa (chỉ cho %)</label>
                        <input id="vMax" name="maxDiscount" type="number" step="1000" min="1000" class="form-control"
                               value="${not empty vForm && vForm.maxDiscount > 0 ? vForm.maxDiscount : ''}" placeholder="Để trống nếu không giới hạn">
                    </div>

                    <div class="form-field">
                        <label for="vQty">Số lượt sử dụng *</label>
                        <input id="vQty" name="quantity" type="number" min="0" class="form-control" required
                               value="${empty vForm ? 50 : vForm.quantity}">
                    </div>

                    <c:set var="startVal"><fmt:formatDate value="${vForm.startDate}" pattern="yyyy-MM-dd'T'HH:mm"/></c:set>
                    <c:set var="endVal"><fmt:formatDate value="${vForm.endDate}" pattern="yyyy-MM-dd'T'HH:mm"/></c:set>
                        <div class="form-field">
                            <label for="vStart">Ngày bắt đầu *</label>
                            <input id="vStart" name="startDate" type="datetime-local" class="form-control" required
                                   value="${startVal}">
                    </div>

                    <div class="form-field">
                        <label for="vEnd">Ngày kết thúc *</label>
                        <input id="vEnd" name="endDate" type="datetime-local" class="form-control" required
                               value="${endVal}">
                    </div>

                    <div class="form-field" style="justify-content:center">
                        <label style="display:flex;align-items:center;gap:8px;margin-top:20px;cursor:pointer">
                            <input type="checkbox" name="status" ${empty vForm || vForm.status ? 'checked' : ''}>
                            Kích hoạt ngay
                        </label>
                    </div>

                    <div class="form-field form-field--full">
                        <label for="vDesc">Mô tả chương trình *</label>
                        <input id="vDesc" name="description" class="form-control" required maxlength="255"
                               value="<c:out value='${vForm.description}'/>" placeholder="VD: Giảm 10% tối đa 500.000đ cho đơn từ 5.000.000đ">
                    </div>

                    <div class="form-field form-field--full" style="flex-direction:row;gap:10px;align-items:center">
                        <button type="submit" class="btn btn--primary">${isEdit ? 'Cập nhật Voucher' : 'Thêm Voucher'}</button>
                        <c:if test="${isEdit}">
                            <a href="${pageContext.request.contextPath}/admin/vouchers" class="btn btn--danger">Hủy chỉnh sửa</a>
                        </c:if>
                    </div>
                </form>
            </section>

            <section class="page-card">
                <div style="display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:12px;margin-bottom:16px">
                    <h2 style="margin:0">Danh sách Voucher</h2>
                    <form action="${pageContext.request.contextPath}/admin/vouchers" method="get" style="display:flex;gap:8px;flex-wrap:wrap;align-items:center">
                        <input type="text" name="q" value="<c:out value='${keyword}'/>" placeholder="Tìm mã hoặc mô tả..." class="form-control" style="width:210px;height:36px">
                        <select name="status" onchange="this.form.submit()">
                            <option value="ALL" ${currentStatus == 'ALL' ? 'selected' : ''}>Tất cả</option>
                            <option value="ACTIVE" ${currentStatus == 'ACTIVE' ? 'selected' : ''}>Đang hoạt động</option>
                            <option value="INACTIVE" ${currentStatus == 'INACTIVE' ? 'selected' : ''}>Đã khóa</option>
                            <option value="EXPIRED" ${currentStatus == 'EXPIRED' ? 'selected' : ''}>Đã hết hạn</option>
                        </select>
                        <button type="submit" class="btn btn--primary btn--sm">Lọc</button>
                    </form>
                </div>

                <c:choose>
                    <c:when test="${empty vouchers}">
                        <p class="empty">Không tìm thấy voucher nào.</p>
                    </c:when>
                    <c:otherwise>
                        <div style="overflow-x:auto">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>Mã</th>
                                        <th>Mô tả</th>
                                        <th>Giảm giá</th>
                                        <th>Điều kiện</th>
                                        <th>Lượt dùng</th>
                                        <th>Thời hạn</th>
                                        <th>Trạng thái</th>
                                        <th>Thao tác</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <c:forEach var="v" items="${vouchers}">
                                        <tr>
                                            <td><b><c:out value="${v.code}"/></b></td>
                                            <td style="max-width:220px"><c:out value="${v.description}"/></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${v.discountType == 'PERCENT'}">
                                                        <b><fmt:formatNumber value="${v.discountValue}" maxFractionDigits="2"/>%</b>
                                                        <c:if test="${v.maxDiscount > 0}">
                                                            <div style="font-size:12px;color:var(--muted)">Tối đa <fmt:formatNumber value="${v.maxDiscount}" type="number" groupingUsed="true"/>đ</div>
                                                        </c:if>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <b><fmt:formatNumber value="${v.discountValue}" type="number" groupingUsed="true"/>đ</b>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>Đơn từ <fmt:formatNumber value="${v.minOrderValue}" type="number" groupingUsed="true"/>đ</td>
                                            <td>
                                                Còn: <b>${v.quantity}</b>
                                                <div style="font-size:12px;color:var(--muted)">Đã dùng: ${v.usedCount}</div>
                                            </td>
                                            <td style="font-size:12px">
                                                Từ: <fmt:formatDate value="${v.startDate}" pattern="dd/MM/yyyy HH:mm"/><br>
                                                Đến: <fmt:formatDate value="${v.endDate}" pattern="dd/MM/yyyy HH:mm"/>
                                            </td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${!v.status}">
                                                        <span class="status-badge st-CANCELLED">Đã khóa</span>
                                                    </c:when>
                                                    <c:when test="${v.endDate.time < now.time}">
                                                        <span class="status-badge st-PENDING">Hết hạn</span>
                                                    </c:when>
                                                    <c:when test="${v.startDate.time > now.time}">
                                                        <span class="status-badge st-CONFIRMED">Sắp diễn ra</span>
                                                    </c:when>
                                                    <c:when test="${v.quantity <= 0}">
                                                        <span class="status-badge st-PENDING">Hết lượt</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="status-badge st-COMPLETED">Đang chạy</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>
                                            <td>
                                                <div style="display:flex;gap:6px;flex-wrap:wrap">
                                                    <a href="${pageContext.request.contextPath}/admin/vouchers?action=edit&id=${v.voucherId}"
                                                       class="btn btn--primary btn--sm">Sửa</a>
                                                    <form action="${pageContext.request.contextPath}/admin/vouchers" method="post">
                                                        <input type="hidden" name="action" value="toggleStatus">
                                                        <input type="hidden" name="voucherId" value="${v.voucherId}">
                                                        <button type="submit" class="btn btn--accent btn--sm">${v.status ? 'Khóa' : 'Mở'}</button>
                                                    </form>
                                                    <form action="${pageContext.request.contextPath}/admin/vouchers" method="post"
                                                          onsubmit="return confirm('Voucher chưa sử dụng sẽ bị xóa. Voucher đã sử dụng sẽ bị khóa. Bạn có muốn tiếp tục không?');">
                                                        <input type="hidden" name="action" value="delete">
                                                        <input type="hidden" name="voucherId" value="${v.voucherId}">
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
        <script>
                                                              function toggleMaxDiscount() {
                                                                  var type = document.getElementById('vType').value;
                                                                  var maxInput = document.getElementById('vMax');
                                                                  maxInput.disabled = (type !== 'PERCENT');
                                                                  if (type !== 'PERCENT') {
                                                                      maxInput.value = '';
                                                                  }
                                                              }
                                                              toggleMaxDiscount();
        </script>
    </body>
</html>
