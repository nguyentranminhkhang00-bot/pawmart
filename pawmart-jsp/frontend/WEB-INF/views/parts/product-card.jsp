<%@ page pageEncoding="UTF-8" %>
<article class="product-card">
    <a class="product-thumb" href="${ctx}/product?id=${p.id}">
        <img src="${ctx}${p.imageUrl}" alt="<c:out value='${p.name}'/>" loading="lazy">
    </a>
    <div class="product-body">
        <a class="product-name" href="${ctx}/product?id=${p.id}"><c:out value="${p.name}"/></a>
        <div class="price-row">
            <span class="price"><fmt:formatNumber value="${p.price}" type="number"/>đ</span>
        </div>
        <p class="product-ship"><ui:icon name="truck" size="15"/> Miễn phí giao hàng</p>
        <a class="btn btn-add" href="${ctx}/product?id=${p.id}">
            Thêm vào giỏ
        </a>
    </div>
</article>
