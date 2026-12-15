<%--
 Date: 12/12/2026
 Author: MinhTQ
 Description: Category List JSP
 --%>
 
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý loại máy - SigmaWolf</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 30px;
            background: #f5f7fa;
        }

        h1, h2 {
            color: #173353;
        }

        .container {
            max-width: 1100px;
            margin: auto;
        }

        .panel {
            background: white;
            padding: 22px;
            margin-bottom: 22px;
            border-radius: 8px;
            box-shadow: 0 2px 8px #00000010;
        }

        input {
            padding: 9px;
            margin: 5px;
            border: 1px solid #ccd5df;
            border-radius: 5px;
        }

        button {
            padding: 9px 15px;
            border: none;
            border-radius: 5px;
            cursor: pointer;
            background: #0878bf;
            color: white;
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
        }

        th, td {
            border-bottom: 1px solid #e1e6ed;
            padding: 12px;
            text-align: left;
        }

        th {
            background: #eaf1f8;
        }

        .inactive {
            color: #dc3545;
        }

        .active {
            color: #198754;
        }

        .message {
            padding: 12px;
            background: #e5f3ec;
            margin-bottom: 15px;
            border-radius: 5px;
        }

        .edit-form input {
            width: 90%;
        }

        .navigation {
            display: flex;
            gap: 10px;
            margin-bottom: 20px;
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
    </style>
</head>

<body>

<div class="container">

    <h1>Quản lý loại máy</h1>

    <!-- Dieu huong -->
    <div class="navigation">

        <a href="http://localhost:9999/SigmaWolfProject_Team2/">
            ← Về trang chủ
        </a>

        <a href="${pageContext.request.contextPath}/admin/brands">
            Quản lý thương hiệu
        </a>

    </div>

    <!-- Thong bao -->
    <c:if test="${not empty param.message}">
        <div class="message">
            <c:choose>
                <c:when test="${param.message == 'created'}">
                    Thêm loại máy thành công.
                </c:when>

                <c:when test="${param.message == 'updated'}">
                    Cập nhật loại máy thành công.
                </c:when>

                <c:when test="${param.message == 'activated'}">
                    Hiện loại máy thành công.
                </c:when>

                <c:when test="${param.message == 'deactivated'}">
                    Ẩn loại máy thành công.
                </c:when>

                <c:when test="${param.message == 'duplicate'}">
                    Tên loại máy đã tồn tại.
                </c:when>

                <c:when test="${param.message == 'invalidName'}">
                    Tên loại máy không được để trống.
                </c:when>

                <c:when test="${param.message == 'notFound'}">
                    Không tìm thấy loại máy.
                </c:when>

                <c:when test="${param.message == 'invalidId'}">
                    Mã loại máy không hợp lệ.
                </c:when>

                <c:otherwise>
                    Thao tác không thành công.
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <!-- Them Category -->
    <div class="panel">

        <h2>Thêm loại máy</h2>

        <form action="${pageContext.request.contextPath}/admin/categories"
              method="post">

            <input type="hidden" name="action" value="create">

            <input type="text"
                   name="categoryName"
                   placeholder="Tên loại máy"
                   required>

            <input type="text"
                   name="description"
                   placeholder="Mô tả loại máy">

            <button type="submit">Thêm loại máy</button>

        </form>

    </div>

    <!-- Danh sach Category -->
    <div class="panel">

        <h2>Danh sách loại máy</h2>

        <!-- Tim kiem -->
        <form action="${pageContext.request.contextPath}/admin/categories"
              method="get">

            <input type="text"
                   name="keyword"
                   value="<c:out value='${keyword}'/>"
                   placeholder="Nhập tên loại máy">

            <button type="submit">Tìm kiếm</button>

            <a href="${pageContext.request.contextPath}/admin/categories">
                Xóa tìm kiếm
            </a>

        </form>

        <br>

        <table>

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Thông tin loại máy</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="category" items="${categories}">

                    <tr>

                        <td>${category.categoryId}</td>

                        <td>

                            <form class="edit-form"
                                  action="${pageContext.request.contextPath}/admin/categories"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="update">

                                <input type="hidden"
                                       name="categoryId"
                                       value="${category.categoryId}">

                                <input type="text"
                                       name="categoryName"
                                       value="<c:out value='${category.categoryName}'/>"
                                       required>

                                <input type="text"
                                       name="description"
                                       value="<c:out value='${category.description}'/>"
                                       placeholder="Mô tả">

                                <button type="submit">
                                    Lưu sửa đổi
                                </button>

                            </form>

                        </td>

                        <td>

                            <c:choose>

                                <c:when test="${category.status}">
                                    <span class="active">
                                        Đang hoạt động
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

                            <form action="${pageContext.request.contextPath}/admin/categories"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="toggleStatus">

                                <input type="hidden"
                                       name="categoryId"
                                       value="${category.categoryId}">

                                <c:choose>

                                    <c:when test="${category.status}">
                                        <button class="danger"
                                                type="submit">
                                            Ẩn loại máy
                                        </button>
                                    </c:when>

                                    <c:otherwise>
                                        <button class="success"
                                                type="submit">
                                            Hiện loại máy
                                        </button>
                                    </c:otherwise>

                                </c:choose>

                            </form>

                        </td>

                    </tr>

                </c:forEach>

                <c:if test="${empty categories}">
                    <tr>
                        <td colspan="4">
                            Không tìm thấy loại máy nào.
                        </td>
                    </tr>
                </c:if>

            </tbody>

        </table>

    </div>

</div>

</body>
</html>
