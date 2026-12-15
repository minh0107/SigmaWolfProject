<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<%--
 Date: 13/12/2026
 Author: MinhTQ
 Description: Danh sach san pham cho nguoi dung
 --%>
 
<!DOCTYPE html>
<html lang="vi">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Điện thoại - SigmaWolf</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .listing {
            display: grid;
            grid-template-columns: 240px minmax(0, 1fr);
            gap: 24px;
            padding-block: 24px;
        }

        .filter-panel {
            background: white;
            border: 1px solid #e3e9f1;
            border-radius: 12px;
            padding: 18px;
            height: fit-content;
        }

        .filter-group {
            margin-bottom: 22px;
        }

        .filter-group h3 {
            font-size: 15px;
            margin-bottom: 12px;
        }

        .filter-group select,
        .filter-group input {
            width: 100%;
            height: 40px;
            padding: 8px;
            border: 1px solid #e3e9f1;
            border-radius: 7px;
            margin-bottom: 8px;
            background: white;
        }

        .filter-actions {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }

        .filter-actions button,
        .filter-actions a {
            width: 100%;
            min-height: 38px;
            border-radius: 7px;
            display: flex;
            justify-content: center;
            align-items: center;
        }

        .filter-reset {
            border: 1px solid #e3e9f1;
            color: #5d6b82;
        }

        .listing-main {
            min-width: 0;
        }

        .listing-heading {
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 12px;
            margin-bottom: 18px;
        }

        .listing-heading h1 {
            font-size: 24px;
        }

        .listing-count {
            color: #5d6b82;
            font-size: 13px;
        }

        .listing-sort select {
            min-width: 180px;
        }

        .listing-products {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 16px;
        }

        .listing-products .product {
            min-width: 0;
        }

        .listing-products .product img {
            width: 100%;
            height: 170px;
            object-fit: contain;
        }

        .product-out {
            color: #dc3545;
        }

        .pagination {
            display: flex;
            justify-content: center;
            flex-wrap: wrap;
            gap: 8px;
            margin-top: 28px;
        }

        .pagination a,
        .pagination span {
            display: flex;
            justify-content: center;
            align-items: center;
            min-width: 36px;
            height: 36px;
            padding: 0 10px;
            border: 1px solid #e3e9f1;
            border-radius: 6px;
            background: white;
        }

        .pagination .current {
            background: #087fbd;
            color: white;
            border-color: #087fbd;
        }

        .listing-empty {
            grid-column: 1 / -1;
            text-align: center;
            padding: 60px 20px;
            background: white;
            border-radius: 12px;
            color: #5d6b82;
        }

        @media(max-width: 1000px) {
            .listing-products {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
        }

        @media(max-width: 720px) {
            .listing {
                grid-template-columns: 1fr;
            }

            .listing-products {
                grid-template-columns: repeat(2, minmax(0, 1fr));
                gap: 10px;
            }

            .listing-products .product img {
                height: 120px;
            }
        }
    </style>
</head>

<body>

<%@ include file="../includes/icons.jsp" %>
<%@ include file="../includes/header.jsp" %>

<main class="container listing">

    <!-- BO LOC -->
    <aside class="filter-panel">

        <h2 style="font-size:19px;margin-bottom:20px;">
            Bộ lọc sản phẩm
        </h2>

        <form action="${pageContext.request.contextPath}/products"
              method="get">

            <!-- Tim kiem -->
            <div class="filter-group">

                <h3>Tên điện thoại</h3>

                <input type="text"
                       name="keyword"
                       value="<c:out value='${keyword}'/>"
                       placeholder="Nhập tên điện thoại">

            </div>

            <!-- Thuong hieu -->
            <div class="filter-group">

                <h3>Thương hiệu</h3>

                <select name="brandId">

                    <option value="">Tất cả thương hiệu</option>

                    <c:forEach var="brand" items="${brands}">

                        <option value="${brand.brandId}"
                            <c:if test="${selectedBrand == brand.brandId}">
                                selected
                            </c:if>>

                            <c:out value="${brand.brandName}"/>

                        </option>

                    </c:forEach>

                </select>

            </div>

            <!-- Loai may -->
            <div class="filter-group">

                <h3>Loại máy</h3>

                <select name="categoryId">

                    <option value="">Tất cả loại máy</option>

                    <c:forEach var="category" items="${categories}">

                        <option value="${category.categoryId}"
                            <c:if test="${selectedCategory == category.categoryId}">
                                selected
                            </c:if>>

                            <c:out value="${category.categoryName}"/>

                        </option>

                    </c:forEach>

                </select>

            </div>

            <!-- Gia -->
            <div class="filter-group">

                <h3>Khoảng giá (VNĐ)</h3>

                <input type="number"
                       name="minPrice"
                       min="0"
                       value="${minPrice}"
                       placeholder="Giá thấp nhất">

                <input type="number"
                       name="maxPrice"
                       min="0"
                       value="${maxPrice}"
                       placeholder="Giá cao nhất">

            </div>

            <!-- Sap xep -->
            <input type="hidden"
                   name="sort"
                   value="${selectedSort}">

            <div class="filter-actions">

                <button type="submit" class="btn btn--primary">
                    Áp dụng bộ lọc
                </button>

                <a class="filter-reset"
                   href="${pageContext.request.contextPath}/products">
                    Xóa bộ lọc
                </a>

            </div>

        </form>

    </aside>


    <!-- DANH SACH SAN PHAM -->
    <section class="listing-main">

        <div class="listing-heading">

            <div>
                <h1>Điện thoại chính hãng</h1>

                <p class="listing-count">
                    Tìm thấy ${totalProducts} sản phẩm
                </p>
            </div>

            <!-- Sap xep -->
            <form class="listing-sort"
                  action="${pageContext.request.contextPath}/products"
                  method="get">

                <input type="hidden"
                       name="keyword"
                       value="<c:out value='${keyword}'/>">

                <input type="hidden"
                       name="brandId"
                       value="${selectedBrand}">

                <input type="hidden"
                       name="categoryId"
                       value="${selectedCategory}">

                <input type="hidden"
                       name="minPrice"
                       value="${minPrice}">

                <input type="hidden"
                       name="maxPrice"
                       value="${maxPrice}">

                <select name="sort"
                        onchange="this.form.submit()">

                    <option value="newest"
                        <c:if test="${selectedSort == 'newest'}">
                            selected
                        </c:if>>
                        Mới nhất
                    </option>

                    <option value="featured"
                        <c:if test="${selectedSort == 'featured'}">
                            selected
                        </c:if>>
                        Nổi bật
                    </option>

                    <option value="price-asc"
                        <c:if test="${selectedSort == 'price-asc'}">
                            selected
                        </c:if>>
                        Giá tăng dần
                    </option>

                    <option value="price-desc"
                        <c:if test="${selectedSort == 'price-desc'}">
                            selected
                        </c:if>>
                        Giá giảm dần
                    </option>

                </select>

            </form>

        </div>


        <!-- Product cards -->
        <div class="listing-products">

            <c:forEach var="product" items="${products}">

                <article class="product">

                    <c:if test="${product.featured}">
                        <span class="product__tag tag--best">
                            Nổi bật
                        </span>
                    </c:if>

                    <!-- Anh -->
                    <c:choose>

                        <c:when test="${not empty product.imageUrl}">

                            <img
                                src="${pageContext.request.contextPath}/${product.imageUrl}"
                                alt="<c:out value='${product.productName}'/>">

                        </c:when>

                        <c:otherwise>

                            <div class="empty">
                                Chưa có hình ảnh
                            </div>

                        </c:otherwise>

                    </c:choose>

                    <!-- Ten -->
                    <h3>
                        <c:out value="${product.productName}"/>
                        <c:out value="${product.storage}"/>
                    </h3>

                    <!-- Brand va Category -->
                    <div class="product__specs">

                        <span>
                            <c:out value="${product.brandName}"/>
                        </span>

                        <span>
                            <c:out value="${product.categoryName}"/>
                        </span>

                    </div>

                    <!-- Gia -->
                    <div class="product__price">

                        <b>
                            <fmt:formatNumber
                                value="${product.price}"
                                pattern="#,##0"/>đ
                        </b>

                        <c:if test="${not empty product.originalPrice
                                     and product.originalPrice > product.price}">

                            <s>
                                <fmt:formatNumber
                                    value="${product.originalPrice}"
                                    pattern="#,##0"/>đ
                            </s>

                        </c:if>

                    </div>

                    <!-- Ton kho -->
                    <div class="product__rating">

                        <c:choose>

                            <c:when test="${product.stockQuantity > 0}">
                                Còn hàng
                            </c:when>

                            <c:otherwise>
                                <span class="product-out">
                                    Tạm hết hàng
                                </span>
                            </c:otherwise>

                        </c:choose>

                    </div>

                    <a href="${pageContext.request.contextPath}/products/detail?id=${product.productId}"
                       class="btn btn--primary">
                        Xem chi tiết
                    </a>

                </article>

            </c:forEach>


            <c:if test="${empty products}">

                <div class="listing-empty">

                    <h3>Không tìm thấy sản phẩm phù hợp</h3>

                    <p>
                        Hãy thử thay đổi từ khóa hoặc bộ lọc.
                    </p>

                </div>

            </c:if>

        </div>


        <!-- PHAN TRANG -->
        <c:if test="${totalPages > 1}">

            <div class="pagination">

                <c:if test="${currentPage > 1}">

                    <c:url var="previousUrl" value="/products">

                        <c:param name="keyword" value="${keyword}"/>
                        <c:param name="brandId" value="${selectedBrand}"/>
                        <c:param name="categoryId" value="${selectedCategory}"/>
                        <c:param name="minPrice" value="${minPrice}"/>
                        <c:param name="maxPrice" value="${maxPrice}"/>
                        <c:param name="sort" value="${selectedSort}"/>
                        <c:param name="page" value="${currentPage - 1}"/>

                    </c:url>

                    <a href="${previousUrl}">←</a>

                </c:if>


                <c:forEach begin="1" end="${totalPages}" var="pageNumber">

                    <c:url var="pageUrl" value="/products">

                        <c:param name="keyword" value="${keyword}"/>
                        <c:param name="brandId" value="${selectedBrand}"/>
                        <c:param name="categoryId" value="${selectedCategory}"/>
                        <c:param name="minPrice" value="${minPrice}"/>
                        <c:param name="maxPrice" value="${maxPrice}"/>
                        <c:param name="sort" value="${selectedSort}"/>
                        <c:param name="page" value="${pageNumber}"/>

                    </c:url>

                    <c:choose>

                        <c:when test="${currentPage == pageNumber}">
                            <span class="current">
                                ${pageNumber}
                            </span>
                        </c:when>

                        <c:otherwise>
                            <a href="${pageUrl}">
                                ${pageNumber}
                            </a>
                        </c:otherwise>

                    </c:choose>

                </c:forEach>


                <c:if test="${currentPage < totalPages}">

                    <c:url var="nextUrl" value="/products">

                        <c:param name="keyword" value="${keyword}"/>
                        <c:param name="brandId" value="${selectedBrand}"/>
                        <c:param name="categoryId" value="${selectedCategory}"/>
                        <c:param name="minPrice" value="${minPrice}"/>
                        <c:param name="maxPrice" value="${maxPrice}"/>
                        <c:param name="sort" value="${selectedSort}"/>
                        <c:param name="page" value="${currentPage + 1}"/>

                    </c:url>

                    <a href="${nextUrl}">→</a>

                </c:if>

            </div>

        </c:if>

    </section>

</main>

<%@ include file="../includes/footer.jsp" %>

<script src="${pageContext.request.contextPath}/js/main.js"></script>

</body>
</html>
