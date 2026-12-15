
<%@page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<%--
 Date: 13/12/2026
 Author: MinhTQ
 Description: Chuc nang mua ngay
 --%>
 
 
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">

    <title>Thanh toán - SigmaWolf</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/css/style.css">

    <style>
        .buy-checkout {
            padding: 35px 0 60px;
        }

        .checkout-title {
            color: #173353;
            margin-bottom: 25px;
        }

        .checkout-grid {
            display: grid;
            grid-template-columns: 1.5fr 1fr;
            gap: 25px;
            align-items: start;
        }

        .checkout-card {
            background: white;
            border: 1px solid #e3e9f1;
            border-radius: 12px;
            padding: 24px;
            margin-bottom: 20px;
        }

        .checkout-card h2 {
            font-size: 19px;
            color: #173353;
            margin-bottom: 20px;
        }

        .buy-product {
            display: flex;
            gap: 18px;
            align-items: center;
        }

        .buy-product img {
            width: 110px;
            height: 110px;
            object-fit: contain;
            border: 1px solid #e5eaf0;
            border-radius: 9px;
        }

        .buy-product h3 {
            font-size: 17px;
            color: #173353;
            margin-bottom: 8px;
        }

        .buy-product p {
            font-size: 14px;
            color: #718096;
            margin: 5px 0;
        }

        .buy-price {
            color: #dc3545;
            font-size: 18px;
            font-weight: 700;
        }

        .checkout-field {
            margin-bottom: 17px;
        }

        .checkout-field label {
            display: block;
            font-weight: 600;
            color: #173353;
            margin-bottom: 8px;
        }

        .checkout-field select,
        .checkout-field input {
            width: 100%;
            min-height: 44px;
            padding: 10px 12px;
            border: 1px solid #dce3eb;
            border-radius: 7px;
            outline: none;
        }

        .checkout-field input:focus,
        .checkout-field select:focus {
            border-color: #0878bf;
        }

        .voucher-form {
            display: flex;
            gap: 10px;
        }

        .voucher-form input {
            flex: 1;
            min-width: 0;
        }

        .btn-voucher {
            padding: 10px 18px;
            border: none;
            border-radius: 7px;
            background: #0878bf;
            color: white;
            font-weight: 600;
            cursor: pointer;
        }

        .summary-row {
            display: flex;
            justify-content: space-between;
            gap: 15px;
            margin-bottom: 15px;
            color: #526174;
            font-size: 14px;
        }

        .summary-total {
            border-top: 1px solid #e5eaf0;
            padding-top: 18px;
            margin-top: 18px;
            font-size: 17px;
            font-weight: 700;
            color: #173353;
        }

        .summary-total strong {
            color: #dc3545;
            font-size: 21px;
        }

        .payment-method {
            background: #f5f8fb;
            padding: 15px;
            border-radius: 8px;
            margin-top: 20px;
        }

        .payment-method strong {
            color: #173353;
        }

        .btn-place-order {
            display: block;
            width: 100%;
            min-height: 50px;
            margin-top: 22px;
            background: #d70018;
            border: none;
            border-radius: 9px;
            color: white;
            font-size: 16px;
            font-weight: 700;
            cursor: pointer;
        }

        .btn-place-order:hover {
            background: #b90015;
        }

        .message-success {
            padding: 12px;
            background: #e7f6ed;
            color: #198754;
            border-radius: 7px;
            margin-bottom: 15px;
        }

        .message-error {
            padding: 12px;
            background: #fce8e8;
            color: #dc3545;
            border-radius: 7px;
            margin-bottom: 15px;
        }

        .checkout-back {
            display: inline-block;
            margin-top: 20px;
            color: #0878bf;
            text-decoration: none;
        }

        @media(max-width: 800px) {
            .checkout-grid {
                grid-template-columns: 1fr;
            }
        }

        @media(max-width: 480px) {
            .checkout-card {
                padding: 16px;
            }

            .buy-product img {
                width: 85px;
                height: 85px;
            }

            .voucher-form {
                flex-direction: column;
            }
        }
    </style>
</head>

<body>

<%@ include file="includes/icons.jsp" %>
<%@ include file="includes/header.jsp" %>

