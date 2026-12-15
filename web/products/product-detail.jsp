<%--
 Date: 13/12/2026
 Author: MinhTQ
 Description: Chi tiet san pham cho nguoi dung
 --%>


<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>
        <c:out value="${product.productName}"/> - SigmaWolf
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .detail-container {
            padding: 30px 0 60px;
        }

        .breadcrumb {
            display: flex;
            gap: 9px;
            flex-wrap: wrap;
            color: #718096;
            font-size: 13px;
            margin-bottom: 25px;
        }

        .breadcrumb a {
            color: #0878bf;
            text-decoration: none;
        }

        .detail-main {
            display: grid;
            grid-template-columns: minmax(0, 1.05fr)
                                   minmax(0, 0.95fr);
            gap: 45px;
            align-items: start;
        }

        .gallery-main {
            background: #f5f7fa;
            border-radius: 14px;
            height: 450px;
            display: flex;
            align-items: center;
            justify-content: center;
            overflow: hidden;
        }

        .gallery-main img {
            width: 100%;
            height: 100%;
            object-fit: contain;
        }

        .gallery-thumbnails {
            display: flex;
            gap: 12px;
            margin-top: 15px;
            flex-wrap: wrap;
        }

        .gallery-thumb {
            width: 82px;
            height: 82px;
            padding: 5px;
            background: white;
            border: 1px solid #dce3eb;
            border-radius: 8px;
            cursor: pointer;
        }

        .gallery-thumb.active {
            border: 2px solid #0878bf;
        }

        .gallery-thumb img {
            width: 100%;
            height: 100%;
            object-fit: contain;
        }

        .detail-brand {
            color: #718096;
            font-size: 14px;
            margin-bottom: 8px;
        }

        .detail-title {
            font-size: 30px;
            line-height: 1.35;
            margin-bottom: 12px;
            color: #173353;
        }

        .detail-category {
            display: inline-block;
            padding: 6px 12px;
            background: #edf5fb;
            color: #0878bf;
            border-radius: 20px;
            font-size: 13px;
            margin-bottom: 18px;
        }

        .detail-price {
            background: #f5f8fb;
            padding: 18px;
            border-radius: 10px;
            margin-bottom: 22px;
        }

        .detail-current-price {
            color: #dc3545;
            font-size: 28px;
            font-weight: 800;
        }

        .detail-old-price {
            color: #8994a3;
            text-decoration: line-through;
            margin-left: 10px;
        }

        .detail-option {
            margin-bottom: 22px;
        }

        .detail-option h3 {
            font-size: 15px;
            margin-bottom: 12px;
        }

        .option-list {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
        }

        .option-item {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            min-height: 42px;
            padding: 9px 16px;
            border: 1px solid #dce3eb;
            border-radius: 8px;
            text-decoration: none;
            color: #173353;
            background: white;
            font-size: 14px;
            transition: 0.2s;
        }

        .option-item:hover {
            border-color: #0878bf;
            color: #0878bf;
        }

        .option-item.selected {
            border: 2px solid #0878bf;
            background: #edf7fd;
            color: #0878bf;
            font-weight: bold;
        }

        .detail-stock {
            margin-bottom: 22px;
            padding: 12px 15px;
            background: #f5f8fb;
            border-radius: 8px;
            font-size: 14px;
        }

        .stock-available {
            color: #198754;
            font-weight: bold;
        }

        .stock-unavailable {
            color: #dc3545;
            font-weight: bold;
        }

        .detail-description {
            margin-top: 40px;
            padding: 25px;
            background: white;
            border: 1px solid #e3e9f1;
            border-radius: 12px;
        }

        .detail-description h2 {
            font-size: 21px;
            margin-bottom: 18px;
        }

        .description-content {
            white-space: pre-line;
            line-height: 1.8;
            color: #465568;
            overflow-wrap: anywhere;
        }

        .detail-back {
            display: inline-block;
            margin-top: 25px;
            color: #0878bf;
            text-decoration: none;
        }

        @media(max-width: 850px) {
            .detail-main {
                grid-template-columns: 1fr;
                gap: 25px;
            }

            .gallery-main {
                height: 350px;
            }

            .detail-title {
                font-size: 24px;
            }
        }

        .specification-section {
            margin-top: 40px;
            padding: 28px;
            background: white;
            border: 1px solid #e3e9f1;
            border-radius: 12px;
        }

        .specification-section h2 {
            font-size: 23px;
            color: #173353;
            margin-bottom: 25px;
        }

        .specification-group {
            margin-bottom: 28px;
        }

        .specification-group:last-child {
            margin-bottom: 0;
        }

        .specification-group h3 {
            font-size: 17px;
            color: #173353;
            padding: 12px 15px;
            background: #edf5fb;
            border-left: 4px solid #0878bf;
            border-radius: 5px;
            margin-bottom: 10px;
        }

        .specification-table {
            width: 100%;
            border-collapse: collapse;
        }

        .specification-table tr {
            border-bottom: 1px solid #edf0f4;
        }

        .specification-table tr:last-child {
            border-bottom: none;
        }

        .specification-table td {
            padding: 13px 16px;
            vertical-align: top;
            line-height: 1.6;
        }

        .specification-table td:first-child {
            width: 30%;
            color: #64748b;
            font-weight: 500;
        }

        .specification-table td:last-child {
            color: #24364b;
        }

        
        .specification-feature td {
            padding: 13px 16px;
            color: #465568;
            line-height: 1.6;
        }

        
        .specification-feature td::before {
            content: "•";
            display: inline-block;
            color: #0878bf;
            font-size: 18px;
            margin-right: 10px;
        }


        @media(max-width: 650px) {

            .specification-section {
                padding: 16px;
            }

            .specification-table td {
                padding: 10px;
            }

            .specification-table td:first-child {
                width: 40%;
            }
        }

    
