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
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <div class="page-head">
        <h1>Quản lý đơn hàng</h1>
        <p>${orders.size()} đơn hàng · Quy trình: Chờ xác nhận → Đã xác nhận → Đang giao → Hoàn thành (chỉ huỷ được khi đơn còn Chờ xác nhận).</p>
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
                    <th>Ngày đặt / cập nhật</th>
                    <th>SP</th>
                    <th>Tổng tiền</th>
                    <th>Thanh toán</th>
                    <th>Trạng thái</th>
                    <th>Chuyển trạng thái</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="order" items="${orders}">
                    <tr>
                        <td>
                            <a class="link-brand" href="${ctx}/orders?code=${order.orderCode}">
                                <c:out value="${order.orderCode}"/>
                            </a>
                        </td>
                        <td>
                            <strong><c:out value="${order.customerName}"/></strong><br>
                            <span class="hint"><c:out value="${order.customerPhone}"/></span>
                        </td>
                        <td>
                            ${order.createdAt}
                            <c:if test="${not empty order.updatedAt && order.updatedAt != order.createdAt}">
                                <br><span class="hint">Cập nhật: ${order.updatedAt}</span>
                            </c:if>
                        </td>
                        <td>${order.items.size()}</td>
                        <td><strong><fmt:formatNumber value="${order.total}" type="number"/>đ</strong></td>
                        <td>${order.paymentLabel}</td>
                        <td><span class="status-pill status-${order.status}">${order.statusLabel}</span></td>
                        <td>
                            <c:choose>
                                <c:when test="${order.status == 'PENDING'}">
                                    <form class="status-form" method="post" action="${ctx}/admin/order-status">
                                        <input type="hidden" name="code" value="${order.orderCode}">
                                        <select name="status">
                                            <option value="CONFIRMED">Đã xác nhận</option>
                                            <option value="CANCELLED">Huỷ đơn</option>
                                        </select>
                                        <button class="btn btn-outline btn-sm" type="submit">Lưu</button>
                                    </form>
                                </c:when>
                                <c:when test="${order.status == 'CONFIRMED'}">
                                    <form class="status-form" method="post" action="${ctx}/admin/order-status">
                                        <input type="hidden" name="code" value="${order.orderCode}">
                                        <select name="status">
                                            <option value="SHIPPING">Đang giao hàng</option>
                                        </select>
                                        <button class="btn btn-outline btn-sm" type="submit">Lưu</button>
                                    </form>
                                </c:when>
                                <c:when test="${order.status == 'SHIPPING'}">
                                    <form class="status-form" method="post" action="${ctx}/admin/order-status">
                                        <input type="hidden" name="code" value="${order.orderCode}">
                                        <select name="status">
                                            <option value="COMPLETED">Hoàn thành</option>
                                        </select>
                                        <button class="btn btn-outline btn-sm" type="submit">Lưu</button>
                                    </form>
                                </c:when>
                                <c:otherwise>
                                    <span class="hint">Trạng thái kết thúc</span>
                                </c:otherwise>
                            </c:choose>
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
