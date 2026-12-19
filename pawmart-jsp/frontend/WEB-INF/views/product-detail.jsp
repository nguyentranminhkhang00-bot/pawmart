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
    <title><c:out value="${product.name}"/> — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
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
                <p class="stock"><ui:icon name="x-circle" size="16"/> Tạm hết hàng</p>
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
                    <div class="variant-field">
                        <span class="field-label">Chọn phiên bản</span>
                        <div class="variant-list" role="radiogroup" aria-label="Chọn phiên bản sản phẩm">
                            <c:forEach var="v" items="${variants}">
                                <label class="variant-option ${v.outOfStock ? 'out-of-stock' : ''}">
                                    <input type="radio" name="variantId" value="${v.id}"
                                           data-price="${v.price}"
                                           ${v.outOfStock ? 'disabled' : ''}
                                           ${v.id == firstAvailable ? 'checked' : ''}>
                                    <span class="variant-radio" aria-hidden="true"></span>
                                    <span class="variant-body">
                                        <span class="variant-spec">
                                            <c:choose>
                                                <c:when test="${not empty v.specLabel}"><c:out value="${v.specLabel}"/></c:when>
                                                <c:otherwise><c:out value="${v.goodName}"/></c:otherwise>
                                            </c:choose>
                                        </span>
                                        <span class="variant-price"><fmt:formatNumber value="${v.price}" type="number"/>đ</span>
                                        <c:if test="${v.outOfStock}">
                                            <span class="variant-badge">Hết hàng</span>
                                        </c:if>
                                    </span>
                                </label>
                            </c:forEach>
                        </div>
                    </div>
                </c:if>

                <div class="detail-actions">
                    <div class="qty-field">
                        <label class="field-label" for="detailQuantity">Số lượng</label>
                        <div class="qty-stepper">
                            <button type="button" class="qty-btn" data-qty-step="-1" aria-label="Giảm số lượng">
                                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor"
                                     stroke-width="2.2" stroke-linecap="round" aria-hidden="true">
                                    <path d="M5 12h14"/>
                                </svg>
                            </button>
                            <input id="detailQuantity" type="number" name="quantity" value="1" min="1"
                                   inputmode="numeric" aria-label="Số lượng">
                            <button type="button" class="qty-btn" data-qty-step="1" aria-label="Tăng số lượng">
                                <svg viewBox="0 0 24 24" width="16" height="16" fill="none" stroke="currentColor"
                                     stroke-width="2.2" stroke-linecap="round" aria-hidden="true">
                                    <path d="M12 5v14M5 12h14"/>
                                </svg>
                            </button>
                        </div>
                    </div>
                    <button class="btn btn-primary btn-lg detail-add-btn" type="submit"
                            ${empty variants or empty firstAvailable ? 'disabled' : ''}>
                        <svg viewBox="0 0 24 24" width="19" height="19" fill="none" stroke="currentColor"
                             stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
                            <path d="M3 4h2l2.4 10.2a2 2 0 0 0 2 1.6h7.8a2 2 0 0 0 2-1.6L21 8H6"/>
                            <circle cx="10" cy="20" r="1.4"/>
                            <circle cx="17" cy="20" r="1.4"/>
                        </svg>
                        <span>Thêm vào giỏ hàng</span>
                    </button>
                </div>
            </form>

            <ul class="policy-list">
                <li>
                    <span class="policy-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor"
                             stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M3 6h11v9H3z"/>
                            <path d="M14 9h4l3 3v3h-7z"/>
                            <circle cx="7" cy="17" r="1.6"/>
                            <circle cx="17" cy="17" r="1.6"/>
                        </svg>
                    </span>
                    <span><strong>Giao nhanh 2 giờ</strong> nội thành Đà Nẵng</span>
                </li>
                <li>
                    <span class="policy-icon" aria-hidden="true">
                        <svg viewBox="0 0 24 24" width="18" height="18" fill="none" stroke="currentColor"
                             stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round">
                            <path d="M3 12a9 9 0 1 0 3-6.7"/>
                            <path d="M3 4v5h5"/>
                        </svg>
                    </span>
                    <span><strong>Đổi trả miễn phí</strong> trong 7 ngày</span>
                </li>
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
