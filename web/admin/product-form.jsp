<%--
 Date: 12/12/2026
 Author: MinhTQ
 Description:  Product Form JSP
 --%>
 
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">

    <title>
        <c:choose>
            <c:when test="${empty product}">
                Thêm sản phẩm - SigmaWolf
            </c:when>
            <c:otherwise>
                Chỉnh sửa sản phẩm - SigmaWolf
            </c:otherwise>
        </c:choose>
    </title>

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
            max-width: 950px;
            margin: auto;
        }

        .panel {
            background: white;
            padding: 25px;
            border-radius: 9px;
            box-shadow: 0 2px 8px #00000010;
        }

        h1, h2 {
            color: #173353;
        }

        .navigation {
            display: flex;
            gap: 10px;
            margin: 18px 0;
        }

        .navigation a {
            padding: 10px 16px;
            background: #173353;
            color: white;
            text-decoration: none;
            border-radius: 5px;
        }

        .form-grid {
            display: grid;
            grid-template-columns: repeat(2, 1fr);
            gap: 18px;
        }

        .form-group {
            display: flex;
            flex-direction: column;
            gap: 7px;
        }

        .full-width {
            grid-column: 1 / -1;
        }

        label {
            font-weight: bold;
            font-size: 14px;
        }

        input, select, textarea {
            width: 100%;
            padding: 11px;
            border: 1px solid #ccd5df;
            border-radius: 5px;
            font-size: 14px;
        }

        textarea {
            min-height: 110px;
            resize: vertical;
        }

        .checkbox-group {
            display: flex;
            gap: 25px;
            flex-wrap: wrap;
            margin-top: 10px;
        }

        .checkbox-group label {
            display: flex;
            align-items: center;
            gap: 8px;
            font-weight: normal;
        }

        .checkbox-group input {
            width: auto;
        }

        .buttons {
            display: flex;
            gap: 10px;
            justify-content: flex-end;
            margin-top: 25px;
        }

        button {
            padding: 11px 20px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            background: #0878bf;
            color: white;
        }

        .cancel {
            background: #64748b;
            color: white;
            text-decoration: none;
            padding: 11px 20px;
            border-radius: 5px;
        }

        .required {
            color: #dc3545;
        }

        .note {
            color: #64748b;
            font-size: 13px;
            margin-top: 5px;
        }

        @media(max-width: 650px) {
            .form-grid {
                grid-template-columns: 1fr;
            }

            .full-width {
                grid-column: auto;
            }
        }
    </style>
</head>

<body>