/* ===== SIGMAWOLF PURCHASE AREA ===== */

.detail-purchase {
    margin-top: 24px;
    padding: 22px;
    background: #ffffff;
    border: 1px solid #e5eaf0;
    border-radius: 12px;
    box-shadow: 0 3px 12px rgba(23, 51, 83, 0.04);
}

.detail-purchase h3 {
    font-size: 16px;
    font-weight: 700;
    color: #173353;
    margin: 0 0 15px;
}

/* Quantity */
.quantity-control {
    display: flex;
    align-items: center;
    gap: 9px;
    margin-bottom: 20px;
    flex-wrap: wrap;
}

.quantity-control button {
    width: 42px;
    height: 42px;
    border: 1px solid #dce3eb;
    border-radius: 8px;
    background: #ffffff;
    color: #173353;
    font-size: 20px;
    font-weight: 500;
    cursor: pointer;
    transition: all 0.2s ease;
}

.quantity-control button:hover:not(:disabled) {
    border-color: #0878bf;
    color: #0878bf;
    background: #f0f8fd;
}

.quantity-control input {
    width: 75px;
    height: 42px;
    border: 1px solid #dce3eb;
    border-radius: 8px;
    text-align: center;
    color: #173353;
    font-size: 16px;
    font-weight: 600;
    outline: none;
}

.quantity-control input:focus {
    border-color: #0878bf;
}

.quantity-control span {
    color: #718096;
    font-size: 12px;
    margin-left: 3px;
}

/* Purchase buttons */
.purchase-actions {
    display: flex;
    flex-direction: column;
    gap: 11px;
}

.purchase-actions form {
    width: 100%;
    margin: 0;
}

.purchase-actions button {
    width: 100%;
    min-height: 50px;
    border-radius: 9px;
    font-size: 15px;
    font-weight: 700;
    cursor: pointer;
    transition: all 0.2s ease;
}

/* Buy now - Red */
.btn-buy-now {
    background: #d70018;
    border: 1px solid #d70018;
    color: #ffffff;
    letter-spacing: 0.3px;
}

