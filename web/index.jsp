<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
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
                <img class="hero__art" src="${pageContext.request.contextPath}/assets/hero.jpg" alt="C&#225;c m&#7851;u smartphone m&#7899;i">
                <div class="hero__content">
                    <span class="hero__tag">SIGMAWOLF EXCLUSIVE</span>
                    <h1>Kh&#225;m ph&#225; th&#7871; h&#7879;<br><em>smartphone m&#7899;i</em></h1>
                    <p>C&#244;ng ngh&#7879; hi&#7879;n &#273;&#7841;i. Tr&#7843;i nghi&#7879;m kh&#225;c bi&#7879;t.</p>
                    <a class="btn btn--accent" href="#featured">Kh&#225;m ph&#225; ngay <svg class="icon"><use href="#i-arrow"/></svg></a>
                </div>
            </section>

            <section aria-labelledby="h-brand">
                <div class="section-head">
                    <h2 id="h-brand">Ch&#7885;n theo h&#227;ng</h2>
                    <a class="link" href="#">Xem t&#7845;t c&#7843; <svg class="icon"><use href="#i-arrow"/></svg></a>
                </div>
                <div class="brands">
                    <a class="brand" href="#"><strong aria-hidden="true">APPLE</strong><span>Apple</span></a>
                    <a class="brand" href="#"><strong aria-hidden="true">SAMSUNG</strong><span>Samsung</span></a>
                    <a class="brand" href="#"><strong aria-hidden="true">XIAOMI</strong><span>Xiaomi</span></a>
                    <a class="brand" href="#"><strong aria-hidden="true">OPPO</strong><span>OPPO</span></a>
                    <a class="brand" href="#"><strong aria-hidden="true">HUAWEI</strong><span>Huawei</span></a>
                    <a class="brand" href="#"><strong aria-hidden="true">ASUS</strong><span>ASUS</span></a>
                    <a class="brand" href="#"><strong aria-hidden="true">REALME</strong><span>realme</span></a>
                    <a class="brand" href="#"><strong aria-hidden="true">HONOR</strong><span>HONOR</span></a>
                </div>
            </section>

            <section aria-labelledby="h-need">
                <div class="section-head"><h2 id="h-need">Ch&#7885;n theo nhu c&#7847;u</h2></div>
                <div class="needs">
                    <a href="#" class="need">
                        <img src="${pageContext.request.contextPath}/assets/need-gaming.jpg" alt="">
                        <span class="need__body"><span><b>Gaming</b><small>Hi&#7879;u n&#259;ng cao</small></span><span class="need__go"><svg class="icon"><use href="#i-arrow"/></svg></span></span>
                    </a>
                    <a href="#" class="need">
                        <img src="${pageContext.request.contextPath}/assets/need-battery.jpg" alt="">
                        <span class="need__body"><span><b>Pin tr&#226;u</b><small>Th&#7901;i l&#432;&#7907;ng d&#224;i</small></span><span class="need__go"><svg class="icon"><use href="#i-arrow"/></svg></span></span>
                    </a>
                    <a href="#" class="need">
                        <img src="${pageContext.request.contextPath}/assets/need-camera.jpg" alt="">
                        <span class="need__body"><span><b>Ch&#7909;p &#7843;nh</b><small>Camera t&#7889;t</small></span><span class="need__go"><svg class="icon"><use href="#i-arrow"/></svg></span></span>
                    </a>
                    <a href="#" class="need">
                        <img src="${pageContext.request.contextPath}/assets/need-popular.jpg" alt="">
                        <span class="need__body"><span><b>Ph&#7893; th&#244;ng</b><small>Gi&#225; h&#7907;p l&#253;</small></span><span class="need__go"><svg class="icon"><use href="#i-arrow"/></svg></span></span>
                    </a>
                    <a href="#" class="need">
                        <img src="${pageContext.request.contextPath}/assets/need-fold.jpg" alt="">
                        <span class="need__body"><span><b>&#272;i&#7879;n tho&#7841;i g&#7853;p</b><small>Thi&#7871;t k&#7871; g&#7853;p</small></span><span class="need__go"><svg class="icon"><use href="#i-arrow"/></svg></span></span>
                    </a>
                </div>
            </section>

            <section id="featured" aria-labelledby="h-featured">
                <div class="section-head">
                    <h2 id="h-featured">&#272;i&#7879;n tho&#7841;i n&#7893;i b&#7853;t</h2>
                    <div class="section-head__tools">
                        <a class="link" href="#">Xem t&#7845;t c&#7843; <svg class="icon"><use href="#i-arrow"/></svg></a>
                        <select name="sort" aria-label="S&#7855;p x&#7871;p">
                            <option value="">S&#7855;p x&#7871;p: N&#7893;i b&#7853;t</option>
                            <option value="price-asc">Gi&#225; t&#259;ng d&#7847;n</option>
                            <option value="price-desc">Gi&#225; gi&#7843;m d&#7847;n</option>
                            <option value="rating">&#272;&#225;nh gi&#225; cao</option>
                        </select>
                    </div>
                </div>

                <div class="products">
                    <article class="product">
                        <span class="product__tag tag--best">B&#225;n ch&#7841;y</span>
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch iPhone 16 128GB" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-iphone16.jpg" alt="iPhone 16 128GB">
                        <h3>iPhone 16 128GB</h3>
                        <div class="product__specs"><span>6.1"</span><span>8GB</span><span>128GB</span></div>
                        <div class="product__price"><b>21.990.000&#273;</b><s>24.990.000&#273;</s></div>
                        <div class="product__rating"><b>&#9733; 4.8</b> (12.5k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <span class="product__tag tag--sale">Gi&#7843;m gi&#225;</span>
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch Samsung Galaxy S25" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-s25.jpg" alt="Samsung Galaxy S25">
                        <h3>Samsung Galaxy S25</h3>
                        <div class="product__specs"><span>6.2"</span><span>12GB</span><span>256GB</span></div>
                        <div class="product__price"><b>18.990.000&#273;</b><s>21.990.000&#273;</s></div>
                        <div class="product__rating"><b>&#9733; 4.8</b> (8.7k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <span class="product__tag tag--new">M&#7899;i</span>
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch Xiaomi 15" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-xiaomi15.jpg" alt="Xiaomi 15">
                        <h3>Xiaomi 15</h3>
                        <div class="product__specs"><span>6.36"</span><span>12GB</span><span>256GB</span></div>
                        <div class="product__price"><b>16.990.000&#273;</b></div>
                        <div class="product__rating"><b>&#9733; 4.7</b> (6.2k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <span class="product__tag tag--hot">Hot</span>
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch OPPO Reno13 F" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-reno13f.jpg" alt="OPPO Reno13 F">
                        <h3>OPPO Reno13 F</h3>
                        <div class="product__specs"><span>6.67"</span><span>8GB</span><span>256GB</span></div>
                        <div class="product__price"><b>12.990.000&#273;</b></div>
                        <div class="product__rating"><b>&#9733; 4.7</b> (4.1k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch vivo V40 5G" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-v40.jpg" alt="vivo V40 5G">
                        <h3>vivo V40 5G</h3>
                        <div class="product__specs"><span>6.78"</span><span>12GB</span><span>256GB</span></div>
                        <div class="product__price"><b>14.990.000&#273;</b></div>
                        <div class="product__rating"><b>&#9733; 4.6</b> (3.8k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <span class="product__tag tag--best">B&#225;n ch&#7841;y</span>
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch iPhone 16 128GB" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-iphone16.jpg" alt="iPhone 16 128GB">
                        <h3>iPhone 16 128GB</h3>
                        <div class="product__specs"><span>6.1"</span><span>8GB</span><span>128GB</span></div>
                        <div class="product__price"><b>21.990.000&#273;</b><s>24.990.000&#273;</s></div>
                        <div class="product__rating"><b>&#9733; 4.8</b> (12.5k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <span class="product__tag tag--sale">Gi&#7843;m gi&#225;</span>
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch Samsung Galaxy S25" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-s25.jpg" alt="Samsung Galaxy S25">
                        <h3>Samsung Galaxy S25</h3>
                        <div class="product__specs"><span>6.2"</span><span>12GB</span><span>256GB</span></div>
                        <div class="product__price"><b>18.990.000&#273;</b><s>21.990.000&#273;</s></div>
                        <div class="product__rating"><b>&#9733; 4.8</b> (8.7k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <span class="product__tag tag--new">M&#7899;i</span>
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch Xiaomi 15" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-xiaomi15.jpg" alt="Xiaomi 15">
                        <h3>Xiaomi 15</h3>
                        <div class="product__specs"><span>6.36"</span><span>12GB</span><span>256GB</span></div>
                        <div class="product__price"><b>16.990.000&#273;</b></div>
                        <div class="product__rating"><b>&#9733; 4.7</b> (6.2k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <span class="product__tag tag--hot">Hot</span>
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch OPPO Reno13 F" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-reno13f.jpg" alt="OPPO Reno13 F">
                        <h3>OPPO Reno13 F</h3>
                        <div class="product__specs"><span>6.67"</span><span>8GB</span><span>256GB</span></div>
                        <div class="product__price"><b>12.990.000&#273;</b></div>
                        <div class="product__rating"><b>&#9733; 4.7</b> (4.1k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                    <article class="product">
                        <button type="button" class="product__like" aria-label="Y&#234;u th&#237;ch vivo V40 5G" aria-pressed="false"><svg class="icon"><use href="#i-heart"/></svg></button>
                        <img src="${pageContext.request.contextPath}/assets/p-v40.jpg" alt="vivo V40 5G">
                        <h3>vivo V40 5G</h3>
                        <div class="product__specs"><span>6.78"</span><span>12GB</span><span>256GB</span></div>
                        <div class="product__price"><b>14.990.000&#273;</b></div>
                        <div class="product__rating"><b>&#9733; 4.6</b> (3.8k &#273;&#225;nh gi&#225;)</div>
                        <a href="#" class="btn btn--primary">Xem chi ti&#7871;t</a>
                    </article>
                </div>
            </section>
        </main>

        <%@ include file="includes/footer.jsp" %>
        <script src="${pageContext.request.contextPath}/js/main.js"></script>
    </body>
</html>
