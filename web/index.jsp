<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<!doctype html>
<html lang="vi">
    <head>
        <meta charset="utf-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>SigmaWolf - &#272;i&#7879;n tho&#7841;i ch&#237;nh h&#227;ng</title>
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link href="https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700;800&display=swap" rel="stylesheet">
        <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
    </head>
    <body>
        <%@ include file="includes/icons.jsp" %>
        <%@ include file="includes/header.jsp" %>

  <main class="container main">
        <section class="hero" aria-label="Banner">

            <c:choose>

                <%-- Co banner trong database --%>
                <c:when test="${not empty banners}">

                    <c:forEach var="banner"
                        items="${banners}"
                        varStatus="loop">

                 <img class="hero__art hero-banner-slide ${loop.first ? 'is-active' : ''}"
                      src="${pageContext.request.contextPath}/${banner.imageUrl}"
                      alt="SigmaWolf Banner ${loop.index + 1}">

                </c:forEach>

                </c:when>

                <%-- Khong co banner: hien banner mac dinh --%>
                <c:otherwise>

                    <img class="hero__art"
                         src="${pageContext.request.contextPath}/assets/hero.jpg"
                         alt="Các mẫu smartphone mới">

                    <div class="hero__content">

                        <span class="hero__tag">
                            SIGMAWOLF EXCLUSIVE
                        </span>

                        <h1>
                            Khám phá thế hệ<br>
                            <em>smartphone mới</em>
                        </h1>

                        <p>
                            Công nghệ hiện đại. Trải nghiệm khác biệt.
                        </p>

                        <a class="btn btn--accent" href="#featured">
                            Khám phá ngay
                        </a>

                    </div>

                </c:otherwise>

            </c:choose>

        </section>


    <!-- CHON THEO HANG -->
    <section aria-labelledby="h-brand">

        <div class="section-head">

            <h2 id="h-brand">Chọn theo hãng</h2>

            <a class="link"
               href="${pageContext.request.contextPath}/products">
                Xem tất cả
                <svg class="icon">
                    <use href="#i-arrow"/>
                </svg>
            </a>

        </div>

        <div class="brands">

            <c:forEach var="brand" items="${brands}">

                <a class="brand"
                   href="${pageContext.request.contextPath}/products?brandId=${brand.brandId}">

                    <!-- LOGO THUONG HIEU -->
                    <c:choose>

                        <c:when test="${not empty brand.logo}">

                            <img class="brand__logo"
                                 src="${pageContext.request.contextPath}/${brand.logo}"
                                 alt="${brand.brandName}">

                        </c:when>

                        <c:otherwise>

                            <span class="brand__fallback">
                                <c:out value="${brand.brandName}"/>
                            </span>

                        </c:otherwise>

                    </c:choose>

                    <!-- TEN THUONG HIEU -->
                    <span class="brand__name">
                        <c:out value="${brand.brandName}"/>
                    </span>

                </a>

            </c:forEach>

            <c:if test="${empty brands}">
                <div class="empty">
                    Hiện chưa có thương hiệu nào.
                </div>
            </c:if>

        </div>

    </section>


    <!-- CHON THEO NHU CAU -->
    <section aria-labelledby="h-need">

        <div class="section-head">
            <h2 id="h-need">Chọn theo nhu cầu</h2>
        </div>

        <div class="needs">

            <!-- GAMING -->
            <a href="${pageContext.request.contextPath}/products?categoryId=1"
               class="need">

                <img src="${pageContext.request.contextPath}/assets/need-gaming.jpg"
                     alt="Gaming">

                <span class="need__body">
                    <span>
                        <b>Gaming</b>
                        <small>Hiệu năng cao</small>
                    </span>

                    <span class="need__go">
                        <svg class="icon">
                            <use href="#i-arrow"/>
                        </svg>
                    </span>
                </span>

            </a>

            <!-- PIN TRAU -->
            <a href="${pageContext.request.contextPath}/products?categoryId=2"
               class="need">

                <img src="${pageContext.request.contextPath}/assets/need-battery.jpg"
                     alt="Pin trâu">

                <span class="need__body">
                    <span>
                        <b>Pin trâu</b>
                        <small>Thời lượng dài</small>
                    </span>

                    <span class="need__go">
                        <svg class="icon">
                            <use href="#i-arrow"/>
                        </svg>
                    </span>
                </span>

            </a>

            <!-- CHUP ANH -->
            <a href="${pageContext.request.contextPath}/products?categoryId=3"
               class="need">

                <img src="${pageContext.request.contextPath}/assets/need-camera.jpg"
                     alt="Chụp ảnh">

                <span class="need__body">
                    <span>
                        <b>Chụp ảnh</b>
                        <small>Camera tốt</small>
                    </span>

                    <span class="need__go">
                        <svg class="icon">
                            <use href="#i-arrow"/>
                        </svg>
                    </span>
                </span>

            </a>

            <!-- PHO THONG -->
            <a href="${pageContext.request.contextPath}/products?categoryId=4"
               class="need">

                <img src="${pageContext.request.contextPath}/assets/need-popular.jpg"
                     alt="Phổ thông">

                <span class="need__body">
                    <span>
                        <b>Phổ thông</b>
                        <small>Giá hợp lý</small>
                    </span>

                    <span class="need__go">
                        <svg class="icon">
                            <use href="#i-arrow"/>
                        </svg>
                    </span>
                </span>

            </a>

            <!-- DIEN THOAI GAP -->
            <a href="${pageContext.request.contextPath}/products?categoryId=5"
               class="need">

                <img src="${pageContext.request.contextPath}/assets/need-fold.jpg"
                     alt="Điện thoại gập">

                <span class="need__body">
                    <span>
                        <b>Điện thoại gập</b>
                        <small>Thiết kế gập</small>
                    </span>

                    <span class="need__go">
                        <svg class="icon">
                            <use href="#i-arrow"/>
                        </svg>
                    </span>
                </span>

            </a>

        </div>

    </section>


    <section id="featured" aria-labelledby="h-featured">

        <div class="section-head">

            <h2 id="h-featured">
                Điện thoại nổi bật
            </h2>

            <a class="link" href="http://localhost:9999/SigmaWolfProject_Team2/products">
                Xem tất cả
                <svg class="icon">
                    <use href="#i-arrow"/>
                </svg>
            </a>

        </div>

        <div class="products">

            <c:forEach var="product" items="${featuredProducts}">

                <article class="product">

                    <!-- Nhan noi bat -->
                    <c:if test="${product.featured}">
                        <span class="product__tag tag--best">
                            Nổi bật
                        </span>
                    </c:if>

                    <!-- Anh san pham -->
                    <c:choose>

                        <c:when test="${not empty product.imageUrl}">

                            <img
                                src="${pageContext.request.contextPath}/${product.imageUrl}"
                                alt="<c:out value='${product.productName}'/>"
                            >

                        </c:when>

                        <c:otherwise>

                            <div class="empty">
                                Chưa có hình ảnh
                            </div>

                        </c:otherwise>

                    </c:choose>

                    <!-- Ten san pham -->
                    <h3>
                        <c:out value="${product.productName}"/>
                        <c:out value="${product.storage}"/>
                    </h3>

                    <!-- Thong tin -->
                    <div class="product__specs">

                        <span>
                            <c:out value="${product.brandName}"/>
                        </span>

                        <span>
                            <c:out value="${product.categoryName}"/>
                        </span>

                    </div>

                    <!-- Gia ban -->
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
                                Tạm hết hàng
                            </c:otherwise>

                        </c:choose>

                    </div>

                    <a href="${pageContext.request.contextPath}/products/detail?id=${product.productId}"
                       class="btn btn--primary">
                        Xem chi tiết
                    </a>

                </article>

            </c:forEach>

            <c:if test="${empty featuredProducts}">

                <div class="empty">
                    Hiện chưa có sản phẩm nổi bật.
                </div>

            </c:if>

        </div>

    </section>
          
          
          
        <section id="newest" aria-labelledby="h-newest">

            <div class="section-head">

                <h2 id="h-newest">
                    Điện thoại mới nhất
                </h2>
                
                <a class="link" href="http://localhost:9999/SigmaWolfProject_Team2/products?sort=newest">
                Xem tất cả
                <svg class="icon">
                    <use href="#i-arrow"/>
                </svg>
            </a>

            </div>

            <div class="products">

                <c:forEach var="product" items="${newestProducts}">

                    <article class="product">

                        <span class="product__tag tag--new">
                            Mới
                        </span>

                        <c:choose>

                            <c:when test="${not empty product.imageUrl}">

                                <img
                                    src="${pageContext.request.contextPath}/${product.imageUrl}"
                                    alt="<c:out value='${product.productName}'/>"
                                >

                            </c:when>

                            <c:otherwise>

                                <div class="empty">
                                    Chưa có hình ảnh
                                </div>

                            </c:otherwise>

                        </c:choose>

                        <h3>
                            <c:out value="${product.productName}"/>
                            <c:out value="${product.storage}"/>
                        </h3>

                        <div class="product__specs">

                            <span>
                                <c:out value="${product.brandName}"/>
                            </span>

                            <span>
                                <c:out value="${product.categoryName}"/>
                            </span>

                        </div>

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

                        <div class="product__rating">
                            <c:choose>
                                <c:when test="${product.stockQuantity > 0}">
                                    Còn hàng
                                </c:when>
                                <c:otherwise>
                                    Tạm hết hàng
                                </c:otherwise>
                            </c:choose>
                        </div>

                        <a href="/products/detail?id=${product.productId}"
                           class="btn btn--primary">
                            Xem chi tiết
                        </a>

                    </article>

                </c:forEach>

                <c:if test="${empty newestProducts}">

                    <div class="empty">
                        Hiện chưa có sản phẩm mới.
                    </div>

                </c:if>

            </div>

        </section>

  </main>

  <%@ include file="includes/footer.jsp" %>
  <script src="${pageContext.request.contextPath}/js/main.js"></script>
  
  

<script>
document.addEventListener("DOMContentLoaded", function () {

    const banners = document.querySelectorAll(
        ".hero-banner-slide"
    );

    if (banners.length <= 1) {
        return;
    }

    let currentIndex = 0;

    const intervalTime = 5000;

    function showNextBanner() {

        // An banner hien tai
        banners[currentIndex].classList.remove("is-active");

        // Chuyen sang banner tiep theo
        currentIndex = (currentIndex + 1) % banners.length;

        // Hien banner moi
        banners[currentIndex].classList.add("is-active");
    }

    setInterval(showNextBanner, intervalTime);

});
</script>


</body>
</html>