.btn-buy-now:hover:not(:disabled) {
    background: #b90015;
    border-color: #b90015;
    box-shadow: 0 4px 12px rgba(215, 0, 24, 0.18);
    transform: translateY(-1px);
}

.btn-buy-now::after {
    content: "Giao hàng tận nơi - Thanh toán COD";
    display: block;
    font-size: 11px;
    font-weight: 400;
    margin-top: 3px;
    letter-spacing: 0;
}

/* Add to cart - Blue outline */
.btn-add-cart {
    background: #ffffff;
    border: 1.5px solid #0878bf;
    color: #0878bf;
}

.btn-add-cart:hover:not(:disabled) {
    background: #edf7fd;
    border-color: #06669f;
    color: #06669f;
}

/* Disabled */
.purchase-actions button:disabled,
.quantity-control button:disabled {
    opacity: 0.45;
    cursor: not-allowed;
    transform: none;
    box-shadow: none;
}

/* Responsive */
@media(max-width: 500px) {
    .detail-purchase {
        padding: 16px;
    }

    .quantity-control {
        gap: 7px;
    }

    .quantity-control span {
        width: 100%;
        margin-left: 0;
    }
}

    </style>
</head>

<body>

<%@ include file="../includes/icons.jsp" %>
<%@ include file="../includes/header.jsp" %>

