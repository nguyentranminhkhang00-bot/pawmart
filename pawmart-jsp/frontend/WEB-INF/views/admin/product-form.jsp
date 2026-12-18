<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>${product.id > 0 ? 'Sửa' : 'Thêm'} sản phẩm — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=8">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <nav class="breadcrumb">
        <a href="${ctx}/admin/products">Quản lý sản phẩm</a> /
        <span>${product.id > 0 ? 'Sửa sản phẩm' : 'Thêm sản phẩm'}</span>
    </nav>

    <h1>${product.id > 0 ? 'Sửa sản phẩm' : 'Thêm sản phẩm mới'}</h1>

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
            Loại thú cưng
            <select name="petType">
                <option value="ALL" ${product.petType == 'ALL' ? 'selected' : ''}>Tất cả</option>
                <option value="DOG" ${product.petType == 'DOG' ? 'selected' : ''}>Chó</option>
                <option value="CAT" ${product.petType == 'CAT' ? 'selected' : ''}>Mèo</option>
            </select>
        </label>

        <label>
            Thương hiệu
            <input type="text" name="brand" value="${fn:escapeXml(product.brand)}">
        </label>

        <label>
            Ảnh (đường dẫn trong /images)
            <input type="text" name="image" value="${fn:escapeXml(product.image)}"
                   placeholder="/images/products/p1.svg">
        </label>

        <label>
            Giá gốc (đ) *
            <input type="number" name="price" required min="0" step="1000"
                   value="${product.id > 0 ? product.price : ''}">
        </label>

        <label>
            Giá khuyến mãi (đ)
            <input type="number" name="salePrice" min="0" step="1000"
                   value="${not empty product.salePrice ? product.salePrice : ''}">
        </label>

        <label>
            Tồn kho
            <input type="number" name="stock" min="0" value="${product.stock}">
        </label>

        <label class="full">
            Mô tả
            <textarea name="description" rows="4"><c:out value="${product.description}"/></textarea>
        </label>

        <label class="checkbox">
            <input type="checkbox" name="active" value="true" ${product.active ? 'checked' : ''}>
            Đang bán
        </label>

        <label class="checkbox">
            <input type="checkbox" name="featured" value="true" ${product.featured ? 'checked' : ''}>
            Sản phẩm nổi bật (hiện ở trang chủ)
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