<main class="container buy-checkout">

    <h1 class="checkout-title">Thanh toán đơn hàng</h1>

    <c:if test="${not empty error}">
        <div class="message-error">
            <c:out value="${error}"/>
        </div>
    </c:if>

    <c:if test="${not empty voucherSuccess}">
        <div class="message-success">
            <c:out value="${voucherSuccess}"/>
        </div>
    </c:if>

    <c:if test="${not empty voucherError}">
        <div class="message-error">
            <c:out value="${voucherError}"/>
        </div>
    </c:if>

    <div class="checkout-grid">

        <!-- THONG TIN DON HANG -->
        <section>

            <div class="checkout-card">

                <h2>Sản phẩm đặt mua</h2>

                <div class="buy-product">

                    <img
                        src="${pageContext.request.contextPath}/${product.imageUrl}"
                        alt="Product">

                    <div>

                        <h3>
                            <c:out value="${product.productName}"/>
                        </h3>

                        <p>
                            Màu sắc:
                            <strong>
                                <c:out value="${product.color}"/>
                            </strong>
                        </p>

                        <p>
                            Dung lượng:
                            <strong>
                                <c:out value="${product.storage}"/>
                            </strong>
                        </p>

                        <p>Số lượng: ${quantity}</p>

                        <div class="buy-price">
                            <fmt:formatNumber
                                value="${product.price}"
                                pattern="#,##0"/>đ
                        </div>

                    </div>

                </div>

            </div>


            <!-- DIA CHI VA VOUCHER -->
            <div class="checkout-card">

                <h2>Thông tin nhận hàng</h2>

                <form action="${pageContext.request.contextPath}/buy-now/checkout"
                      method="post">

                    <input type="hidden"
                           name="voucherCode"
                           value="${voucherCode}">

                    <div class="checkout-field">

                        <label>Địa chỉ giao hàng *</label>

                        <select name="addressId" required>

                            <option value="">
                                -- Chọn địa chỉ nhận hàng --
                            </option>

                            <c:forEach var="address"
                                       items="${addresses}">

                                <option value="${address.addressId}">

                                    <c:out value="${address.receiverName}"/>
                                    -
                                    <c:out value="${address.phone}"/>
                                    -
                                    <c:out value="${address.fullAddress}"/>

                                </option>

                            </c:forEach>

                        </select>

                        <c:if test="${empty addresses}">
                            <p style="color:#dc3545;margin-top:10px;">
                                Bạn chưa có địa chỉ nhận hàng.
                                Vui lòng thêm địa chỉ trong tài khoản.
                            </p>
                        </c:if>

                    </div>


                    <div class="checkout-field">

                        <label>Mã giảm giá</label>

                        <div class="voucher-form">

                            <input type="text"
                                   name="voucherCode"
                                   value="${voucherCode}"
                                   placeholder="Nhập mã voucher">

                            <button type="submit"
                                    name="action"
                                    value="applyVoucher"
                                    class="btn-voucher">
                                Áp dụng
                            </button>

                        </div>

                    </div>


                    <div class="payment-method">

                        <strong>Thanh toán khi nhận hàng (COD)</strong>

                        <p style="font-size:13px;color:#718096;margin-top:6px;">
                            Bạn thanh toán trực tiếp khi nhận điện thoại.
                        </p>

                    </div>


                    <!-- TOM TAT THANH TOAN -->
                    <div class="checkout-card"
                         style="padding:0;border:0;margin-top:25px;">

                        <h2>Chi tiết thanh toán</h2>

                        <div class="summary-row">
                            <span>Tiền hàng</span>

                            <strong>
                                <fmt:formatNumber
                                    value="${totalAmount}"
                                    pattern="#,##0"/>đ
                            </strong>
                        </div>

                        <div class="summary-row">
                            <span>Phí vận chuyển</span>

                            <strong>
                                <fmt:formatNumber
                                    value="${shippingFee}"
                                    pattern="#,##0"/>đ
                            </strong>
                        </div>

                        <div class="summary-row">
                            <span>Giảm giá</span>

                            <strong style="color:#198754;">
                                -
                                <fmt:formatNumber
                                    value="${discountAmount}"
                                    pattern="#,##0"/>đ
                            </strong>
                        </div>

                        <div class="summary-row summary-total">

                            <span>Tổng thanh toán</span>

                            <strong>
                                <fmt:formatNumber
                                    value="${finalAmount}"
                                    pattern="#,##0"/>đ
                            </strong>

                        </div>

                    </div>


                    <button type="submit"
                            name="action"
                            value="placeOrder"
                            class="btn-place-order"
                            ${empty addresses ? 'disabled' : ''}>

                        XÁC NHẬN ĐẶT HÀNG COD

                    </button>

                </form>

            </div>

        </section>

    </div>

    <a class="checkout-back"
       href="${pageContext.request.contextPath}/products/detail?id=${product.productId}">

        ← Quay lại sản phẩm

    </a>

</main>

<%@ include file="includes/footer.jsp" %>

</body>
</html>
