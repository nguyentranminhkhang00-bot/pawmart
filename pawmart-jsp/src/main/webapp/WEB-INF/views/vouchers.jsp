<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mã giảm giá — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <div class="page-head">
        <h1>🎟️ Mã giảm giá</h1>
        <p>Sao chép mã rồi nhập ở bước thanh toán để được giảm ngay trên tạm tính.</p>
    </div>

    <c:choose>
        <c:when test="${empty vouchers}">
            <div class="empty-state">
                <p>Hiện chưa có mã giảm giá nào đang còn hạn.</p>
                <a class="btn btn-primary" href="${ctx}/products">Mua sắm ngay</a>
            </div>
        </c:when>
        <c:otherwise>
            <div class="voucher-grid">
                <c:forEach var="v" items="${vouchers}">
                    <div class="voucher-card">
                        <div class="voucher-code"><c:out value="${v.code}"/></div>
                        <p>Giảm <strong>${v.discountPercent}%</strong><c:if test="${v.minOrder > 0}"> cho đơn từ <fmt:formatNumber value="${v.minOrder}" type="number"/>đ</c:if></p>
                        <p class="voucher-expiry">HSD: <c:choose><c:when test="${not empty v.expiryDate}">${v.expiryDate}</c:when><c:otherwise>Không hạn</c:otherwise></c:choose></p>
                        <button type="button" class="btn btn-outline btn-sm copy-btn" data-copy="${v.code}">Sao chép mã</button>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>

    <p class="hint" style="margin-top:20px">
        Mẹo: tích đủ 10.000đ chi tiêu được 1 điểm, 1 điểm trừ thẳng 1.000đ khi thanh toán — nhập số điểm muốn dùng ở ô "Dùng điểm" trang thanh toán.
    </p>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
