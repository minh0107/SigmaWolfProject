<%@page pageEncoding="UTF-8"%>
<div class="topbar">
  <div class="container topbar__inner">
    <ul class="topbar__perks">
      <li><svg class="icon"><use href="#i-truck"/></svg>Mi&#7877;n ph&#237; v&#7853;n chuy&#7875;n cho &#273;&#417;n t&#7915; 10.000.000&#273;</li>
      <li><svg class="icon"><use href="#i-shield"/></svg>B&#7843;o h&#224;nh ch&#237;nh h&#227;ng 12 th&#225;ng</li>
      <li><svg class="icon"><use href="#i-headset"/></svg>H&#7895; tr&#7907; 24/7: 1800 1234</li>
    </ul>
    <div class="topbar__auth"><a href="#">&#272;&#259;ng nh&#7853;p</a><span>|</span><a href="#">&#272;&#259;ng k&#253;</a></div>
  </div>
</div>

<header class="header">
  <div class="container header__inner">
    <button class="menu-toggle" type="button" aria-label="M&#7903; menu" aria-expanded="false"><svg class="icon"><use href="#i-menu"/></svg></button>
    <a class="logo" href="${pageContext.request.contextPath}/home"><img src="${pageContext.request.contextPath}/assets/logo.png" alt="" width="46" height="35">SigmaWolf</a>
    <form class="search" action="${pageContext.request.contextPath}/index.jsp" method="get" role="search">
      <svg class="icon"><use href="#i-search"/></svg>
      <input type="search" name="q" placeholder="T&#236;m ki&#7871;m &#273;i&#7879;n tho&#7841;i, th&#432;&#417;ng hi&#7879;u..." aria-label="T&#236;m ki&#7871;m">
      <button class="btn btn--primary" type="submit" aria-label="T&#236;m"><svg class="icon"><use href="#i-search"/></svg></button>
    </form>
    <div class="header__actions">
      <a href="#" class="action"><span class="cart"><svg class="icon icon--lg"><use href="#i-cart"/></svg><b class="badge">2</b></span>Gi&#7887; h&#224;ng</a>
      <a href="#" class="action"><svg class="icon icon--lg"><use href="#i-user"/></svg>T&#224;i kho&#7843;n<svg class="icon icon--sm"><use href="#i-down"/></svg></a>
    </div>
  </div>
</header>



<nav class="nav" aria-label="Menu chính">
    <ul class="container nav__list">

        <!-- TRANG CHU -->
        <li class="is-active">
            <a href="${pageContext.request.contextPath}/home">
                <svg class="icon icon--solid">
                    <use href="#i-home"/>
                </svg>
                Trang ch&#7911;
            </a>
        </li>

        
        <!-- MENU DIEN THOAI -->
        <li class="has-sub">
            <a href="${pageContext.request.contextPath}/products">
                Điện thoại
                <svg class="icon icon--sm">
                    <use href="#i-down"/>
                </svg>
            </a>

            <ul class="sub">

                <!-- Hien thi toi da 9 thuong hieu -->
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

                <!-- XEM TAT CA -->
                <li class="sub__all">
                    <a href="${pageContext.request.contextPath}/products">
                        Xem tất cả thương hiệu
                        <span>→</span>
                    </a>
                </li>

            </ul>
        </li>


        <!-- KHUYEN MAI -->
        <li>
            <a href="#">
                Khuy&#7871;n m&#227;i
            </a>
        </li>

        <!-- DON HANG -->
        <li>
            <a href="${pageContext.request.contextPath}/orders">
                &#272;&#417;n h&#224;ng c&#7911;a b&#7841;n
            </a>
        </li>

    </ul>
</nav>