<div class="container">

    <h1>
        <c:choose>
            <c:when test="${empty product}">
                Thêm sản phẩm mới
            </c:when>
            <c:otherwise>
                Chỉnh sửa sản phẩm
            </c:otherwise>
        </c:choose>
    </h1>

    <div class="navigation">
        <a href="http://localhost:9999/SigmaWolfProject_Team2/">
            ← Về trang chủ
        </a>

        <a href="${pageContext.request.contextPath}/admin/products">
            Danh sách sản phẩm
        </a>
    </div>

    <div class="panel">

        <form action="${pageContext.request.contextPath}/admin/products"
              method="post">

            <c:choose>
                <c:when test="${empty product}">
                    <input type="hidden" name="action" value="create">
                </c:when>

                <c:otherwise>
                    <input type="hidden" name="action" value="update">
                    <input type="hidden"
                           name="productId"
                           value="${product.productId}">
                </c:otherwise>
            </c:choose>

            <div class="form-grid">

                <!-- Ten san pham -->
                <div class="form-group full-width">
                    <label>
                        Tên sản phẩm <span class="required">*</span>
                    </label>

                    <input type="text"
                           name="productName"
                           maxlength="150"
                           value="<c:out value='${product.productName}'/>"
                           placeholder="Ví dụ: iPhone 16"
                           required>
                </div>

                <!-- Brand -->
                <div class="form-group">
                    <label>Hãng sản xuất <span class="required">*</span></label>

                    <select name="brandId" required>

                        <option value="">-- Chọn hãng --</option>

                        <c:forEach var="brand" items="${brands}">

                            <option value="${brand.brandId}"
                                <c:if test="${product.brandId == brand.brandId}">
                                    selected
                                </c:if>>

                                <c:out value="${brand.brandName}"/>

                                <c:if test="${!brand.status}">
                                    (Đã ẩn)
                                </c:if>

                            </option>

                        </c:forEach>

                    </select>
                </div>

                <!-- Category -->
                <div class="form-group">
                    <label>Loại máy <span class="required">*</span></label>

                    <select name="categoryId" required>

                        <option value="">-- Chọn loại máy --</option>

                        <c:forEach var="category" items="${categories}">

                            <option value="${category.categoryId}"
                                <c:if test="${product.categoryId == category.categoryId}">
                                    selected
                                </c:if>>

                                <c:out value="${category.categoryName}"/>

                                <c:if test="${!category.status}">
                                    (Đã ẩn)
                                </c:if>

                            </option>

                        </c:forEach>

                    </select>
                </div>

                <!-- Color -->
                <div class="form-group">
                    <label>Màu sắc <span class="required">*</span></label>

                    <input type="text"
                           name="color"
                           maxlength="50"
                           value="<c:out value='${product.color}'/>"
                           placeholder="Ví dụ: Đen"
                           required>
                </div>

                <!-- Storage -->
                <div class="form-group">
                    <label>Dung lượng <span class="required">*</span></label>

                    <input type="text"
                           name="storage"
                           value="<c:out value='${product.storage}'/>"
                           placeholder="Ví dụ: 128GB"
                           required>
                </div>

                <!-- Price -->
                <div class="form-group">
                    <label>Giá bán (VNĐ) <span class="required">*</span></label>

                    <input type="number"
                           name="price"
                           min="0"
                           step="0.01"
                           value="${product.price}"
                           placeholder="21990000"
                           required>
                </div>

                <!-- Original price -->
                <div class="form-group">
                    <label>Giá gốc (VNĐ)</label>

                    <input type="number"
                           name="originalPrice"
                           min="0"
                           step="0.01"
                           value="${product.originalPrice}"
                           placeholder="24990000">

                    <span class="note">
                        Để trống nếu sản phẩm không giảm giá.
                    </span>
                </div>

                <!-- Stock -->
                <div class="form-group">
                    <label>Số lượng tồn kho <span class="required">*</span></label>

                    <input type="number"
                           name="stockQuantity"
                           min="0"
                           step="1"
                           value="${empty product ? 0 : product.stockQuantity}"
                           required>
                </div>

                <!-- Image -->
                <div class="form-group">
                    <label>Đường dẫn ảnh đại diện</label>

                    <input type="text"
                           name="imageUrl"
                           maxlength="500"
                           value="<c:out value='${product.imageUrl}'/>"
                           placeholder="assets/products/...">
                </div>

                           
                <label for="description">
                    Mô tả và thông số kỹ thuật
                </label>

                <textarea
                    id="description"
                    name="description"
                    rows="18"
                    placeholder="Hệ điều hành: iOS 27

                Chipset: Apple A20 Pro

                Màn hình
                Kích thước màn hình: 6.9 inches
                Công nghệ màn hình: Super Retina XDR

                Tính năng màn hình
                Tần số quét 120 Hz
                Dynamic Island
                ProMotion

                Camera sau
                48 MP Fusion Main
                48 MP Fusion Ultra Wide"
                ><c:out value="${product.description}"/></textarea>

                <small>
                    Nhập mỗi thông số trên một dòng.
                    Dòng trống trước tiêu đề sẽ tạo nhóm thông số mới.
                </small>

                <!-- Status and Featured -->
                <div class="form-group full-width">

                    <label>Trạng thái sản phẩm</label>

                    <div class="checkbox-group">

                        <label>
                            <input type="checkbox"
                                   name="status"
                                   value="true"
                                   <c:if test="${empty product || product.status}">
                                       checked
                                   </c:if>>
                            Đang kinh doanh
                        </label>

                        <label>
                            <input type="checkbox"
                                   name="featured"
                                   value="true"
                                   <c:if test="${product.featured}">
                                       checked
                                   </c:if>>
                            Sản phẩm nổi bật
                        </label>

                    </div>

                </div>

            </div>

            <div class="buttons">

                <a class="cancel"
                   href="${pageContext.request.contextPath}/admin/products">
                    Hủy bỏ
                </a>

                <button type="submit">

                    <c:choose>
                        <c:when test="${empty product}">
                            Thêm sản phẩm
                        </c:when>

                        <c:otherwise>
                            Lưu thay đổi
                        </c:otherwise>
                    </c:choose>

                </button>

            </div>

        </form>

    </div>

</div>

</body>
</html>
