<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mã giảm giá — Quản trị PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <div class="page-head">
        <h1>Mã giảm giá</h1>
        <p>Khách chỉ nhìn thấy mã đang bật và còn hạn ở trang chủ / trang /vouchers.</p>
    </div>

    <section class="card">
        <h3>Thêm mã mới</h3>
        <form method="post" action="${ctx}/admin/vouchers" class="form-grid">
            <label>
                Mã giảm giá *
                <input type="text" name="code" required placeholder="Ví dụ: SALE20" style="text-transform:uppercase">
            </label>
            <label>
                Giảm (%) *
                <input type="number" name="discountPercent" required min="1" max="90" value="10">
            </label>
            <label>
                Đơn tối thiểu (đ)
                <input type="number" name="minOrder" min="0" value="0">
            </label>
            <label>
                Hạn sử dụng
                <input type="date" name="expiryDate">
            </label>
            <div class="form-actions full">
                <button class="btn btn-primary" type="submit">Thêm mã</button>
            </div>
        </form>
    </section>

    <section class="card">
        <h3>Tất cả mã đã tạo (${fn:length(vouchers)})</h3>
        <c:choose>
            <c:when test="${empty vouchers}">
                <p class="hint">Chưa có mã nào. Thêm mã ở form phía trên.</p>
            </c:when>
            <c:otherwise>
                <table class="table">
                    <thead>
                    <tr><th>Mã</th><th>Giảm</th><th>Đơn tối thiểu</th><th>Hạn dùng</th><th>Trạng thái</th><th></th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="v" items="${vouchers}">
                        <tr>
                            <td><strong><c:out value="${v.code}"/></strong></td>
                            <td>${v.discountPercent}%</td>
                            <td><fmt:formatNumber value="${v.minOrder}" type="number"/>đ</td>
                            <td><c:choose><c:when test="${not empty v.expiryDate}">${v.expiryDate}</c:when><c:otherwise>Không hạn</c:otherwise></c:choose></td>
                            <td>
                                <c:choose>
                                    <c:when test="${v.active}"><span class="status-pill status-COMPLETED">Đang bật</span></c:when>
                                    <c:otherwise><span class="status-pill status-CANCELLED">Đã tắt</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td>
                                <form method="post" action="${ctx}/admin/vouchers">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="id" value="${v.id}">
                                    <input type="hidden" name="active" value="${not v.active}">
                                    <button class="btn btn-outline btn-sm" type="submit">
                                        <c:choose>
                                            <c:when test="${v.active}">Tắt mã</c:when>
                                            <c:otherwise>Bật lại</c:otherwise>
                                        </c:choose>
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
