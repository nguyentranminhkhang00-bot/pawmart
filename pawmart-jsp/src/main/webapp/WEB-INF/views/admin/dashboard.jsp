<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản trị — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <div class="page-head">
        <h1>Tổng quan</h1>
        <p>Thống kê hoạt động của cửa hàng</p>
    </div>

    <div class="stat-grid">
        <div class="stat-card">
            <span>Doanh thu</span>
            <strong><fmt:formatNumber value="${revenue}" type="number"/>đ</strong>
        </div>
        <div class="stat-card">
            <span>Đơn hàng</span>
            <strong>${orderCount}</strong>
        </div>
        <div class="stat-card">
            <span>Sản phẩm</span>
            <strong>${productCount}</strong>
        </div>
        <div class="stat-card">
            <span>Khách hàng</span>
            <strong>${customerCount}</strong>
        </div>
    </div>

    <div class="admin-grid">
        <section class="card">
            <h3>Trạng thái đơn hàng</h3>
            <div class="status-list">
                <div><span class="status-pill status-PENDING">Chờ xác nhận</span><strong>${statusCounts['PENDING']}</strong></div>
                <div><span class="status-pill status-CONFIRMED">Đã xác nhận</span><strong>${statusCounts['CONFIRMED']}</strong></div>
                <div><span class="status-pill status-SHIPPING">Đang giao</span><strong>${statusCounts['SHIPPING']}</strong></div>
                <div><span class="status-pill status-COMPLETED">Hoàn thành</span><strong>${statusCounts['COMPLETED']}</strong></div>
                <div><span class="status-pill status-CANCELLED">Đã huỷ</span><strong>${statusCounts['CANCELLED']}</strong></div>
            </div>
        </section>

        <section class="card">
            <h3>Đơn hàng mới nhất</h3>
            <c:choose>
                <c:when test="${empty recentOrders}">
                    <p class="hint">Chưa có đơn hàng nào.</p>
                </c:when>
                <c:otherwise>
                    <table class="table table-sm">
                        <thead>
                        <tr><th>Mã đơn</th><th>Người nhận</th><th>Tổng</th><th>Trạng thái</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="order" items="${recentOrders}">
                            <tr>
                                <td><a class="link-brand" href="${ctx}/orders?code=${order.code}">
                                    <c:out value="${order.code}"/></a></td>
                                <td><c:out value="${order.receiverName}"/></td>
                                <td><fmt:formatNumber value="${order.total}" type="number"/>đ</td>
                                <td><span class="status-pill status-${order.status}">${order.statusLabel}</span></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
