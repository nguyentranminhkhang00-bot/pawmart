<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${not empty product.id ? 'Sửa' : 'Thêm'} sản phẩm — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <nav class="breadcrumb">
        <a href="${ctx}/admin/products">Quản lý sản phẩm</a> /
        <span>${not empty product.id ? 'Sửa sản phẩm' : 'Thêm sản phẩm'}</span>
    </nav>

    <h1>${not empty product.id ? 'Sửa sản phẩm' : 'Thêm sản phẩm mới'}</h1>

    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <form class="card form-grid" method="post" action="${ctx}/admin/product-save">
        <input type="hidden" name="id" value="${product.id}">

        <label class="full">
            Tên sản phẩm *
            <input type="text" name="name" required value="${fn:escapeXml(product.name)}">
        </label>

        <label>
            Danh mục *
            <select name="categoryId" required>
                <option value="">-- Chọn danh mục --</option>
                <c:forEach var="cat" items="${categories}">
                    <option value="${cat.id}" ${product.categoryId == cat.id ? 'selected' : ''}>
                        <c:out value="${cat.name}"/>
                    </option>
                </c:forEach>
            </select>
        </label>

        <label>
            Ảnh (đường dẫn trong /images)
            <input type="text" name="image" value="${fn:escapeXml(product.imageUrl)}"
                   placeholder="/images/products/p1.svg">
        </label>

        <label class="full">
            Mô tả
            <textarea name="description" rows="4"><c:out value="${product.description}"/></textarea>
        </label>

        <div class="full form-actions">
            <button class="btn btn-primary" type="submit">Lưu sản phẩm</button>
            <a class="btn btn-outline" href="${ctx}/admin/products">Huỷ</a>
        </div>
    </form>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