<main class="container detail-container">

    <!-- Breadcrumb -->
    <div class="breadcrumb">

        <a href="${pageContext.request.contextPath}/">
            Trang chủ
        </a>

        <span>/</span>

        <a href="${pageContext.request.contextPath}/products">
            Điện thoại
        </a>

        <span>/</span>

        <span>
            <c:out value="${product.productName}"/>
        </span>

    </div>


    <div class="detail-main">

        <!-- KHU VUC HINH ANH -->
        <section class="detail-gallery">

            <div class="gallery-main">

                <c:choose>

                    <c:when test="${not empty product.imageUrl}">

                        <img id="mainProductImage"
                             src="${pageContext.request.contextPath}/${product.imageUrl}"
                             alt="<c:out value='${product.productName}'/>">

                    </c:when>

                    <c:when test="${not empty images}">

                        <img id="mainProductImage"
                             src="${pageContext.request.contextPath}/${images[0].imageUrl}"
                             alt="Product">

                    </c:when>

                    <c:otherwise>

                        <span>Chưa có hình ảnh</span>

                    </c:otherwise>

                </c:choose>

            </div>




        <div class="gallery-thumbnails">

            <c:choose>

                <%-- Co anh dai dien --%>
                <c:when test="${not empty product.imageUrl}">

                    <button type="button"
                            class="gallery-thumb active"
                            onclick="changeProductImage(this,
                            '${pageContext.request.contextPath}/${product.imageUrl}')">

                        <img
                            src="${pageContext.request.contextPath}/${product.imageUrl}"
                            alt="Ảnh đại diện">

                    </button>

                    <c:forEach var="image" items="${images}">

                        <c:if test="${image.imageUrl ne product.imageUrl}">

                            <button type="button"
                                    class="gallery-thumb"
                                    onclick="changeProductImage(this,
                                    '${pageContext.request.contextPath}/${image.imageUrl}')">

                                <img
                                    src="${pageContext.request.contextPath}/${image.imageUrl}"
                                    alt="Ảnh sản phẩm">

                            </button>

                        </c:if>

                    </c:forEach>

                </c:when>

                <%-- Khong co anh dai dien --%>
                <c:when test="${not empty images}">

                    <c:forEach var="image"
                               items="${images}"
                               varStatus="loop">

                        <button type="button"
                                class="gallery-thumb ${loop.first ? 'active' : ''}"
                                onclick="changeProductImage(this,
                                '${pageContext.request.contextPath}/${image.imageUrl}')">

                            <img
                                src="${pageContext.request.contextPath}/${image.imageUrl}"
                                alt="Ảnh sản phẩm">

                        </button>

                    </c:forEach>

                </c:when>

            </c:choose>

        </div>



        </section>

        <!-- THONG TIN SAN PHAM -->
        <section class="detail-information">

            <div class="detail-brand">
                <c:out value="${product.brandName}"/>
            </div>

            <h1 class="detail-title">
                <c:out value="${product.productName}"/>
            </h1>

            <span class="detail-category">
                <c:out value="${product.categoryName}"/>
            </span>


            <!-- Gia -->
            <div class="detail-price">

                <div class="detail-current-price">

                    <fmt:formatNumber
                        value="${product.price}"
                        pattern="#,##0"/>đ

                </div>

                <c:if test="${not empty product.originalPrice
                             and product.originalPrice > product.price}">

                    <span class="detail-old-price">

                        <fmt:formatNumber
                            value="${product.originalPrice}"
                            pattern="#,##0"/>đ

                    </span>

                </c:if>

            </div>


            <!-- Dung luong -->
            <div class="detail-option">

                <h3>Dung lượng</h3>

                <div class="option-list">

                    <c:forEach var="storage"
                               items="${storageVariants}">

                        <a class="option-item
                           ${storage.storage == product.storage ? 'selected' : ''}"

                           href="${pageContext.request.contextPath}/products/detail?id=${storage.productId}&color=${product.color}">

                            <c:out value="${storage.storage}"/>

                        </a>

                    </c:forEach>

                </div>

            </div>


            <!-- Mau sac -->
            <div class="detail-option">

                <h3>Màu sắc</h3>

                <div class="option-list">

                    <c:forEach var="variant"
                               items="${colorVariants}">

                        <a class="option-item
                           ${variant.color == product.color ? 'selected' : ''}"

                           href="${pageContext.request.contextPath}/products/detail?id=${variant.productId}">

                            <c:out value="${variant.color}"/>

                        </a>

                    </c:forEach>

                </div>

            </div>


            <!-- Ton kho -->
            <div class="detail-stock">

                <c:choose>

                    <c:when test="${product.stockQuantity > 0}">

                        <span class="stock-available">
                            Còn hàng
                        </span>

                        <span>
                            – Còn ${product.stockQuantity} sản phẩm
                        </span>

                    </c:when>

                    <c:otherwise>

                        <span class="stock-unavailable">
                            Tạm hết hàng
                        </span>

                    </c:otherwise>

                </c:choose>

            </div>


            <!-- Thong tin bien the -->
            <div style="font-size:14px;color:#64748b;line-height:1.8;">

                <div>
                    Màu sắc:
                    <strong>
                        <c:out value="${product.color}"/>
                    </strong>
                </div>

                <div>
                    Dung lượng:
                    <strong>
                        <c:out value="${product.storage}"/>
                    </strong>
                </div>

                <div>
                    Mã sản phẩm:
                    <strong>${product.productId}</strong>
                </div>

            </div>
            
                <!-- KHU VUC MUA HANG -->
                <div class="detail-purchase">

                    <h3>Số lượng sản phẩm</h3>

                    <!-- QUANTITY -->
                    <div class="quantity-control">

                        <button type="button"
                                onclick="changeQuantity(-1)"
                                ${product.stockQuantity <= 0 ? 'disabled' : ''}>
                            −
                        </button>

                        <input type="number"
                               id="purchaseQuantity"
                               value="1"
                               min="1"
                               max="${product.stockQuantity}"
                               required
                               ${product.stockQuantity <= 0 ? 'disabled' : ''}>

                        <button type="button"
                                onclick="changeQuantity(1)"
                                ${product.stockQuantity <= 0 ? 'disabled' : ''}>
                            +
                        </button>

                        <span>
                            Còn tối đa ${product.stockQuantity} sản phẩm
                        </span>

                    </div>

                    <!-- TWO SEPARATE FORMS -->
                    <div class="purchase-actions">

                        <!-- ADD TO CART -->
                        <form action="${pageContext.request.contextPath}/cart"
                              method="post"
                              id="addToCartForm">

                            <input type="hidden"
                                   name="action"
                                   value="add">

                            <input type="hidden"
                                   name="productId"
                                   value="${product.productId}">

                            <input type="hidden"
                                   name="quantity"
                                   id="cartQuantity"
                                   value="1">

                            <button type="submit"
                                    class="btn-add-cart"
                                    ${product.stockQuantity <= 0 ? 'disabled' : ''}>
                                <span>🛒 THÊM VÀO GIỎ HÀNG</span>
                            </button>

                        </form>

                        <!-- BUY NOW -->
                        <form action="${pageContext.request.contextPath}/buy-now"
                              method="post"
                              id="buyNowForm">

                            <input type="hidden"
                                   name="productId"
                                   value="${product.productId}">

                            <input type="hidden"
                                   name="quantity"
                                   id="buyNowQuantity"
                                   value="1">

                            <button type="submit"
                                    class="btn-buy-now"
                                    ${product.stockQuantity <= 0 ? 'disabled' : ''}>
                                MUA NGAY
                            </button>

                        </form>

                    </div>

                </div>
        </section>
    </div>
    
