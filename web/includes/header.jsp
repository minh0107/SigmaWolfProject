<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<c:set var="currentPath"
       value="${empty requestScope['jakarta.servlet.forward.servlet_path']
                ? pageContext.request.servletPath
                : requestScope['jakarta.servlet.forward.servlet_path']}"/>

<!-- ================= TOPBAR ================= -->

<div class="topbar">
    <div class="container topbar__inner">

        <ul class="topbar__perks">

            <li>
                <svg class="icon"><use href="#i-truck"/></svg>
                Miễn phí vận chuyển cho đơn từ 10.000.000đ
            </li>

            <li>
                <svg class="icon"><use href="#i-shield"/></svg>
                Bảo hành chính hãng 12 tháng
            </li>

            <li>
                <svg class="icon"><use href="#i-headset"/></svg>
                Hỗ trợ 24/7: 1800 1234
            </li>

        </ul>

        <div class="topbar__auth">

            <a href="${pageContext.request.contextPath}/login">
                Đăng nhập
            </a>

            <span>|</span>

            <a href="${pageContext.request.contextPath}/register">
                Đăng ký
            </a>

        </div>
    </div>
</div>

<!-- ================= HEADER ================= -->

<header class="header">
    <div class="container header__inner">

        <button class="menu-toggle" type="button"
                aria-label="Mở menu" aria-expanded="false">

            <svg class="icon">
                <use href="#i-menu"/>
            </svg>

        </button>

        <a class="logo"
           href="${pageContext.request.contextPath}/home">

            <img src="${pageContext.request.contextPath}/assets/logo.png"
                 alt="" width="46" height="35">

            SigmaWolf
        </a>

        <!-- TIM KIEM -->

        <form class="search"
              action="${pageContext.request.contextPath}/index.jsp"
              method="get" role="search">

            <svg class="icon">
                <use href="#i-search"/>
            </svg>

            <input type="search" name="q"
                   placeholder="Tìm kiếm điện thoại, thương hiệu..."
                   aria-label="Tìm kiếm">

            <button class="btn btn--primary"
                    type="submit" aria-label="Tìm">

                <svg class="icon">
                    <use href="#i-search"/>
                </svg>

            </button>

        </form>

        <div class="header__actions">

            <!-- GIO HANG -->

            <a href="${pageContext.request.contextPath}/cart"
               class="action">

                <span class="cart">

                    <svg class="icon icon--lg">
                        <use href="#i-cart"/>
                    </svg>

                    <b class="badge">
                        ${empty sessionScope.cartCount ? 0 : sessionScope.cartCount}
                    </b>

                </span>

                Giỏ hàng
            </a>

            <!-- TAI KHOAN -->

            <a href="${pageContext.request.contextPath}/account"
               class="action">

                <svg class="icon icon--lg">
                    <use href="#i-user"/>
                </svg>

                Tài khoản

                <svg class="icon icon--sm">
                    <use href="#i-down"/>
                </svg>

            </a>

        </div>
    </div>
</header>

<!-- ================= MENU ================= -->

<nav class="nav" aria-label="Menu chính">

    <ul class="container nav__list">

        <!-- TRANG CHU -->

        <li class="${currentPath eq '/index.jsp'
                     or currentPath eq '/'
                     or currentPath eq '/home'
                     ? 'is-active' : ''}">

            <a href="${pageContext.request.contextPath}/home">

                <svg class="icon icon--solid">
                    <use href="#i-home"/>
                </svg>

                Trang chủ

            </a>
        </li>

        <!-- DIEN THOAI -->

        <li class="has-sub">

            <a href="${pageContext.request.contextPath}/products">

                Điện thoại

                <svg class="icon icon--sm">
                    <use href="#i-down"/>
                </svg>

            </a>

            <ul class="sub">

                <!-- THUONG HIEU TU DATABASE -->

                <c:forEach var="brand"
                           items="${brands}"
                           begin="0"
                           end="8">

                    <li>

                        <a href="${pageContext.request.contextPath}/products?brandId=${brand.brandId}">

                            <c:out value="${brand.brandName}"/>

                        </a>

                    </li>

                </c:forEach>

                <li class="sub__all">

                    <a href="${pageContext.request.contextPath}/products">

                        Xem tất cả thương hiệu
                        <span>→</span>

                    </a>

                </li>

            </ul>

        </li>

        <!-- PHU KIEN -->

        <li class="has-sub">

            <a href="#">

                Phụ kiện

                <svg class="icon icon--sm">
                    <use href="#i-down"/>
                </svg>

            </a>

            <ul class="sub">

                <li><a href="#">Tai nghe</a></li>
                <li><a href="#">Sạc &amp; cáp</a></li>
                <li><a href="#">Ốp lưng</a></li>

            </ul>

        </li>

        <!-- KHUYEN MAI -->

        <li class="${currentPath eq '/vouchers'
                     or currentPath eq '/vouchers.jsp'
                     ? 'is-active' : ''}">

            <a href="${pageContext.request.contextPath}/vouchers">

                Khuyến mãi

            </a>

        </li>

        <!-- DANH GIA -->

        <li class="${currentPath eq '/reviews'
                     or currentPath eq '/reviews.jsp'
                     ? 'is-active' : ''}">

            <a href="${pageContext.request.contextPath}/reviews">

                Đánh giá

            </a>

        </li>

        <!-- DON HANG -->

        <li class="${currentPath eq '/orders'
                     or currentPath eq '/orders.jsp'
                     or currentPath eq '/order-detail.jsp'
                     ? 'is-active' : ''}">

            <a href="${pageContext.request.contextPath}/orders">

                Đơn hàng của bạn

            </a>

        </li>

        <!-- QUAN TRI ADMIN -->

        <c:if test="${sessionScope.role eq 'ADMIN'
                      or sessionScope.role eq 'admin'}">

            <li class="has-sub">

                <a href="${pageContext.request.contextPath}/admin/dashboard">

                    Quản trị

                    <svg class="icon icon--sm">
                        <use href="#i-down"/>
                    </svg>

                </a>

                <ul class="sub">

                    <li>
                        <a href="${pageContext.request.contextPath}/admin/dashboard">
                            Dashboard &amp; Doanh thu
                        </a>
                    </li>

                    <li>
                        <a href="${pageContext.request.contextPath}/admin/orders">
                            Quản lý đơn hàng
                        </a>
                    </li>

                    <li>
                        <a href="${pageContext.request.contextPath}/admin/vouchers">
                            Quản lý Voucher
                        </a>
                    </li>

                    <li>
                        <a href="${pageContext.request.contextPath}/admin/reviews">
                            Quản lý đánh giá
                        </a>
                    </li>

                </ul>

            </li>

        </c:if>

    </ul>

</nav>