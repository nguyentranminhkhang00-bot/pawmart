<%@ page pageEncoding="UTF-8" %>
<article class="product-card">
    <a class="product-thumb" href="${ctx}/product?id=${p.id}">
        <img src="${ctx}${p.image}" alt="<c:out value='${p.name}'/>" loading="lazy">
        <c:if test="${p.onSale}">
            <span class="badge-sale">-${p.discountPercent}%</span>
        </c:if>
        <c:if test="${p.stock == 0}">
            <span class="badge-out">Hết hàng</span>
        </c:if>
    </a>
    <div class="product-body">
        <span class="product-brand"><c:out value="${p.brand}"/></span>
        <a class="product-name" href="${ctx}/product?id=${p.id}"><c:out value="${p.name}"/></a>
        <p class="product-meta"><span class="sold"><span class="star">★</span> Đã bán <b><fmt:formatNumber value="${p.soldCount}" type="number"/></b></span></p>
        <div class="price-row">
            <span class="price"><fmt:formatNumber value="${p.effectivePrice}" type="number"/>đ</span>
            <c:if test="${p.onSale}">
                <span class="price-old"><fmt:formatNumber value="${p.price}" type="number"/>đ</span>
            </c:if>
        </div>
        <c:if test="${p.onSale}">
            <p class="product-offer">🏷️ Giảm <b>${p.discountPercent}%</b> hôm nay</p>
        </c:if>
        <p class="product-ship">🚚 Giao 2H · Freeship 500K+</p>
        <form method="post" action="${ctx}/cart" class="add-form">
            <input type="hidden" name="action" value="add">
            <input type="hidden" name="productId" value="${p.id}">
            <button type="submit" class="btn btn-add" ${p.stock == 0 ? 'disabled' : ''}>
                Thêm vào giỏ
            </button>
        </form>
    </div>
</article>