<!-- THONG SO KY THUAT -->
<section class="specification-section">

    <h2>Thông số kỹ thuật</h2>

    <c:choose>

        <c:when test="${not empty specifications}">

            <c:forEach var="group" items="${specifications}">

                <div class="specification-group"
                     data-spec-group>

                    <h3>
                        <c:out value="${group.title}"/>
                    </h3>

                    <table class="specification-table">
                        <tbody>

                            <c:forEach var="row" items="${group.rows}">

                                <c:choose>

                                    <%-- DONG TINH NANG --%>
                                    <c:when test="${row.feature}">

                                        <tr class="specification-feature"
                                            data-spec-row>

                                            <td colspan="2">
                                                <c:out value="${row.name}"/>
                                            </td>

                                        </tr>

                                    </c:when>

                                    <%-- DONG THONG SO --%>
                                    <c:otherwise>

                                        <tr data-spec-row>

                                            <td>
                                                <c:out value="${row.name}"/>
                                            </td>

                                            <td>
                                                <c:out value="${row.value}"/>
                                            </td>

                                        </tr>

                                    </c:otherwise>

                                </c:choose>

                            </c:forEach>

                        </tbody>
                    </table>

                </div>

            </c:forEach>

            <!-- NUT XEM THEM -->
            <div class="specification-more">

                <button type="button"
                        id="toggleSpecifications"
                        class="btn-spec-more">

                    Xem thêm thông số

                </button>

            </div>

        </c:when>

        <c:otherwise>

            <p>Chưa có thông số kỹ thuật cho sản phẩm này.</p>

        </c:otherwise>

    </c:choose>

</section>




    <a class="detail-back"
       href="${pageContext.request.contextPath}/products">

        ← Quay lại danh sách điện thoại

    </a>

</main>

<%@ include file="../includes/footer.jsp" %>

<script src="${pageContext.request.contextPath}/js/main.js"></script>

<script>
    // Thay doi anh chinh khi nhan thumbnail
    function changeProductImage(button, imageUrl) {

        const mainImage =
            document.getElementById("mainProductImage");

        if (!mainImage) {
            return;
        }

        mainImage.src = imageUrl;

        document.querySelectorAll(".gallery-thumb")
            .forEach(function(item) {
                item.classList.remove("active");
            });

        button.classList.add("active");
    }


    
// Thay doi so luong san pham
function changeQuantity(amount) {

    const input = document.getElementById("purchaseQuantity");

    if (!input || input.disabled) {
        return;
    }

    const min = parseInt(input.min) || 1;
    const max = parseInt(input.max) || 1;

    let quantity = parseInt(input.value) || min;

    quantity += amount;

    if (quantity < min) {
        quantity = min;
    }

    if (quantity > max) {
        quantity = max;
    }

    input.value = quantity;

    syncQuantity();
}


