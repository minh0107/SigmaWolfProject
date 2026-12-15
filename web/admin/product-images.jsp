<%--
 Date: 12/12/2026
 Author: MinhTQ
 Description: Product Image JSP
 --%>


<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý album ảnh - SigmaWolf</title>

    <style>
        * { box-sizing: border-box; }

        body {
            font-family: Arial, sans-serif;
            margin: 30px;
            background: #f5f7fa;
            color: #173353;
        }

        .container {
            max-width: 1150px;
            margin: auto;
        }

        .panel {
            background: white;
            padding: 22px;
            margin-bottom: 22px;
            border-radius: 9px;
            box-shadow: 0 2px 8px #00000010;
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
            border-radius: 5px;
            text-decoration: none;
        }

        input {
            padding: 10px;
            border: 1px solid #ccd5df;
            border-radius: 5px;
        }

        button {
            padding: 9px 14px;
            border: none;
            border-radius: 5px;
            background: #0878bf;
            color: white;
            cursor: pointer;
        }

        .danger { background: #dc3545; }
        .success { background: #198754; }

        .form-inline {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
            align-items: center;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            margin-top: 15px;
        }

        th, td {
            padding: 13px;
            border-bottom: 1px solid #e1e6ed;
            text-align: left;
            vertical-align: middle;
        }

        th { background: #eaf1f8; }

        .preview {
            width: 120px;
            height: 85px;
            object-fit: contain;
            border: 1px solid #e1e6ed;
            border-radius: 5px;
        }

        .status-active {
            color: #198754;
            font-weight: bold;
        }

        .status-inactive {
            color: #dc3545;
            font-weight: bold;
        }

        .message {
            padding: 12px;
            background: #e5f3ec;
            border-radius: 5px;
            margin-bottom: 20px;
        }

        .edit-form {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }

        .empty {
            text-align: center;
            padding: 30px;
            color: #64748b;
        }
    </style>
</head>

<body>

<div class="container">

    <h1>Quản lý album ảnh</h1>

    <div class="navigation">
        <a href="http://localhost:9999/SigmaWolfProject_Team2/">
            ← Về trang chủ
        </a>

        <a href="${pageContext.request.contextPath}/admin/products">
            Danh sách sản phẩm
        </a>
    </div>

    <div class="panel">
        <h2><c:out value="${product.productName}"/></h2>

        <p>
            Product ID: ${product.productId}
            &nbsp; | &nbsp;
            Màu: <c:out value="${product.color}"/>
            &nbsp; | &nbsp;
            Dung lượng: <c:out value="${product.storage}"/>
        </p>
    </div>

    <!-- Thong bao -->
    <c:if test="${not empty param.message}">
        <div class="message">
            <c:choose>
                <c:when test="${param.message == 'created'}">
                    Thêm ảnh thành công.
                </c:when>
                <c:when test="${param.message == 'updated'}">
                    Cập nhật ảnh thành công.
                </c:when>
                <c:when test="${param.message == 'orderUpdated'}">
                    Cập nhật thứ tự ảnh thành công.
                </c:when>
                <c:when test="${param.message == 'activated'}">
                    Hiện ảnh thành công.
                </c:when>
                <c:when test="${param.message == 'deactivated'}">
                    Ẩn ảnh thành công.
                </c:when>
                <c:when test="${param.message == 'deleted'}">
                    Xóa ảnh thành công.
                </c:when>
                <c:when test="${param.message == 'duplicateOrder'}">
                    Thứ tự ảnh đã tồn tại. Hãy chọn thứ tự khác.
                </c:when>
                <c:when test="${param.message == 'notFound'}">
                    Không tìm thấy ảnh.
                </c:when>
                <c:otherwise>
                    Thao tác không thành công.
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <!-- Them anh -->
    <div class="panel">

        <h2>Thêm ảnh vào album</h2>

        <form class="form-inline"
              action="${pageContext.request.contextPath}/admin/product-images"
              method="post">

            <input type="hidden" name="action" value="create">

            <input type="hidden"
                   name="productId"
                   value="${product.productId}">

            <input type="text"
                   name="imageUrl"
                   placeholder="Đường dẫn ảnh"
                   required>

            <input type="number"
                   name="displayOrder"
                   min="1"
                   placeholder="Thứ tự"
                   required>

            <button type="submit">+ Thêm ảnh</button>

        </form>

    </div>

    <!-- Danh sach anh -->
    <div class="panel">

        <h2>Danh sách ảnh sản phẩm</h2>

        <table>
            <thead>
                <tr>
                    <th>ID</th>
                    <th>Xem trước</th>
                    <th>Thông tin ảnh</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="image" items="${images}">

                    <tr>
                        <td>${image.imageId}</td>

                        <td>
                            <img class="preview"
                                 src="${pageContext.request.contextPath}/${image.imageUrl}"
                                 alt="Product image">
                        </td>

                        <td>
                            <form class="edit-form"
                                  action="${pageContext.request.contextPath}/admin/product-images"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="update">

                                <input type="hidden"
                                       name="productId"
                                       value="${product.productId}">

                                <input type="hidden"
                                       name="imageId"
                                       value="${image.imageId}">

                                <label>Đường dẫn ảnh</label>

                                <input type="text"
                                       name="imageUrl"
                                       value="<c:out value='${image.imageUrl}'/>"
                                       required>

                                <button type="submit">Lưu ảnh</button>
                            </form>

                            <form class="form-inline"
                                  action="${pageContext.request.contextPath}/admin/product-images"
                                  method="post"
                                  style="margin-top:10px;">

                                <input type="hidden"
                                       name="action"
                                       value="updateOrder">

                                <input type="hidden"
                                       name="productId"
                                       value="${product.productId}">

                                <input type="hidden"
                                       name="imageId"
                                       value="${image.imageId}">

                                <label>Thứ tự:</label>

                                <input type="number"
                                       name="displayOrder"
                                       min="1"
                                       value="${image.displayOrder}"
                                       required>

                                <button type="submit">Lưu thứ tự</button>
                            </form>
                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${image.status}">
                                    <span class="status-active">Đang hiển thị</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="status-inactive">Đã ẩn</span>
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>
                            <form action="${pageContext.request.contextPath}/admin/product-images"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="toggleStatus">

                                <input type="hidden"
                                       name="productId"
                                       value="${product.productId}">

                                <input type="hidden"
                                       name="imageId"
                                       value="${image.imageId}">

                                <c:choose>
                                    <c:when test="${image.status}">
                                        <button class="danger" type="submit">
                                            Ẩn ảnh
                                        </button>
                                    </c:when>
                                    <c:otherwise>
                                        <button class="success" type="submit">
                                            Hiện ảnh
                                        </button>
                                    </c:otherwise>
                                </c:choose>
                            </form>

                            <form action="${pageContext.request.contextPath}/admin/product-images"
                                  method="post"
                                  onsubmit="return confirm('Bạn có chắc muốn xóa ảnh này?');"
                                  style="margin-top:8px;">

                                <input type="hidden"
                                       name="action"
                                       value="delete">

                                <input type="hidden"
                                       name="productId"
                                       value="${product.productId}">

                                <input type="hidden"
                                       name="imageId"
                                       value="${image.imageId}">

                                <button class="danger" type="submit">
                                    Xóa ảnh
                                </button>
                            </form>
                        </td>
                    </tr>

                </c:forEach>

                <c:if test="${empty images}">
                    <tr>
                        <td colspan="5" class="empty">
                            Sản phẩm chưa có ảnh trong album.
                        </td>
                    </tr>
                </c:if>

            </tbody>
        </table>

    </div>

</div>

</body>
</html>
