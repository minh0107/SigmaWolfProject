<%--
 Date: 12/12/2026
 Author: MinhTQ
 Description: Banner List JSP
 --%>


<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý Banner - SigmaWolf</title>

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
            flex-wrap: wrap;
        }

        .navigation a {
            display: inline-block;
            padding: 10px 16px;
            background: #173353;
            color: white;
            border-radius: 5px;
            text-decoration: none;
        }

        .navigation a:hover {
            background: #0878bf;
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

        button:hover {
            background: #066a9e;
        }

        .danger {
            background: #dc3545;
        }

        .success {
            background: #198754;
        }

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

        th {
            background: #eaf1f8;
        }

        .banner-preview {
            width: 230px;
            height: 100px;
            object-fit: contain;
            border: 1px solid #e1e6ed;
            border-radius: 5px;
            background: #f8fafc;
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
            background: #e5f3ec;
            border-radius: 5px;
            margin-bottom: 20px;
        }

        .edit-form {
            display: flex;
            flex-direction: column;
            gap: 8px;
        }

        .edit-form input {
            width: 100%;
            min-width: 200px;
        }

        .empty {
            text-align: center;
            padding: 30px;
            color: #64748b;
        }

        @media(max-width: 800px) {
            .panel {
                overflow-x: auto;
            }
        }
    </style>
</head>

<body>

<div class="container">

    <h1>Quản lý Banner</h1>

    <!-- Navigation -->
    <div class="navigation">

        <a href="http://localhost:9999/SigmaWolfProject_Team2/">
            ← Về trang chủ
        </a>

        <a href="${pageContext.request.contextPath}/admin/products">
            Quản lý sản phẩm
        </a>

    </div>

    <!-- Thong bao -->
    <c:if test="${not empty param.message}">

        <div class="message">

            <c:choose>

                <c:when test="${param.message == 'created'}">
                    Thêm Banner thành công.
                </c:when>

                <c:when test="${param.message == 'updated'}">
                    Cập nhật Banner thành công.
                </c:when>

                <c:when test="${param.message == 'orderUpdated'}">
                    Cập nhật thứ tự Banner thành công.
                </c:when>

                <c:when test="${param.message == 'activated'}">
                    Hiện Banner thành công.
                </c:when>

                <c:when test="${param.message == 'deactivated'}">
                    Ẩn Banner thành công.
                </c:when>

                <c:when test="${param.message == 'deleted'}">
                    Xóa Banner thành công.
                </c:when>

                <c:when test="${param.message == 'duplicateOrder'}">
                    Thứ tự Banner đã tồn tại. Hãy chọn thứ tự khác.
                </c:when>

                <c:when test="${param.message == 'notFound'}">
                    Không tìm thấy Banner.
                </c:when>

                <c:when test="${param.message == 'invalidData'}">
                    Dữ liệu Banner không hợp lệ.
                </c:when>

                <c:when test="${param.message == 'invalidNumber'}">
                    Giá trị số không hợp lệ.
                </c:when>

                <c:otherwise>
                    Thao tác không thành công.
                </c:otherwise>

            </c:choose>

        </div>

    </c:if>

    <!-- Them Banner -->
    <div class="panel">

        <h2>Thêm Banner mới</h2>

        <form class="form-inline"
              action="${pageContext.request.contextPath}/admin/banners"
              method="post">

            <input type="hidden"
                   name="action"
                   value="create">

            <input type="text"
                   name="imageUrl"
                   placeholder="Đường dẫn ảnh Banner"
                   required>

            <input type="number"
                   name="displayOrder"
                   placeholder="Thứ tự hiển thị"
                   min="1"
                   required>

            <button type="submit">
                + Thêm Banner
            </button>

        </form>

        <p style="margin-top:10px;color:#64748b;font-size:13px;">
            Nhập đường dẫn ảnh có sẵn trong thư mục assets hoặc URL ảnh hợp lệ.
        </p>

    </div>

    <!-- Danh sach Banner -->
    <div class="panel">

        <h2>Danh sách Banner</h2>

        <p>
            Tổng số Banner: ${banners.size()}
        </p>

        <table>

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Xem trước</th>
                    <th>Thông tin Banner</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="banner" items="${banners}">

                    <tr>

                        <td>${banner.imageId}</td>

                        <td>
                            <img class="banner-preview"
                                 src="${pageContext.request.contextPath}/${banner.imageUrl}"
                                 alt="Banner">
                        </td>

                        <td>

                            <!-- Sua duong dan -->
                            <form class="edit-form"
                                  action="${pageContext.request.contextPath}/admin/banners"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="update">

                                <input type="hidden"
                                       name="imageId"
                                       value="${banner.imageId}">

                                <label>Đường dẫn ảnh</label>

                                <input type="text"
                                       name="imageUrl"
                                       value="<c:out value='${banner.imageUrl}'/>"
                                       required>

                                <button type="submit">
                                    Lưu thay đổi
                                </button>

                            </form>

                            <!-- Thu tu -->
                            <form class="form-inline"
                                  action="${pageContext.request.contextPath}/admin/banners"
                                  method="post"
                                  style="margin-top:10px;">

                                <input type="hidden"
                                       name="action"
                                       value="updateOrder">

                                <input type="hidden"
                                       name="imageId"
                                       value="${banner.imageId}">

                                <label>Thứ tự:</label>

                                <input type="number"
                                       name="displayOrder"
                                       min="1"
                                       value="${banner.displayOrder}"
                                       required>

                                <button type="submit">
                                    Lưu thứ tự
                                </button>

                            </form>

                        </td>

                        <td>

                            <c:choose>

                                <c:when test="${banner.status}">
                                    <span class="active">
                                        Đang hiển thị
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

                            <!-- An / hien -->
                            <form action="${pageContext.request.contextPath}/admin/banners"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="toggleStatus">

                                <input type="hidden"
                                       name="imageId"
                                       value="${banner.imageId}">

                                <c:choose>

                                    <c:when test="${banner.status}">
                                        <button class="danger" type="submit">
                                            Ẩn Banner
                                        </button>
                                    </c:when>

                                    <c:otherwise>
                                        <button class="success" type="submit">
                                            Hiện Banner
                                        </button>
                                    </c:otherwise>

                                </c:choose>

                            </form>

                            <!-- Xoa -->
                            <form action="${pageContext.request.contextPath}/admin/banners"
                                  method="post"
                                  onsubmit="return confirm('Bạn có chắc muốn xóa Banner này?');"
                                  style="margin-top:8px;">

                                <input type="hidden"
                                       name="action"
                                       value="delete">

                                <input type="hidden"
                                       name="imageId"
                                       value="${banner.imageId}">

                                <button class="danger" type="submit">
                                    Xóa Banner
                                </button>

                            </form>

                        </td>

                    </tr>

                </c:forEach>

                <c:if test="${empty banners}">
                    <tr>
                        <td colspan="5" class="empty">
                            Chưa có Banner nào.
                        </td>
                    </tr>
                </c:if>

            </tbody>

        </table>

    </div>

</div>

</body>
</html>
