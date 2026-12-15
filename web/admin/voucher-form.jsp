
<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<fmt:setLocale value="en_US" scope="page"/>

<!DOCTYPE html>
<html lang="vi">

    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">

        <title>Voucher - SigmaWolf</title>

        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/style.css">

        <!-- CSS cho form voucher -->
        <style>
            .voucher-form {
                display: grid;
                gap: 12px;
                max-width: 680px;
            }

            .voucher-form label {
                display: grid;
                gap: 5px;
            }

            .voucher-form input,
            .voucher-form select,
            .voucher-form textarea {
                padding: 9px;
                border: 1px solid #ccc;
                border-radius: 5px;
                width: 100%;
                box-sizing: border-box;
            }

            .voucher-form input[type="checkbox"] {
                width: auto;
            }
        </style>
    </head>

    <body>

        <!-- Header -->
        <%@ include file="../../includes/icons.jsp" %>
        <%@ include file="../../includes/header.jsp" %>

        <!-- Noi dung chinh -->
        <main class="container main">

            <section class="page-card">

                <!-- Tieu de trang -->
                <h1 class="page-title">
                    ${editing ? 'Sửa voucher' : 'Thêm voucher'}
                </h1>

                <!-- Form them va sua voucher -->
                <form class="voucher-form"
                      method="post"
                      action="${pageContext.request.contextPath}/admin/vouchers">

                    <!-- Xac dinh thao tac them hoac sua -->
                    <input type="hidden"
                           name="action"
                           value="${editing ? 'update' : 'create'}">

                    <!-- Ma bao mat CSRF -->
                    <input type="hidden"
                           name="csrf"
                           value="${sessionScope.voucherCsrf}">

                    <!-- Du lieu an khi sua voucher -->
                    <c:if test="${editing}">

                        <input type="hidden"
                               name="id"
                               value="${voucher.voucherId}">

                        <input type="hidden"
                               name="originalQuantity"
                               value="${voucher.quantity}">

                    </c:if>

                    <!-- Ma voucher -->
                    <label>
                        Mã voucher

                        <input type="text"
                               name="code"
                               required
                               maxlength="50"
                               value="<c:out value='${voucher.code}'/>">
                    </label>

                    <!-- Mo ta voucher -->
                    <label>
                        Mô tả

                        <textarea name="description"
                                  maxlength="255"><c:out value="${voucher.description}"/></textarea>
                    </label>

                    <!-- Loai giam gia -->
                    <label>
                        Loại giảm giá

                        <select name="discountType" id="discountType">

                            <option value="PERCENT"
                                    ${voucher.discountType == 'PERCENT' ? 'selected' : ''}>
                                Phần trăm
                            </option>

                            <option value="FIXED"
                                    ${voucher.discountType == 'FIXED' ? 'selected' : ''}>
                                Số tiền cố định
                            </option>

                        </select>
                    </label>

                    <!-- Dinh dang cac gia tri so -->
                    <fmt:formatNumber
                        var="discount"
                        value="${voucher.discountValue}"
                        groupingUsed="false"
                        maxFractionDigits="2"/>

                    <fmt:formatNumber
                        var="minimum"
                        value="${voucher.minOrderValue}"
                        groupingUsed="false"
                        maxFractionDigits="2"/>

                    <fmt:formatNumber
                        var="maximum"
                        value="${voucher.maxDiscount}"
                        groupingUsed="false"
                        maxFractionDigits="2"/>

                    <!-- Gia tri giam gia -->
                    <label>
                        Giá trị giảm

                        <input type="number"
                               name="discountValue"
                               min="0.01"
                               step="0.01"
                               required
                               value="${editing ? discount : ''}">
                    </label>

                    <!-- Gia tri don hang toi thieu -->
                    <label>
                        Đơn tối thiểu (đ)

                        <input type="number"
                               name="minOrderValue"
                               min="0"
                               step="0.01"
                               required
                               value="${minimum}">
                    </label>

                    <!-- Muc giam gia toi da -->
                    <label>
                        Giảm tối đa (đ), để trống nếu không giới hạn

                        <input type="number"
                               id="maxDiscount"
                               name="maxDiscount"
                               min="0.01"
                               step="0.01"
                               value="${voucher.maxDiscount > 0 ? maximum : ''}">
                    </label>

                    <!-- So luot su dung con lai -->
                    <label>
                        Số lượt còn lại

                        <input type="number"
                               name="quantity"
                               min="0"
                               step="1"
                               required
                               value="${voucher.quantity}">
                    </label>

                    <!-- Dinh dang ngay gio -->
                    <fmt:formatDate
                        var="start"
                        value="${voucher.startDate}"
                        pattern="yyyy-MM-dd'T'HH:mm:ss"/>

                    <fmt:formatDate
                        var="end"
                        value="${voucher.endDate}"
                        pattern="yyyy-MM-dd'T'HH:mm:ss"/>

                    <!-- Ngay bat dau -->
                    <label>
                        Ngày bắt đầu

                        <input type="datetime-local"
                               name="startDate"
                               step="1"
                               required
                               value="${start}">
                    </label>

                    <!-- Ngay ket thuc -->
                    <label>
                        Ngày kết thúc

                        <input type="datetime-local"
                               name="endDate"
                               step="1"
                               required
                               value="${end}">
                    </label>

                    <!-- Trang thai voucher -->
                    <div>
                        <label style="display: inline">

                            <input type="checkbox"
                                   name="status"
                                   value="1"
                                   ${voucher.status ? 'checked' : ''}>

                            Kích hoạt voucher

                        </label>
                    </div>

                    <!-- Cac nut thao tac -->
                    <div>

                        <button class="btn btn--primary"
                                type="submit">
                            Lưu voucher
                        </button>

                        <a class="btn"
                           href="${pageContext.request.contextPath}/admin/vouchers">
                            Quay lại
                        </a>

                    </div>

                </form>

            </section>

        </main>

        <!-- Xu ly loai giam gia -->
        <script>

            const type = document.getElementById('discountType');
            const max = document.getElementById('maxDiscount');

            function sync() {
                max.disabled = type.value === 'FIXED';
            }

            type.addEventListener('change', sync);

            sync();

        </script>

    </body>

</html>
