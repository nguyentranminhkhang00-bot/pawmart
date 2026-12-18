<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<fmt:setLocale value="vi_VN" scope="session"/>

<header class="site-header">
    <div class="topbar">
        <div class="container topbar-inner">
            <span>☎️ Hotline: 1900 1234 · 8:00–22:00 · Giao nhanh 2 giờ nội thành</span>
            <span class="topbar-right">
                <a href="${ctx}/login">Tài khoản</a>
                <a href="${ctx}/cart">Giỏ hàng</a>
            </span>
        </div>
    </div>

    <div class="container header-main">
        <a class="logo" href="${ctx}/">
            <span class="logo-paw">🐾</span>
            <span class="logo-text">paw<strong>mart</strong></span>
        </a>

        <%-- Ô tìm kiếm có gợi ý tên sản phẩm (datalist) + nút (x) xoá từ khoá.
             Dữ liệu gợi ý do CommonDataFilter đặt vào biến searchNames. --%>
        <form class="search" action="${ctx}/products" method="get">
            <input type="search" name="q" list="search-names" autocomplete="off"
                   placeholder="Tìm sản phẩm, thương hiệu..."
                   value="${fn:escapeXml(param.q)}">
            <button type="button" class="search-clear" id="searchClear" aria-label="Xoá từ khoá" hidden>×</button>
            <button type="submit">Tìm</button>
        </form>
        <datalist id="search-names">
            <c:forEach var="name" items="${searchNames}">
                <option value="<c:out value='${name}'/>"></option>
            </c:forEach>
        </datalist>

        <div class="header-actions">
            <c:choose>
                <c:when test="${not empty sessionScope.user}">
                    <a class="user-link" href="${ctx}/account">
                        👤 <c:out value="${sessionScope.user.fullName}"/>
                        <c:if test="${sessionScope.user.admin}">
                            <span class="role-badge">ADMIN</span>
                        </c:if>
                    </a>
                    <a class="link-muted" href="${ctx}/logout">Đăng xuất</a>
                </c:when>
                <c:otherwise>
                    <a class="link-muted" href="${ctx}/login">Đăng nhập</a>
                    <a class="link-muted" href="${ctx}/register">Đăng ký</a>
                </c:otherwise>
            </c:choose>

            <a class="cart-link" href="${ctx}/cart">
                🛒 Giỏ hàng
                <span class="cart-count">${cartCount}</span>
            </a>
        </div>
    </div>

    <nav class="main-nav">
        <div class="container nav-inner">
            <a href="${ctx}/">Trang chủ</a>

            <%-- Menu "Danh mục sản phẩm" xổ xuống (mega menu) giống các web thương mại:
                 di chuột hoặc bấm Tab vào sẽ mở hộp 3 cột danh mục + ô khuyến mãi vàng bên phải.
                 Việc mở/đóng hộp do CSS lo (.has-mega:hover trong style.css), không cần JavaScript. --%>
            <div class="nav-item has-mega">
                <a class="nav-link" href="${ctx}/products">Danh mục sản phẩm ▾</a>
                <div class="mega-menu">
                    <div class="mega-columns">
                        <div class="mega-col">
                            <h4>🐱 Thức ăn cho mèo</h4>
                            <c:forEach var="cat" items="${categories}">
                                <c:if test="${cat.petType == 'CAT'}">
                                    <a href="${ctx}/products?category=${cat.id}"><c:out value="${cat.icon}"/> <c:out value="${cat.name}"/></a>
                                </c:if>
                            </c:forEach>
                            <a class="mega-all" href="${ctx}/products?petType=CAT">Xem tất cả đồ cho mèo →</a>
                        </div>
                        <div class="mega-col">
                            <h4>🐶 Thức ăn cho chó</h4>
                            <c:forEach var="cat" items="${categories}">
                                <c:if test="${cat.petType == 'DOG'}">
                                    <a href="${ctx}/products?category=${cat.id}"><c:out value="${cat.icon}"/> <c:out value="${cat.name}"/></a>
                                </c:if>
                            </c:forEach>
                            <a class="mega-all" href="${ctx}/products?petType=DOG">Xem tất cả đồ cho chó →</a>
                        </div>
                        <div class="mega-col">
                            <h4>🎾 Đồ chơi &amp; chăm sóc</h4>
                            <c:forEach var="cat" items="${categories}">
                                <c:if test="${cat.petType == 'ALL'}">
                                    <a href="${ctx}/products?category=${cat.id}"><c:out value="${cat.icon}"/> <c:out value="${cat.name}"/></a>
                                </c:if>
                            </c:forEach>
                            <a class="mega-all" href="${ctx}/products">Xem tất cả sản phẩm →</a>
                        </div>
                    </div>
                    <div class="mega-promo">
                        <span class="mega-promo-tag">🏷️ Ưu đãi hôm nay</span>
                        <p class="mega-promo-title">Freeship đơn<br>từ 500.000đ</p>
                        <span class="mega-promo-dog">🐶</span>
                        <a class="btn btn-sm" href="${ctx}/products?sort=best_selling">Mua ngay →</a>
                    </div>
                </div>
            </div>

            <a href="${ctx}/products?petType=DOG">Chó</a>
            <a href="${ctx}/products?petType=CAT">Mèo</a>
            <a href="${ctx}/products?sort=best_selling">Bán chạy</a>
            <a href="${ctx}/products?sort=newest">Mới nhất</a>
            <a href="${ctx}/vouchers">Mã giảm giá</a>
            <span class="nav-promo">Freeship cho đơn từ 500.000đ 🚚</span>
        </div>
    </nav>
</header>

<c:if test="${not empty sessionScope.message}">
    <div class="container">
        <div class="alert alert-success">
            <c:out value="${sessionScope.message}"/>
        </div>
    </div>
    <c:remove var="message" scope="session"/>
</c:if>
<c:if test="${not empty sessionScope.error}">
    <div class="container">
        <div class="alert alert-error">
            <c:out value="${sessionScope.error}"/>
        </div>
    </div>
    <c:remove var="error" scope="session"/>
</c:if>

<%-- JS dùng chung (xoá từ khoá tìm kiếm, sao chép mã): nạp 1 lần qua header ở mọi trang --%>
<script src="${ctx}/assets/app.js?v=1" defer></script>
