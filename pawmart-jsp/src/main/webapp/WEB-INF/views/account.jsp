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
    <title>Tài khoản — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <h1>Xin chào, <c:out value="${sessionScope.user.fullName}"/></h1>

    <div class="account-grid">
        <section class="card">
            <h3>Thông tin cá nhân</h3>
            <form method="post" action="${ctx}/account" class="stack">
                <label>
                    Email
                    <input type="email" value="<c:out value='${sessionScope.user.email}'/>" disabled>
                </label>
                <label>
                    Họ tên
                    <input type="text" name="fullName" value="<c:out value='${sessionScope.user.fullName}'/>" required>
                </label>
                <label>
                    Số điện thoại
                    <input type="text" name="phone" value="<c:out value='${sessionScope.user.phone}'/>">
                </label>
                <button class="btn btn-primary" type="submit">Lưu thay đổi</button>
            </form>
        </section>

        <section class="card member-card">
            <h3>PawMart Club</h3>
            <p class="points">${sessionScope.user.points} <span>điểm</span></p>
            <p class="hint">10.000đ chi tiêu = 1 điểm. Mỗi đơn sau, nhập số điểm muốn dùng ở trang thanh toán (1 điểm = 1.000đ) để trừ thẳng vào tổng tiền.</p>
            <c:if test="${sessionScope.user.admin}">
                <a class="btn btn-outline" href="${ctx}/admin">Vào trang quản trị</a>
            </c:if>
        </section>
    </div>

    <section class="section">
        <div class="section-head">
            <h2>Đơn hàng của tôi</h2>
        </div>

        <c:choose>
            <c:when test="${empty orders}">
                <div class="empty-state">
                    <p>Bạn chưa có đơn hàng nào.</p>
                    <a class="btn btn-primary" href="${ctx}/products">Mua sắm ngay</a>
                </div>
            </c:when>
            <c:otherwise>
                <table class="table">
                    <thead>
                    <tr>
                        <th>Mã đơn</th>
                        <th>Ngày đặt</th>
                        <th>Sản phẩm</th>
                        <th>Tổng tiền</th>
                        <th>Trạng thái</th>
                        <th></th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="order" items="${orders}">
                        <tr>
                            <td><strong><c:out value="${order.code}"/></strong></td>
                            <td>${order.createdAt}</td>
                            <td>${fn:length(order.items)} sản phẩm</td>
                            <td><fmt:formatNumber value="${order.total}" type="number"/>đ</td>
                            <td><span class="status-pill status-${order.status}">${order.statusLabel}</span></td>
                            <td><a class="link-brand" href="${ctx}/orders?code=${order.code}">Chi tiết</a></td>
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
