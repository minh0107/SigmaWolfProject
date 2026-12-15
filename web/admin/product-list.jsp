<%--
 Date: 12/12/2026
 Author: MinhTQ
 Description: Category List JSP
 --%>
 
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý sản phẩm - SigmaWolf</title>

    <style>
        * {
            box-sizing: border-box;
        }

        body {
            font-family: Arial, sans-serif;
            margin: 30px;
            background: #f5f7fa;
            color: #173353;
        }

        .container {
            max-width: 1400px;
            margin: auto;
        }

        .navigation {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
            margin: 18px 0;
        }

        .navigation a {
            display: inline-block;
            padding: 10px 16px;
            border-radius: 5px;
            background: #173353;
            color: white;
            text-decoration: none;
        }

        .navigation a:hover {
            background: #0878bf;
        }

        .panel {
            background: white;
            padding: 22px;
            margin-bottom: 22px;
            border-radius: 8px;
            box-shadow: 0 2px 8px #00000010;
        }

        input, select {
            padding: 10px;
            border: 1px solid #ccd5df;
            border-radius: 5px;
            min-width: 150px;
        }

        button, .add-button {
            display: inline-block;
            padding: 10px 15px;
            border: none;
            border-radius: 5px;
            background: #0878bf;
            color: white;
            text-decoration: none;
            cursor: pointer;
        }

        button:hover, .add-button:hover {
            background: #066a9e;
        }

        .danger {
            background: #dc3545;
        }

        .success {
            color: #198754;
            font-weight: bold;
        }

        .inactive {
            color: #dc3545;
            font-weight: bold;
        }

        .featured {
            color: #0878bf;
            font-weight: bold;
        }

        .filter-form {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
            align-items: center;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
            background: white;
        }

        th, td {
            border-bottom: 1px solid #e1e6ed;
            padding: 12px 10px;
            text-align: left;
            font-size: 13px;
        }

        th {
            background: #eaf1f8;
            white-space: nowrap;
        }

        tr:hover {
            background: #f8fafc;
        }

        .product-image {
            width: 65px;
            height: 65px;
            object-fit: contain;
        }

        .price {
            color: #dc3545;
            font-weight: bold;
            white-space: nowrap;
        }

        .old-price {
            color: #888;
            text-decoration: line-through;
            white-space: nowrap;
        }

        .actions {
            display: flex;
            gap: 5px;
            flex-wrap: wrap;
        }

        .empty {
            text-align: center;
            padding: 30px;
            color: #888;
        }

        .count {
            color: #64748b;
            margin-top: 10px;
        }
    </style>
</head>

<body>

<div class="container">

    <h1>Quản lý sản phẩm</h1>

    <!-- Navigation -->
    <div class="navigation">

        <a href="http://localhost:9999/SigmaWolfProject_Team2/">
            ← Về trang chủ
        </a>

        <a href="${pageContext.request.contextPath}/admin/brands">
            Quản lý thương hiệu
        </a>

        <a href="${pageContext.request.contextPath}/admin/categories">
            Quản lý loại máy
        </a>
            
        <a href="${pageContext.request.contextPath}/admin/banners">
            Quản lý Banner
        </a>
            
    </div>
            
            <c:if test="${not empty param.message}">
    <div style="padding:12px;
                background:#e5f3ec;
                margin-bottom:15px;
                border-radius:5px;">

        <c:choose>
            <c:when test="${param.message == 'created'}">
                Thêm sản phẩm thành công.
            </c:when>

            <c:when test="${param.message == 'updated'}">
                Cập nhật sản phẩm thành công.
            </c:when>

            <c:when test="${param.message == 'duplicate'}">
                Biến thể sản phẩm đã tồn tại.
            </c:when>

            <c:when test="${param.message == 'notFound'}">
                Không tìm thấy sản phẩm.
            </c:when>

            <c:when test="${param.message == 'invalidNumber'}">
                Dữ liệu số không hợp lệ.
            </c:when>

            <c:when test="${param.message == 'invalidData'}">
                Dữ liệu sản phẩm không hợp lệ.
            </c:when>

            <c:when test="${param.message == 'failed'}">
                Thao tác không thành công.
            </c:when>

            <c:when test="${param.message == 'variantsComingSoon'}">
                Chức năng quản lý biến thể đang được xây dựng.
            </c:when>

        </c:choose>

    </div>
