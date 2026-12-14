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
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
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
            <img src="${ctx}${product.image}" alt="<c:out value='${product.name}'/>">
        </div>

        <div class="detail-info">
            <span class="product-brand"><c:out value="${product.brand}"/></span>
            <h1><c:out value="${product.name}"/></h1>

            <div class="detail-price">
                <span class="price price-lg"><fmt:formatNumber value="${product.effectivePrice}" type="number"/>đ</span>
                <c:if test="${product.onSale}">
                    <span class="price-old"><fmt:formatNumber value="${product.price}" type="number"/>đ</span>
                    <span class="badge-sale">-${product.discountPercent}%</span>
                </c:if>
            </div>

            <p class="stock">
                <c:choose>
                    <c:when test="${product.stock > 0}">
                        ✅ Còn hàng (<strong>${product.stock}</strong> sản phẩm)
                    </c:when>
                    <c:otherwise>
                        ❌ Tạm hết hàng
                    </c:otherwise>
                </c:choose>
                · Đã bán ${product.soldCount}
            </p>

            <form method="post" action="${ctx}/cart" class="detail-buy">
                <input type="hidden" name="action" value="add">
                <input type="hidden" name="productId" value="${product.id}">
                <label>
                    Số lượng
                    <input type="number" name="quantity" value="1" min="1" max="${product.stock}">
                </label>
                <button class="btn btn-primary btn-lg" type="submit" ${product.stock == 0 ? 'disabled' : ''}>
                    Thêm vào giỏ
                </button>
            </form>

            <ul class="policy-list">
                <li>🚚 Giao nhanh 2 giờ nội thành Đà Nẵng</li>
                <li>📦 Freeship cho đơn từ 500.000đ</li>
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
