<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title><c:out value="${product.name}"/> — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=8">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <nav class="breadcrumb">
        <a href="${ctx}/">Trang chủ</a> /
        <a href="${ctx}/products?category=${product.categoryId}"><c:out value="${product.categoryName}"/></a> /
        <span><c:out value="${product.name}"/></span>
    </nav>

    <div class="detail-grid">
        <div class="detail-image">
            <img src="${ctx}${product.imageUrl}" alt="<c:out value='${product.name}'/>">
        </div>

        <div class="detail-info">
            <h1><c:out value="${product.name}"/></h1>

            <div class="detail-price">
                <span class="price price-lg"><fmt:formatNumber value="${product.price}" type="number"/>đ</span>
                <c:if test="${empty product.price}"> (giá theo phiên bản)</c:if>
            </div>

            <c:if test="${empty variants}">
                <p class="stock">❌ Tạm hết hàng</p>
            </c:if>

            <c:set var="firstAvailable" value=""/>
            <c:forEach var="v" items="${variants}">
                <c:if test="${not v.outOfStock and empty firstAvailable}">
                    <c:set var="firstAvailable" value="${v.id}"/>
                </c:if>
            </c:forEach>

            <form method="post" action="${ctx}/cart" class="detail-buy">
                <input type="hidden" name="action" value="add">

                <c:if test="${not empty variants}">
                    <div class="variant-list">
                        <c:forEach var="v" items="${variants}">
                            <label class="variant-option ${v.outOfStock ? 'out-of-stock' : ''}">
                                <input type="radio" name="variantId" value="${v.id}"
                                       ${v.outOfStock ? 'disabled' : ''}
                                       ${v.id == firstAvailable ? 'checked' : ''}>
                                <span><c:out value="${v.goodName}"/>
                                    <c:if test="${not empty v.specLabel}"> — <c:out value="${v.specLabel}"/></c:if><br>
                                    <small><fmt:formatNumber value="${v.price}" type="number"/>đ
                                    ${v.outOfStock ? ' · Hết hàng' : ''}</small>
                                </span>
                            </label>
                        </c:forEach>
                    </div>
                </c:if>

                <label>
                    Số lượng
                    <input type="number" name="quantity" value="1" min="1">
                </label>
                <button class="btn btn-primary btn-lg" type="submit"
                        ${empty variants or empty firstAvailable ? 'disabled' : ''}>
                    Thêm vào giỏ
                </button>
            </form>

            <ul class="policy-list">
                <li>🚚 Giao nhanh 2 giờ nội thành Đà Nẵng</li>
                <li>↩️ Đổi trả miễn phí trong 7 ngày</li>
            </ul>
        </div>
    </div>

    <section class="section">
        <h2>Mô tả sản phẩm</h2>
        <p class="description"><c:out value="${product.description}"/></p>
    </section>

    <c:if test="${not empty related}">
        <section class="section">
            <h2>Sản phẩm tương tự</h2>
            <div class="product-grid">
                <c:forEach var="p" items="${related}">
                    <%@ include file="/WEB-INF/views/parts/product-card.jsp" %>
                </c:forEach>
            </div>
        </section>
    </c:if>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
