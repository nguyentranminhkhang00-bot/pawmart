<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Giỏ hàng — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=8">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <h1>Giỏ hàng của bạn</h1>

    <c:choose>
        <c:when test="${empty lines}">
            <div class="empty-state">
                <p>🛒 Giỏ hàng đang trống.</p>
                <a class="btn btn-primary" href="${ctx}/products">Mua sắm ngay</a>
            </div>
        </c:when>

        <c:otherwise>
            <div class="cart-layout">
                <div class="cart-items">
                    <c:forEach var="line" items="${lines}">
                        <div class="cart-row">
                            <a href="${ctx}/product?id=${line.product.id}">
                                <img src="${ctx}${line.product.image}" alt="<c:out value='${line.product.name}'/>">
                            </a>

                            <div class="cart-row-info">
                                <a class="product-name" href="${ctx}/product?id=${line.product.id}">
                                    <c:out value="${line.product.name}"/>
                                </a>
                                <span class="cart-unit">
                                    <fmt:formatNumber value="${line.product.effectivePrice}" type="number"/>đ / sản phẩm
                                </span>
                            </div>

                            <form class="cart-qty" method="post" action="${ctx}/cart">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="productId" value="${line.product.id}">
                                <input type="number" name="quantity" value="${line.quantity}" min="1"
                                       max="${line.product.stock}">
                                <button class="btn btn-outline btn-sm" type="submit">Cập nhật</button>
                            </form>

                            <div class="cart-line-total">
                                <fmt:formatNumber value="${line.lineTotal}" type="number"/>đ
                            </div>

                            <form method="post" action="${ctx}/cart">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="productId" value="${line.product.id}">
                                <button class="link-danger" type="submit">Xoá</button>
                            </form>
                        </div>
                    </c:forEach>

                    <div class="cart-actions">
                        <a class="btn btn-outline" href="${ctx}/products">← Tiếp tục mua sắm</a>
                        <form method="post" action="${ctx}/cart">
                            <input type="hidden" name="action" value="clear">
                            <button class="link-danger" type="submit">Xoá toàn bộ giỏ</button>
                        </form>
                    </div>
                </div>

                <aside class="summary">
                    <h3>Tóm tắt đơn hàng</h3>
                    <div class="summary-row">
                        <span>Tạm tính</span>
                        <strong><fmt:formatNumber value="${subtotal}" type="number"/>đ</strong>
                    </div>
                    <div class="summary-row">
                        <span>Phí giao hàng</span>
                        <strong>
                            <c:choose>
                                <c:when test="${shippingFee == 0}">Miễn phí</c:when>
                                <c:otherwise><fmt:formatNumber value="${shippingFee}" type="number"/>đ</c:otherwise>
                            </c:choose>
                        </strong>
                    </div>
                    <c:if test="${shippingFee > 0}">
                        <p class="hint">Mua thêm <fmt:formatNumber value="${500000 - subtotal}" type="number"/>đ để được freeship.</p>
                    </c:if>
                    <div class="summary-total">
                        <span>Tổng cộng</span>
                        <strong><fmt:formatNumber value="${total}" type="number"/>đ</strong>
                    </div>
                    <a class="btn btn-primary btn-block" href="${ctx}/checkout">Tiến hành thanh toán</a>
                </aside>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
