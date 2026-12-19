<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Giỏ hàng — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=21">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <h1>Giỏ hàng của bạn</h1>

    <c:choose>
        <c:when test="${empty lines}">
            <div class="empty-state">
                <span class="icon-tile icon-tile-lg"><ui:icon name="cart"/></span>
                <p>Giỏ hàng đang trống.</p>
                <a class="btn btn-primary" href="${ctx}/products">Mua sắm ngay</a>
            </div>
        </c:when>

        <c:otherwise>
            <div class="cart-layout">
                <div class="cart-items">
                    <c:forEach var="line" items="${lines}">
                        <div class="cart-row">
                            <a href="${ctx}/product?id=${line.variant.goodId}">
                                <img src="${ctx}${line.variant.goodImageUrl}" alt="<c:out value='${line.variant.goodName}'/>">
                            </a>

                            <div class="cart-row-info">
                                <a class="product-name" href="${ctx}/product?id=${line.variant.goodId}">
                                    <c:out value="${line.variant.goodName}"/>
                                </a>
                                <span class="cart-unit">
                                    <c:if test="${not empty line.variant.specLabel}"><c:out value="${line.variant.specLabel}"/> · </c:if>
                                    <fmt:formatNumber value="${line.variant.price}" type="number"/>đ / sản phẩm
                                </span>
                            </div>

                            <form class="cart-qty" method="post" action="${ctx}/cart">
                                <input type="hidden" name="action" value="update">
                                <input type="hidden" name="variantId" value="${line.variant.id}">
                                <input type="number" name="quantity" value="${line.quantity}" min="1">
                                <button class="btn btn-outline btn-sm" type="submit">Cập nhật</button>
                            </form>

                            <div class="cart-line-total">
                                <fmt:formatNumber value="${line.lineTotal}" type="number"/>đ
                            </div>

                            <form method="post" action="${ctx}/cart">
                                <input type="hidden" name="action" value="remove">
                                <input type="hidden" name="variantId" value="${line.variant.id}">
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
