<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý sản phẩm — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <div class="page-head page-head-row">
        <div>
            <h1>Quản lý sản phẩm</h1>
            <p>${products.size()} sản phẩm</p>
        </div>
        <a class="btn btn-primary" href="${ctx}/admin/product-form">+ Thêm sản phẩm</a>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/admin/products">
        <input type="text" name="q" placeholder="Tìm theo tên sản phẩm..." value="${param.q}">
        <button class="btn btn-outline" type="submit">Tìm</button>
        <a class="link-muted" href="${ctx}/admin/products">Xoá lọc</a>
    </form>

    <table class="table">
        <thead>
        <tr>
            <th>Sản phẩm</th>
            <th>Danh mục</th>
            <th>Giá bán</th>
            <th>Kho</th>
            <th>Trạng thái</th>
            <th>Thao tác</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="p" items="${products}">
            <tr>
                <td class="cell-product">
                    <img src="${ctx}${p.image}" alt="">
                    <div>
                        <strong><c:out value="${p.name}"/></strong>
                        <span class="hint"><c:out value="${p.brand}"/></span>
                    </div>
                </td>
                <td><c:out value="${p.categoryName}"/></td>
                <td>
                    <strong><fmt:formatNumber value="${p.effectivePrice}" type="number"/>đ</strong>
                    <c:if test="${p.onSale}">
                        <span class="price-old"><fmt:formatNumber value="${p.price}" type="number"/>đ</span>
                    </c:if>
                </td>
                <td>${p.stock}</td>
                <td>
                    <span class="status-pill ${p.active ? 'status-COMPLETED' : 'status-CANCELLED'}">
                        ${p.active ? 'Đang bán' : 'Ngừng bán'}
                    </span>
                </td>
                <td class="cell-actions">
                    <a class="link-brand" href="${ctx}/admin/product-form?id=${p.id}">Sửa</a>
                    <form method="post" action="${ctx}/admin/product-save">
                        <input type="hidden" name="action" value="toggle">
                        <input type="hidden" name="id" value="${p.id}">
                        <input type="hidden" name="active" value="${!p.active}">
                        <button class="link-danger" type="submit">
                            ${p.active ? 'Ngừng bán' : 'Mở bán'}
                        </button>
                    </form>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
