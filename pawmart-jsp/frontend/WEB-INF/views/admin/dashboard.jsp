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
    <title>Quản trị — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <div class="page-head page-head-row">
        <div>
            <h1>Tổng quan</h1>
            <p>Thống kê hoạt động của cửa hàng · Doanh thu chỉ tính các đơn đã <strong>Hoàn thành (COMPLETED)</strong>.</p>
        </div>
        <form class="year-form" method="get" action="${ctx}/admin">
            <label>
                Năm xem doanh thu
                <input type="number" name="year" min="2000" max="2100" value="${year}">
            </label>
            <button class="btn btn-outline" type="submit">Xem</button>
        </form>
    </div>

    <div class="stat-grid">
        <div class="stat-card">
            <span>Doanh thu (đơn COMPLETED)</span>
            <strong><fmt:formatNumber value="${revenue}" type="number"/>đ</strong>
        </div>
        <div class="stat-card">
            <span>Đơn hàng</span>
            <strong>${orderCount}</strong>
        </div>
        <div class="stat-card">
            <span>Sản phẩm (chưa xoá mềm)</span>
            <strong>${productCount}</strong>
        </div>
        <div class="stat-card">
            <span>Khách hàng</span>
            <strong>${customerCount}</strong>
        </div>
    </div>

    <%-- Doanh thu theo ngày / tháng / năm --%>
    <div class="revenue-grid">
        <section class="card">
            <h3><span class="title-icon"><ui:icon name="calendar-days"/></span>Doanh thu theo ngày — năm ${year}</h3>
            <c:choose>
                <c:when test="${empty revenueByDay}">
                    <p class="hint">Chưa có đơn COMPLETED nào trong năm ${year}.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table table-sm">
                            <thead>
                            <tr><th>Ngày</th><th>Số đơn</th><th>Doanh thu</th></tr>
                            </thead>
                            <tbody>
                            <c:forEach var="point" items="${revenueByDay}">
                                <tr>
                                    <td>${point.period}</td>
                                    <td>${point.orderCount}</td>
                                    <td><strong><fmt:formatNumber value="${point.amount}" type="number"/>đ</strong></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <section class="card">
            <h3><span class="title-icon"><ui:icon name="calendar"/></span>Doanh thu theo tháng — năm ${year}</h3>
            <div class="table-wrap">
                <table class="table table-sm">
                    <thead>
                    <tr><th>Tháng</th><th>Số đơn</th><th>Doanh thu</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach var="point" items="${revenueByMonth}">
                        <tr>
                            <td>${point.period}</td>
                            <td>${point.orderCount}</td>
                            <td><strong><fmt:formatNumber value="${point.amount}" type="number"/>đ</strong></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </section>

        <section class="card">
            <h3><span class="title-icon"><ui:icon name="calendar-range"/></span>Doanh thu theo năm</h3>
            <c:choose>
                <c:when test="${empty revenueByYear}">
                    <p class="hint">Chưa có đơn COMPLETED nào.</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="table table-sm">
                            <thead>
                            <tr><th>Năm</th><th>Số đơn</th><th>Doanh thu</th></tr>
                            </thead>
                            <tbody>
                            <c:forEach var="point" items="${revenueByYear}">
                                <tr class="${point.period == year ? 'row-highlight' : ''}">
                                    <td>${point.period}</td>
                                    <td>${point.orderCount}</td>
                                    <td><strong><fmt:formatNumber value="${point.amount}" type="number"/>đ</strong></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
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
                                <td><a class="link-brand" href="${ctx}/orders?code=${order.orderCode}">
                                    <c:out value="${order.orderCode}"/></a></td>
                                <td><c:out value="${order.customerName}"/></td>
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

    <div class="admin-grid section-gap">
        <section class="card">
            <h3>Thống kê sản phẩm</h3>
            <div class="status-list">
                <div><span>Tổng sản phẩm (kể cả đã xoá)</span><strong>${productTotalCount}</strong></div>
                <div><span>Chưa xoá mềm</span><strong>${productCount}</strong></div>
                <div><span>Đang mở bán</span><strong class="text-success">${productActiveCount}</strong></div>
                <div><span>Ngừng bán</span><strong>${productCount - productActiveCount}</strong></div>
                <div><span>Đã xoá mềm</span><strong class="text-danger">${productDeletedCount}</strong></div>
            </div>
            <p class="hint">Xem lịch sử xoá mềm tại <a class="link-brand" href="${ctx}/admin/product-audit">Lịch sử xoá SP</a>.</p>
        </section>

        <section class="card">
            <h3>Sản phẩm mới thêm</h3>
            <c:choose>
                <c:when test="${empty topProducts}">
                    <p class="hint">Chưa có sản phẩm nào.</p>
                </c:when>
                <c:otherwise>
                    <table class="table table-sm">
                        <thead>
                        <tr><th>Sản phẩm</th><th>Danh mục</th><th>Giá</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="p" items="${topProducts}">
                            <tr>
                                <td>
                                    <a class="link-brand" href="${ctx}/admin/product-form?id=${p.id}">
                                        <c:out value="${p.name}"/>
                                    </a>
                                    <c:if test="${not p.active}">
                                        <br><span class="hint">Ngừng bán</span>
                                    </c:if>
                                </td>
                                <td><strong><c:out value="${p.categoryName}"/></strong></td>
                                <td><fmt:formatNumber value="${p.price}" type="number"/>đ</td>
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