// Dong bo so luong cho hai form
function syncQuantity() {

    const input = document.getElementById("purchaseQuantity");

    if (!input) {
        return;
    }

    const quantity = input.value;

    const cartQuantity = document.getElementById("cartQuantity");
    const buyNowQuantity = document.getElementById("buyNowQuantity");

    if (cartQuantity) {
        cartQuantity.value = quantity;
    }

    if (buyNowQuantity) {
        buyNowQuantity.value = quantity;
    }
}


    // Kiem tra so luong
    document.addEventListener("DOMContentLoaded", function() {

        const quantityInput =
            document.getElementById("purchaseQuantity");

        const addToCartForm =
            document.getElementById("addToCartForm");

        const buyNowForm =
            document.getElementById("buyNowForm");

        if (!quantityInput) {
            return;
        }

        // Dong bo khi nguoi dung nhap truc tiep
        quantityInput.addEventListener("input", syncQuantity);

        // Dong bo khi thay doi gia tri
        quantityInput.addEventListener("change", function() {

            const min = parseInt(quantityInput.min) || 1;
            const max = parseInt(quantityInput.max) || 1;

            let quantity = parseInt(quantityInput.value);

            if (isNaN(quantity) || quantity < min) {
                quantity = min;
            }

            if (quantity > max) {
                quantity = max;
            }

            quantityInput.value = quantity;

            syncQuantity();
        });


        // Kiem tra truoc khi them vao gio
        if (addToCartForm) {

            addToCartForm.addEventListener("submit", function(event) {

                const quantity = parseInt(quantityInput.value);
                const max = parseInt(quantityInput.max);

                if (isNaN(quantity) || quantity < 1 || quantity > max) {

                    event.preventDefault();

                    alert("Số lượng không hợp lệ hoặc vượt quá tồn kho.");

                    return;
                }

                syncQuantity();
            });
        }


        // Kiem tra truoc khi mua ngay
        if (buyNowForm) {

            buyNowForm.addEventListener("submit", function(event) {

                const quantity = parseInt(quantityInput.value);
                const max = parseInt(quantityInput.max);

                if (isNaN(quantity) || quantity < 1 || quantity > max) {

                    event.preventDefault();

                    alert("Số lượng không hợp lệ hoặc vượt quá tồn kho.");

                    return;
                }

                syncQuantity();
            });
        }

    });
    
    
/* ===== HIEN THI 15 DONG THONG SO ===== */

document.addEventListener("DOMContentLoaded", function () {

    const rows = Array.from(
        document.querySelectorAll("[data-spec-row]")
    );

    const groups = Array.from(
        document.querySelectorAll("[data-spec-group]")
    );

    const button = document.getElementById(
        "toggleSpecifications"
    );

    const LIMIT = 15;

    let expanded = false;

    // Khong co nut neu tong so dong <= 15
    if (!button || rows.length <= LIMIT) {

        if (button) {
            button.style.display = "none";
        }

        return;
    }

    // Cap nhat trang thai hien thi
    function updateSpecifications() {

        rows.forEach(function (row, index) {

            row.hidden = !expanded && index >= LIMIT;

        });

        // An nhom khong con dong nao duoc hien thi
        groups.forEach(function (group) {

            const groupRows = Array.from(
                group.querySelectorAll("[data-spec-row]")
            );

            const hasVisibleRow = groupRows.some(
                row => !row.hidden
            );

            group.hidden = !hasVisibleRow;

        });

        // Cap nhat noi dung nut
        if (expanded) {

            button.innerHTML =
                'Thu gọn thông số';

        } else {

            button.innerHTML =
                'Xem thêm thông số';

        }
    }

    // Trang thai ban dau: 15 dong
    updateSpecifications();

    // Xu ly nut xem them / thu gon
    button.addEventListener("click", function () {

        expanded = !expanded;

        updateSpecifications();

        if (!expanded) {

            document.querySelector(
                ".specification-section"
            ).scrollIntoView({
                behavior: "smooth",
                block: "start"
            });

        }

    });

});

</script>

</body>
</html>
