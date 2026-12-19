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
    <title>PawMart — Siêu thị thú cưng</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <section class="hero">
        <img class="hero-img" src="${ctx}/images/hero-pawmart.jpg" alt="" width="1800" height="960"
             fetchpriority="high" decoding="async">
        <div class="hero-text">
            <span class="hero-tag">GIAO NHANH 2 GIỜ</span>
            <h1>Boss đói rồi!<br><span>PawMart giao ngay</span></h1>
            <p>Nội thành Đà Nẵng giao trong 2 giờ. Freeship toàn quốc cho đơn từ 500.000đ.</p>
            <div class="hero-actions">
                <a class="btn btn-gold" href="${ctx}/products">Mua ngay</a>
                <a class="btn btn-outline-light" href="${ctx}/products?sort=best_selling">Bán chạy nhất</a>
            </div>
        </div>
    </section>

    <section class="trust-row">
        <div>
            <span class="icon-tile trust-icon"><ui:icon name="truck"/></span>
            <div class="trust-text"><strong>Giao hoả tốc 2H</strong><span>Nội thành Đà Nẵng</span></div>
        </div>
        <div>
            <span class="icon-tile trust-icon"><ui:icon name="package"/></span>
            <div class="trust-text"><strong>Freeship toàn quốc</strong><span>Đơn từ 500.000đ</span></div>
        </div>
        <div>
            <span class="icon-tile trust-icon"><ui:icon name="coins"/></span>
            <div class="trust-text"><strong>Tích điểm</strong><span>10.000đ = 1 điểm</span></div>
        </div>
        <div>
            <span class="icon-tile trust-icon"><ui:icon name="rotate"/></span>
            <div class="trust-text"><strong>Đổi trả miễn phí</strong><span>Trong 7 ngày</span></div>
        </div>
    </section>

    <section class="section">
        <div class="section-head">
            <h2>Danh mục sản phẩm</h2>
            <a href="${ctx}/products">Xem tất cả sản phẩm →</a>
        </div>
        <div class="category-grid">
            <c:forEach var="cat" items="${categories}">
                <a class="category-card" href="${ctx}/products?category=${cat.id}">
                    <span><c:out value="${cat.name}"/></span>
                </a>
            </c:forEach>
        </div>
    </section>

    <%-- Thương hiệu nổi bật: mỗi ô là 1 hãng có trong DB, bấm vào lọc sản phẩm theo hãng đó --%>
    <c:if test="${not empty brands}">
    <section class="section">
        <div class="section-head">
            <h2>Thương hiệu nổi bật</h2>
            <a href="${ctx}/products">Xem tất cả →</a>
        </div>
        <div class="brand-grid">
            <c:forEach var="b" items="${brands}">
                <a class="brand-card" href="${ctx}/products?q=${b}"><c:out value="${b}"/></a>
            </c:forEach>
        </div>
    </section>
    </c:if>

    <%-- Mã giảm giá: hiện các mã đang còn hạn, bấm "Xem tất cả voucher" sang trang /vouchers.
         Nút "Sao chép mã" do app.js xử lý (data-copy chứa mã). --%>
    <c:if test="${not empty vouchers}">
    <section class="section">
        <div class="section-head">
            <h2><span class="title-icon"><ui:icon name="ticket"/></span>Mã giảm giá</h2>
            <a href="${ctx}/vouchers">Xem tất cả voucher →</a>
        </div>
        <div class="voucher-grid">
            <c:forEach var="v" items="${vouchers}">
                <div class="voucher-card">
                    <div class="voucher-code"><c:out value="${v.code}"/></div>
                    <c:if test="${not empty v.name}">
                        <p class="voucher-name"><c:out value="${v.name}"/></p>
                    </c:if>
                    <p><strong><c:out value="${v.discountLabel}"/></strong><c:if test="${v.minOrder > 0}"> cho đơn từ <fmt:formatNumber value="${v.minOrder}" type="number"/>đ</c:if></p>
                    <p class="voucher-expiry">HSD: <c:choose><c:when test="${not empty v.expiryDate}">${v.expiryDate}</c:when><c:otherwise>Không hạn</c:otherwise></c:choose></p>
                    <button type="button" class="btn btn-outline btn-sm copy-btn" data-copy="${v.code}">Sao chép mã</button>
                </div>
            </c:forEach>
        </div>
    </section>
    </c:if>

    <section class="section">
        <div class="section-head">
            <h2>Sản phẩm nổi bật</h2>
            <a href="${ctx}/products">Xem tất cả →</a>
        </div>
        <div class="product-grid">
            <c:forEach var="p" items="${featured}">
                <%@ include file="/WEB-INF/views/parts/product-card.jsp" %>
            </c:forEach>
        </div>
    </section>

    <section class="club-banner">
        <div>
            <h3>Tham gia PawMart Club</h3>
            <p>Tích điểm mỗi lần mua hàng (10.000đ = 1 điểm) và dùng điểm trừ tiền ngay ở trang thanh toán những lần sau.</p>
        </div>
        <a class="btn btn-gold" href="${ctx}/register">Đăng ký thành viên</a>
    </section>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
