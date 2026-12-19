<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Sản phẩm — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=21">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <nav class="breadcrumb">
        <a href="${ctx}/">Trang chủ</a> / <span>Sản phẩm</span>
    </nav>

    <div class="page-head">
        <c:choose>
            <c:when test="${not empty param.q}">
                <h1>Kết quả cho "<c:out value="${param.q}"/>"</h1>
            </c:when>
            <c:otherwise>
                <h1>Tất cả sản phẩm</h1>
            </c:otherwise>
        </c:choose>
        <p>${total} sản phẩm</p>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/products">
        <input type="hidden" name="q" value="${fn:escapeXml(param.q)}">

        <label>
            Danh mục
            <select name="category">
                <option value="">Tất cả</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${param.category == cat.id ? 'selected' : ''}>
                        <c:out value="${cat.name}"/>
                    </option>
                </c:forEach>
            </select>
        </label>

        <label>
            Thú cưng
            <select name="petType">
                <option value="">Tất cả</option>
                <option value="DOG" ${param.petType == 'DOG' ? 'selected' : ''}>Chó</option>
                <option value="CAT" ${param.petType == 'CAT' ? 'selected' : ''}>Mèo</option>
            </select>
        </label>

        <label>
            Sắp xếp
            <select name="sort">
                <option value="">Nổi bật</option>
                <option value="price_asc" ${param.sort == 'price_asc' ? 'selected' : ''}>Giá thấp → cao</option>
                <option value="price_desc" ${param.sort == 'price_desc' ? 'selected' : ''}>Giá cao → thấp</option>
                <option value="best_selling" ${param.sort == 'best_selling' ? 'selected' : ''}>Bán chạy</option>
                <option value="newest" ${param.sort == 'newest' ? 'selected' : ''}>Mới nhất</option>
            </select>
        </label>

        <button class="btn btn-primary" type="submit">Lọc</button>
        <a class="link-muted" href="${ctx}/products">Xoá lọc</a>
    </form>

    <c:choose>
        <c:when test="${empty products}">
            <div class="empty-state">
                <span class="icon-tile icon-tile-lg"><ui:icon name="search"/></span>
                <p>Không tìm thấy sản phẩm phù hợp.</p>
                <a class="btn btn-outline" href="${ctx}/products">Xem tất cả sản phẩm</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="product-grid">
                <c:forEach var="p" items="${products}">
                    <%@ include file="/WEB-INF/views/parts/product-card.jsp" %>
                </c:forEach>
            </div>

            <c:if test="${totalPages > 1}">
                <div class="pagination">
                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <c:url var="pageUrl" value="/products">
                            <c:param name="q" value="${param.q}"/>
                            <c:param name="category" value="${param.category}"/>
                            <c:param name="petType" value="${param.petType}"/>
                            <c:param name="sort" value="${param.sort}"/>
                            <c:param name="page" value="${i}"/>
                        </c:url>
                        <a class="${i == page ? 'active' : ''}" href="${pageUrl}">${i}</a>
                    </c:forEach>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
