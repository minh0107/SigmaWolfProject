<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="currentPath"
       value="${empty requestScope['jakarta.servlet.forward.servlet_path']
                ? pageContext.request.servletPath
                : requestScope['jakarta.servlet.forward.servlet_path']}"/>
<div class="topbar">
    <div class="container topbar__inner">
        <ul class="topbar__perks">
            <li><svg class="icon"><use href="#i-truck"/></svg>Mi&#7877;n ph&#237; v&#7853;n chuy&#7875;n cho &#273;&#417;n t&#7915; 1.000.000&#273;</li>
            <li><svg class="icon"><use href="#i-shield"/></svg>B&#7843;o h&#224;nh ch&#237;nh h&#227;ng 12 th&#225;ng</li>
            <li><svg class="icon"><use href="#i-headset"/></svg>H&#7895; tr&#7907; 24/7: 1800 1234</li>
        </ul>
        <div class="topbar__auth"><a href="#">&#272;&#259;ng nh&#7853;p</a><span>|</span><a href="#">&#272;&#259;ng k&#253;</a></div>
    </div>
</div>

<header class="header">
    <div class="container header__inner">
        <button class="menu-toggle" type="button" aria-label="M&#7903; menu" aria-expanded="false"><svg class="icon"><use href="#i-menu"/></svg></button>
        <a class="logo" href="${pageContext.request.contextPath}/index.jsp"><img src="${pageContext.request.contextPath}/assets/logo.png" alt="" width="46" height="35">SigmaWolf</a>
        <form class="search" action="${pageContext.request.contextPath}/index.jsp" method="get" role="search">
            <svg class="icon"><use href="#i-search"/></svg>
            <input type="search" name="q" placeholder="T&#236;m ki&#7871;m &#273;i&#7879;n tho&#7841;i, th&#432;&#417;ng hi&#7879;u..." aria-label="T&#236;m ki&#7871;m">
            <button class="btn btn--primary" type="submit" aria-label="T&#236;m"><svg class="icon"><use href="#i-search"/></svg></button>
        </form>
        <div class="header__actions">
            <a href="${pageContext.request.contextPath}/cart" class="action"><span class="cart"><svg class="icon icon--lg"><use href="#i-cart"/></svg><b class="badge">${empty sessionScope.cartCount ? 0 : sessionScope.cartCount}</b></span>Gi&#7887; h&#224;ng</a>
            <a href="#" class="action"><svg class="icon icon--lg"><use href="#i-user"/></svg>T&#224;i kho&#7843;n<svg class="icon icon--sm"><use href="#i-down"/></svg></a>
        </div>
    </div>
</header>

<nav class="nav" aria-label="Menu ch&#237;nh">
    <ul class="container nav__list">
        <li class="${currentPath eq '/index.jsp' or currentPath eq '/' or currentPath eq '/home' ? 'is-active' : ''}">
            <a href="${pageContext.request.contextPath}/index.jsp">
                <svg class="icon icon--solid"><use href="#i-home"/></svg>
                Trang chủ
            </a>
        </li>
        <li class="has-sub"><a href="#">&#272;i&#7879;n tho&#7841;i<svg class="icon icon--sm"><use href="#i-down"/></svg></a>
            <ul class="sub"><li><a href="#">Apple</a></li><li><a href="#">Samsung</a></li><li><a href="#">Xiaomi</a></li><li><a href="#">OPPO</a></li></ul></li>
        <li class="has-sub"><a href="#">Ph&#7909; ki&#7879;n<svg class="icon icon--sm"><use href="#i-down"/></svg></a>
            <ul class="sub"><li><a href="#">Tai nghe</a></li><li><a href="#">S&#7841;c &amp; c&#225;p</a></li><li><a href="#">&#7888;p l&#432;ng</a></li></ul></li>
        <li class="${currentPath eq '/vouchers' or currentPath eq '/vouchers.jsp' ? 'is-active' : ''}">
            <a href="${pageContext.request.contextPath}/vouchers">
                Khuyến mãi
            </a>
        </li>
        <li class="${currentPath eq '/reviews' or currentPath eq '/reviews.jsp' ? 'is-active' : ''}">
            <a href="${pageContext.request.contextPath}/reviews">
                Đánh giá
            </a>
        </li>
        <li class="${currentPath eq '/orders' or currentPath eq '/orders.jsp' or currentPath eq '/order-detail.jsp' ? 'is-active' : ''}">
            <a href="${pageContext.request.contextPath}/orders">
                Đơn Hàng Của Bạn
            </a>
        </li>
        <c:if test="${sessionScope.role eq 'ADMIN' or sessionScope.role eq 'admin'}">
            <li class="has-sub"><a href="${pageContext.request.contextPath}/admin/dashboard">Qu&#7843;n tr&#7883;<svg class="icon icon--sm"><use href="#i-down"/></svg></a>
                <ul class="sub">
                    <li><a href="${pageContext.request.contextPath}/admin/dashboard">Dashboard &amp; Doanh thu</a></li>
                    <li><a href="${pageContext.request.contextPath}/admin/orders">Qu&#7843;n l&#253; &#273;&#417;n h&#224;ng</a></li>
                    <li><a href="${pageContext.request.contextPath}/admin/vouchers">Qu&#7843;n l&#253; Voucher</a></li>
                    <li><a href="${pageContext.request.contextPath}/admin/reviews">Qu&#7843;n l&#253; &#273;&#225;nh gi&#225;</a></li>
                </ul>
            </li>
        </c:if>
    </ul>
</nav>
