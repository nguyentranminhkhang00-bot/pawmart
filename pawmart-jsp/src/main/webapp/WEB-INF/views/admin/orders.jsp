<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Quản lý đơn hàng — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <div class="page-head">
        <h1>Quản lý đơn hàng</h1>
        <p>${orders.size()} đơn hàng</p>
    </div>

    <div class="filter-tabs">
        <a class="${empty param.status ? 'active' : ''}" href="${ctx}/admin/orders">Tất cả</a>
        <a class="${param.status == 'PENDING' ? 'active' : ''}" href="${ctx}/admin/orders?status=PENDING">Chờ xác nhận</a>
        <a class="${param.status == 'CONFIRMED' ? 'active' : ''}" href="${ctx}/admin/orders?status=CONFIRMED">Đã xác nhận</a>
        <a class="${param.status == 'SHIPPING' ? 'active' : ''}" href="${ctx}/admin/orders?status=SHIPPING">Đang giao</a>
        <a class="${param.status == 'COMPLETED' ? 'active' : ''}" href="${ctx}/admin/orders?status=COMPLETED">Hoàn thành</a>
        <a class="${param.status == 'CANCELLED' ? 'active' : ''}" href="${ctx}/admin/orders?status=CANCELLED">Đã huỷ</a>
    </div>

    <c:choose>
        <c:when test="${empty orders}">
            <div class="empty-state"><p>Không có đơn hàng nào.</p></div>
        </c:when>
        <c:otherwise>
            <table class="table">
                <thead>
                <tr>
                    <th>Mã đơn</th>
                    <th>Người nhận</th>
                    <th>Ngày đặt</th>
                    <th>Sản phẩm</th>
                    <th>Tổng tiền</th>
                    <th>Cập nhật trạng thái</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="order" items="${orders}">
                    <tr>
                        <td>
                            <a class="link-brand" href="${ctx}/orders?code=${order.code}">
                                <c:out value="${order.code}"/>
                            </a>
                        </td>
                        <td>
                            <strong><c:out value="${order.receiverName}"/></strong><br>
                            <span class="hint"><c:out value="${order.phone}"/></span>
                        </td>
                        <td>${order.createdAt}</td>
                        <td>${order.items.size()}</td>
                        <td><strong><fmt:formatNumber value="${order.total}" type="number"/>đ</strong></td>
                        <td>
                            <form class="status-form" method="post" action="${ctx}/admin/order-status">
                                <input type="hidden" name="id" value="${order.id}">
                                <select name="status">
                                    <option value="PENDING" ${order.status == 'PENDING' ? 'selected' : ''}>Chờ xác nhận</option>
                                    <option value="CONFIRMED" ${order.status == 'CONFIRMED' ? 'selected' : ''}>Đã xác nhận</option>
                                    <option value="SHIPPING" ${order.status == 'SHIPPING' ? 'selected' : ''}>Đang giao</option>
                                    <option value="COMPLETED" ${order.status == 'COMPLETED' ? 'selected' : ''}>Hoàn thành</option>
                                    <option value="CANCELLED" ${order.status == 'CANCELLED' ? 'selected' : ''}>Đã huỷ</option>
                                </select>
                                <button class="btn btn-outline btn-sm" type="submit">Lưu</button>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
