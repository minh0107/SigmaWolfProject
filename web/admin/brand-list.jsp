<%--
 Date: 12/12/2026
 Author: MinhTQ
 Description: Brand List JSP
 --%>
 
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Quản lý thương hiệu - SigmaWolf</title>
    
    <a href="http://localhost:9999/SigmaWolfProject_Team2/" class="btn btn--primary" color="blue" style="margin-bottom: 15px;">
    ← Về trang chủ
    </a>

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
            background: white;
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
    </style>
</head>

<body>

<div class="container">

    <h1>Quản lý thương hiệu</h1>

    <!-- Thong bao -->
    <c:if test="${not empty param.message}">
        <div class="message">
            <c:choose>
                <c:when test="${param.message == 'created'}">
                    Thêm thương hiệu thành công.
                </c:when>
                <c:when test="${param.message == 'updated'}">
                    Cập nhật thương hiệu thành công.
                </c:when>
                <c:when test="${param.message == 'activated'}">
                    Kích hoạt thương hiệu thành công.
                </c:when>
                <c:when test="${param.message == 'deactivated'}">
                    Ẩn thương hiệu thành công.
                </c:when>
                <c:when test="${param.message == 'duplicate'}">
                    Tên thương hiệu đã tồn tại.
                </c:when>
                <c:when test="${param.message == 'invalidName'}">
                    Tên thương hiệu không được để trống.
                </c:when>
                <c:when test="${param.message == 'notFound'}">
                    Không tìm thấy thương hiệu.
                </c:when>
                <c:otherwise>
                    Thao tác không thành công.
                </c:otherwise>
            </c:choose>
        </div>
    </c:if>

    <!-- Them thuong hieu -->
    <div class="panel">

        <h2>Thêm thương hiệu</h2>

        <form action="${pageContext.request.contextPath}/admin/brands"
              method="post">

            <input type="hidden" name="action" value="create">

            <input type="text"
                   name="brandName"
                   placeholder="Tên thương hiệu"
                   required>

            <input type="text"
                   name="logo"
                   placeholder="Đường dẫn logo">

            <input type="text"
                   name="description"
                   placeholder="Mô tả">

            <button type="submit">Thêm thương hiệu</button>

        </form>

    </div>

    <!-- Tim kiem -->
    <div class="panel">

        <h2>Danh sách thương hiệu</h2>

        <form action="${pageContext.request.contextPath}/admin/brands"
              method="get">

            <input type="text"
                   name="keyword"
                   value="<c:out value='${keyword}'/>"
                   placeholder="Nhập tên thương hiệu">

            <button type="submit">Tìm kiếm</button>

            <a href="${pageContext.request.contextPath}/admin/brands">
                Xóa tìm kiếm
            </a>

        </form>

        <br>

        <table>

            <thead>
                <tr>
                    <th>ID</th>
                    <th>Thông tin thương hiệu</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>

            <tbody>

                <c:forEach var="brand" items="${brands}">

                    <tr>
                        <td>${brand.brandId}</td>

                        <td>

                            <form class="edit-form"
                                  action="${pageContext.request.contextPath}/admin/brands"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="update">

                                <input type="hidden"
                                       name="brandId"
                                       value="${brand.brandId}">

                                <input type="text"
                                       name="brandName"
                                       value="<c:out value='${brand.brandName}'/>"
                                       required>

                                <input type="text"
                                       name="logo"
                                       value="<c:out value='${brand.logo}'/>"
                                       placeholder="Logo">

                                <input type="text"
                                       name="description"
                                       value="<c:out value='${brand.description}'/>"
                                       placeholder="Mô tả">

                                <button type="submit">Lưu sửa đổi</button>

                            </form>

                        </td>

                        <td>
                            <c:choose>
                                <c:when test="${brand.status}">
                                    <span class="active">Đang hoạt động</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="inactive">Đã ẩn</span>
                                </c:otherwise>
                            </c:choose>
                        </td>

                        <td>

                            <form action="${pageContext.request.contextPath}/admin/brands"
                                  method="post">

                                <input type="hidden"
                                       name="action"
                                       value="toggleStatus">

                                <input type="hidden"
                                       name="brandId"
                                       value="${brand.brandId}">

                                <c:choose>
                                    <c:when test="${brand.status}">
                                        <button class="danger" type="submit">
                                            Ẩn hãng
                                        </button>
                                    </c:when>
                                    <c:otherwise>
                                        <button class="success" type="submit">
                                            Hiện hãng
                                        </button>
                                    </c:otherwise>
                                </c:choose>

                            </form>

                        </td>
                    </tr>

                </c:forEach>

                <c:if test="${empty brands}">
                    <tr>
                        <td colspan="4">
                            Không tìm thấy thương hiệu nào.
                        </td>
                    </tr>
                </c:if>

            </tbody>

        </table>

    </div>

</div>

</body>
</html>
