
<%@page pageEncoding="UTF-8"%>

<div class="topbar">
    <div class="container topbar__inner">
        <ul class="topbar__perks">
            <li><svg class="icon"><use href="#i-truck"/></svg>Miễn phí vận chuyển cho đơn từ 10.000.000đ</li>
            <li><svg class="icon"><use href="#i-shield"/></svg>Bảo hành chính hãng 12 tháng</li>
            <li><svg class="icon"><use href="#i-headset"/></svg>Hỗ trợ 24/7: 1800 1234</li>
        </ul>

        <div class="topbar__auth">
            <a href="${pageContext.request.contextPath}/login">Đăng nhập</a>
            <span>|</span>
            <a href="#">Đăng ký</a>
        </div>
    </div>
</div>

<header class="header">
    <div class="container header__inner">

        <button class="menu-toggle" type="button"
                aria-label="Mở menu" aria-expanded="false">
            <svg class="icon"><use href="#i-menu"/></svg>
        </button>

        <a class="logo" href="${pageContext.request.contextPath}/home">
            <img src="${pageContext.request.contextPath}/assets/logo.png"
                 alt="" width="46" height="35">
            SigmaWolf
        </a>

        <form class="search"
              action="${pageContext.request.contextPath}/index.jsp"
              method="get" role="search">

            <svg class="icon"><use href="#i-search"/></svg>

            <input type="search" name="q"
                   placeholder="Tìm kiếm điện thoại, thương hiệu..."
                   aria-label="Tìm kiếm">

            <button class="btn btn--primary" type="submit"
                    aria-label="Tìm">
                <svg class="icon"><use href="#i-search"/></svg>
            </button>
        </form>

        <div class="header__actions">

            <!-- GIỎ HÀNG -->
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

            <!-- TÀI KHOẢN -->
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


<!-- MENU ĐIỀU HƯỚNG -->
<nav class="nav" aria-label="Menu chính">

    <ul class="container nav__list">

        <!-- TRANG CHỦ -->
        <li class="is-active">
            <a href="${pageContext.request.contextPath}/home">
                <svg class="icon icon--solid">
                    <use href="#i-home"/>
                </svg>
                Trang chủ
            </a>
        </li>

        <!-- MENU ĐIỆN THOẠI -->
        <li class="has-sub">

            <a href="${pageContext.request.contextPath}/products">
                Điện thoại

                <svg class="icon icon--sm">
                    <use href="#i-down"/>
                </svg>
            </a>

            <ul class="sub">

                <!-- HIỂN THỊ THƯƠNG HIỆU TỪ DATABASE -->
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

                <!-- XEM TẤT CẢ -->
                <li class="sub__all">
                    <a href="${pageContext.request.contextPath}/products">
                        Xem tất cả thương hiệu
                        <span>→</span>
                    </a>
                </li>

            </ul>
        </li>

        <!-- KHUYẾN MÃI -->
        <li>
            <a href="#">
                Khuyến mãi
            </a>
        </li>

        <!-- ĐƠN HÀNG -->
        <li>
            <a href="${pageContext.request.contextPath}/orders">
                Đơn hàng của bạn
            </a>
        </li>

    </ul>
</nav>
