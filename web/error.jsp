<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!doctype html>
<html lang="vi">
<head>
  <meta charset="utf-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Không tìm thấy trang - SigmaWolf</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/error.css">
</head>
<body>
  <%@ include file="includes/icons.jsp" %>
  <%@ include file="includes/header.jsp" %>

  <main class="container error-page">
    <section class="error-card" aria-labelledby="error-title">
      <div class="error-code" aria-hidden="true">${errorStatus}</div>
      <h1 id="error-title">Lỗi</h1>
      <p>${errorMessage}</p>

      <div class="error-actions">
        <a class="btn btn--accent" href="${pageContext.request.contextPath}/home"><svg class="icon icon--solid"><use href="#i-home"/></svg>V&#7873; trang ch&#7911;</a>
      </div>

      <div class="error-links">
        <a href="${pageContext.request.contextPath}/index.jsp#featured">Điện thoại nổi bật</a>
        <a href="#">Khuyến mãi</a>
        <a href="#"><svg class="icon icon--sm"><use href="#i-headset"/></svg>Hỗ trợ 24/7: 1800 1234</a>
      </div>
    </section>
  </main>

  <%@ include file="includes/footer.jsp" %>
  <script src="${pageContext.request.contextPath}/js/main.js"></script>
</body>
</html>
