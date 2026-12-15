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
    <title>Quản lý biến thể - SigmaWolf</title>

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
            max-width: 1350px;
            margin: auto;
        }

        .panel {
            background: white;
            padding: 22px;
            margin-bottom: 22px;
            border-radius: 8px;
            box-shadow: 0 2px 8px #00000010;
        }

        .navigation {
            display: flex;
            gap: 10px;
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

        input {
            padding: 9px;
            border: 1px solid #ccd5df;
            border-radius: 5px;
            min-width: 100px;
            max-width: 180px;
        }

        button {
            padding: 9px 14px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            background: #0878bf;
            color: white;
        }

        button:hover {
            background: #066a9e;
        }

        .danger {
            background: #dc3545;
        }

        .success {
            background: #198754;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
            background: white;
        }

        th, td {
            padding: 12px 9px;
            border-bottom: 1px solid #e1e6ed;
            text-align: left;
            vertical-align: middle;
            font-size: 13px;
        }

        th {
            background: #eaf1f8;
            white-space: nowrap;
        }

        .active {
            color: #198754;
            font-weight: bold;
        }

        .inactive {
            color: #dc3545;
            font-weight: bold;
        }

        .message {
            padding: 12px;
            margin-bottom: 20px;
            background: #e5f3ec;
            border-radius: 5px;
        }

        .form-inline {
            display: flex;
            gap: 8px;
            flex-wrap: wrap;
            align-items: center;
        }

        .edit-form {
            display: flex;
            flex-direction: column;
            gap: 7px;
        }

        .edit-form input {
            width: 100%;
            max-width: 180px;
        }

        .stock-form {
            display: flex;
            gap: 5px;
            align-items: center;
        }

        .stock-form input {
            width: 85px;
            min-width: 85px;
        }

        .empty {
            padding: 30px;
            text-align: center;
            color: #64748b;
        }

        .info {
            line-height: 1.9;
        }

        @media(max-width: 900px) {
            .panel {
                overflow-x: auto;
            }
        }
    </style>
</head>

<body>

<div class="container">

    <h1>Quản lý màu sắc và tồn kho</h1>

    <!-- Navigation -->
    <div class="navigation">

        <a href="http://localhost:9999/SigmaWolfProject_Team2/">
            ← Về trang chủ
        </a>

        <a href="${pageContext.request.contextPath}/admin/products">
            Danh sách sản phẩm
        </a>

    </div>

    <!-- Thong tin san pham -->
    <div class="panel">

        <h2>
            <c:out value="${baseProduct.productName}"/>
        </h2>

        <div class="info">

            <strong>Hãng:</strong>
            <c:out value="${baseProduct.brandId}"/>

            &nbsp; | &nbsp;

            <strong>Dung lượng:</strong>
            <c:out value="${baseProduct.storage}"/>

            &nbsp; | &nbsp;

            <strong>Loại máy ID:</strong>
            <c:out value="${baseProduct.categoryId}"/>

        </div>

    </div>

    <!-- Thong bao -->
    <c:if test="${not empty param.message}">

        <div class="message">

            <c:choose>

                <c:when test="${param.message == 'created'}">
                    Thêm màu sắc thành công.
                </c:when>

                <c:when test="${param.message == 'updated'}">
                    Cập nhật biến thể thành công.
                </c:when>

                <c:when test="${param.message == 'stockUpdated'}">
                    Cập nhật tồn kho thành công.
                </c:when>

                <c:when test="${param.message == 'activated'}">
                    Mở bán biến thể thành công.
                </c:when>

                <c:when test="${param.message == 'deactivated'}">
                    Ngừng kinh doanh biến thể thành công.
                </c:when>

                <c:when test="${param.message == 'duplicate'}">
                    Màu sắc này đã tồn tại trong cùng dung lượng.
                </c:when>

                <c:when test="${param.message == 'invalidData'}">
                    Dữ liệu không hợp lệ.
                </c:when>

                <c:when test="${param.message == 'invalidNumber'}">
                    Giá trị số không hợp lệ.
                </c:when>

                <c:when test="${param.message == 'notFound'}">
                    Không tìm thấy biến thể.
                </c:when>

                <c:otherwise>
                    Thao tác không thành công.
                </c:otherwise>

            </c:choose>

        </div>

    </c:if>

    <!-- Them mau moi -->
    <div class="panel">

        <h2>Thêm màu sắc mới</h2>

        <p>
            Sản phẩm:
            <strong>
                <c:out value="${baseProduct.productName}"/>
                <c:out value="${baseProduct.storage}"/>
            </strong>
        </p>

        <br>

        <form class="form-inline"
              action="${pageContext.request.contextPath}/admin/product-variants"
              method="post">

            <input type="hidden"
                   name="action"
                   value="create">

            <input type="hidden"
                   name="baseProductId"
                   value="${baseProduct.productId}">

            <input type="text"
                   name="color"
                   placeholder="Tên màu mới"
                   maxlength="50"
                   required>

            <input type="number"
                   name="stockQuantity"
                   placeholder="Tồn kho"
                   min="0"
                   value="0"
                   required>

            <input type="text"
                   name="imageUrl"
                   placeholder="Đường dẫn ảnh">

            <button type="submit">
                + Thêm màu
            </button>

        </form>

        <p style="margin-top:10px;color:#64748b;font-size:13px;">
            Giá bán và giá gốc ban đầu được kế thừa từ biến thể đang chọn.
            Bạn có thể chỉnh sửa sau khi thêm.
        </p>

    </div>

    <!-- Danh sach bien the -->
    <div class="panel">

        <h2>Danh sách biến thể</h2>

        <table>

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Màu sắc và giá</th>
                    <th>Tồn kho</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="variant" items="${variants}">

                    <tr>

                        <td>${variant.productId}</td>

                        <!-- Sua mau va gia -->
                        <td>

                            <form class="edit-form"
                                  action="${pageContext.request.contextPath}/admin/product-variants"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="update">

                                <input type="hidden"
                                       name="productId"
                                       value="${variant.productId}">

                                <label>Màu sắc</label>

                                <input type="text"
                                       name="color"
                                       value="<c:out value='${variant.color}'/>"
                                       maxlength="50"
                                       required>

                                <label>Giá bán</label>

                                <input type="number"
                                       name="price"
                                       min="0"
                                       step="0.01"
                                       value="${variant.price}"
                                       required>

                                <label>Giá gốc</label>

                                <input type="number"
                                       name="originalPrice"
                                       min="0"
                                       step="0.01"
                                       value="${variant.originalPrice}">

                                <label>Ảnh đại diện</label>

                                <input type="text"
                                       name="imageUrl"
                                       value="<c:out value='${variant.imageUrl}'/>"
                                       maxlength="500">

                                <button type="submit">
                                    Lưu thay đổi
                                </button>

                            </form>

                        </td>

                        <!-- Cap nhat ton kho -->
                        <td>

                            <form class="stock-form"
                                  action="${pageContext.request.contextPath}/admin/product-variants"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="updateStock">

                                <input type="hidden"
                                       name="productId"
                                       value="${variant.productId}">

                                <input type="number"
                                       name="stockQuantity"
                                       min="0"
                                       value="${variant.stockQuantity}"
                                       required>

                                <button type="submit">
                                    Lưu
                                </button>

                            </form>

                        </td>

                        <!-- Trang thai -->
                        <td>

                            <c:choose>

                                <c:when test="${variant.status}">
                                    <span class="active">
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

                        <!-- An / hien -->
                        <td>

                            <form action="${pageContext.request.contextPath}/admin/product-variants"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="toggleStatus">

                                <input type="hidden"
                                       name="productId"
                                       value="${variant.productId}">

                                <c:choose>

                                    <c:when test="${variant.status}">
                                        <button type="submit"
                                                class="danger">
                                            Ngừng bán
                                        </button>
                                    </c:when>

                                    <c:otherwise>
                                        <button type="submit"
                                                class="success">
                                            Mở bán
                                        </button>
                                    </c:otherwise>

                                </c:choose>

                            </form>

                        </td>

                    </tr>

                </c:forEach>

                <c:if test="${empty variants}">
                    <tr>
                        <td colspan="5" class="empty">
                            Chưa có biến thể nào.
                        </td>
                    </tr>
                </c:if>

            </tbody>

        </table>

    </div>

</div>

</body>
</html>