</c:if>

    <!-- Them san pham -->
    <div class="panel">

        <h2>Danh sách sản phẩm</h2>

        <a class="add-button"
           href="${pageContext.request.contextPath}/admin/products?action=create">
            + Thêm sản phẩm
        </a>

        <p class="count">
            Tổng số sản phẩm tìm thấy: ${products.size()}
        </p>

    </div>

    <!-- Bo loc -->
    <div class="panel">

        <h2>Tìm kiếm và lọc sản phẩm</h2>

        <form class="filter-form"
              action="${pageContext.request.contextPath}/admin/products"
              method="get">

            <input type="text"
                   name="keyword"
                   value="<c:out value='${keyword}'/>"
                   placeholder="Tên sản phẩm">

            <select name="brandId">
                <option value="">Tất cả hãng</option>

                <c:forEach var="brand" items="${brands}">
                    <option value="${brand.brandId}"
                        <c:if test="${selectedBrand == brand.brandId}">
                            selected
                        </c:if>>
                        <c:out value="${brand.brandName}"/>
                    </option>
                </c:forEach>
            </select>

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

            <select name="status">
                <option value="">Tất cả trạng thái</option>
                <option value="1"
                    <c:if test="${selectedStatus == '1'}">
                        selected
                    </c:if>>
                    Đang kinh doanh
                </option>

                <option value="0"
                    <c:if test="${selectedStatus == '0'}">
                        selected
                    </c:if>>
                    Đã ẩn
                </option>
            </select>

            <button type="submit">Lọc sản phẩm</button>

            <a href="${pageContext.request.contextPath}/admin/products">
                Xóa bộ lọc
            </a>

        </form>

    </div>

    <!-- Bang san pham -->
    <div class="panel">

        <h2>Danh sách điện thoại</h2>

        <table>

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Hình ảnh</th>
                    <th>Tên sản phẩm</th>
                    <th>Hãng</th>
                    <th>Loại máy</th>
                    <th>Màu sắc</th>
                    <th>Dung lượng</th>
                    <th>Giá bán</th>
                    <th>Tồn kho</th>
                    <th>Trạng thái</th>
                    <th>Nổi bật</th>
                    <th>Thao tác</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="product" items="${products}">

                    <tr>

                        <td>${product.productId}</td>

                        <td>
                            <img class="product-image"
                                 src="${pageContext.request.contextPath}/${product.imageUrl}"
                                 alt="Product">
                        </td>

                        <td>
                            <strong>
                                <c:out value="${product.productName}"/>
                            </strong>
                        </td>

                        <td>
                            <c:out value="${product.brandName}"/>
                        </td>

                        <td>
                            <c:out value="${product.categoryName}"/>
                        </td>

                        <td>
                            <c:out value="${product.color}"/>
                        </td>

                        <td>
                            <c:out value="${product.storage}"/>
                        </td>

                        <td>
                            <span class="price">
                                <fmt:formatNumber
                                    value="${product.price}"
                                    pattern="#,##0"/>đ
                            </span>
                            <br>

                            <c:if test="${not empty product.originalPrice}">
                                <span class="old-price">
                                    <fmt:formatNumber
                                        value="${product.originalPrice}"
                                        pattern="#,##0"/>đ
                                </span>
                            </c:if>
                        </td>

                        <td>${product.stockQuantity}</td>

                        <td>
                            <c:choose>
                                <c:when test="${product.status}">
                                    <span class="success">
                                        Đang bán
                                    </span>
                                </c:when>

                                <c:otherwise>
                                    <span class="inactive">
                                        Đã ẩn
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${product.featured}">
                                    <span class="featured">
                                        Nổi bật
                                    </span>
                                </c:when>

                                <c:otherwise>
                                    Không
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <div class="actions">

                                <a href="${pageContext.request.contextPath}/admin/products?action=edit&id=${product.productId}">
                                    Sửa
                                </a>

                                <a href="${pageContext.request.contextPath}/admin/products?action=variants&id=${product.productId}">
                                    Biến thể
                                </a>
                                    
                                <a href="${pageContext.request.contextPath}/admin/product-images?id=${product.productId}">
                                    Ảnh
                                </a>
                            </div>
                        </td>

                    </tr>

                </c:forEach>

                <c:if test="${empty products}">
                    <tr>
                        <td colspan="12" class="empty">
                            Không tìm thấy sản phẩm nào.
                        </td>
                    </tr>
                </c:if>

            </tbody>

        </table>

    </div>

</div>

</body>
</html>
