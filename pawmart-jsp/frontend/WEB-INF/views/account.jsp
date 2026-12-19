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
    <title>Tài khoản — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=21">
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
            <p class="points">${points} <span>điểm</span></p>
            <p class="hint">10.000đ chi tiêu = 1 điểm. Mỗi đơn sau, nhập số điểm muốn dùng ở trang thanh toán (1 điểm = 1.000đ) để trừ thẳng vào tổng tiền.</p>
            <div class="member-actions">
                <a class="btn btn-outline" href="${ctx}/payments"><ui:icon name="receipt" size="18"/> Lịch sử thanh toán</a>
                <c:if test="${sessionScope.user.admin}">
                    <a class="btn btn-outline" href="${ctx}/admin">Vào trang quản trị</a>
                </c:if>
            </div>
        </section>
    </div>

    <%-- Sổ địa chỉ giao hàng: chọn nhanh khi thanh toán --%>
    <section class="section" id="addresses">
        <div class="section-head">
            <h2><span class="title-icon"><ui:icon name="pin"/></span>Sổ địa chỉ giao hàng</h2>
        </div>

        <div class="address-layout">
            <div class="card">
                <h3>Địa chỉ đã lưu (${addresses.size()})</h3>
                <c:choose>
                    <c:when test="${empty addresses}">
                        <p class="hint">Bạn chưa lưu địa chỉ giao hàng nào. Thêm địa chỉ ở form bên cạnh để lần sau thanh toán nhanh hơn.</p>
                    </c:when>
                    <c:otherwise>
                        <div class="address-list">
                            <c:forEach var="addr" items="${addresses}">
                                <div class="address-card">
                                    <div class="address-head">
                                        <strong><c:out value="${addr.receiverName}"/></strong>
                                        <span>· <c:out value="${addr.phone}"/></span>
                                        <c:if test="${addr.defaultAddress}">
                                            <span class="address-badge">Mặc định</span>
                                        </c:if>
                                    </div>
                                    <p class="address-text"><c:out value="${addr.address}"/></p>
                                    <div class="address-actions">
                                        <c:if test="${not addr.defaultAddress}">
                                            <form method="post" action="${ctx}/account/addresses">
                                                <input type="hidden" name="action" value="default">
                                                <input type="hidden" name="id" value="${addr.id}">
                                                <button class="btn btn-outline btn-sm" type="submit">Đặt mặc định</button>
                                            </form>
                                        </c:if>
                                        <form method="post" action="${ctx}/account/addresses"
                                              onsubmit="return confirm('Xoá địa chỉ giao hàng này?');">
                                            <input type="hidden" name="action" value="delete">
                                            <input type="hidden" name="id" value="${addr.id}">
                                            <button class="link-danger" type="submit">Xoá</button>
                                        </form>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>

            <div class="card">
                <h3>Thêm địa chỉ mới</h3>
                <form method="post" action="${ctx}/account/addresses" class="stack">
                    <input type="hidden" name="action" value="add">
                    <label>
                        Họ tên người nhận *
                        <input type="text" name="receiverName" required maxlength="100" placeholder="Ví dụ: Nguyễn Minh Anh">
                    </label>
                    <label>
                        Số điện thoại *
                        <input type="text" name="phone" required pattern="0[0-9]{9,10}" placeholder="0912345678">
                    </label>
                    <label>
                        Địa chỉ giao hàng *
                        <input type="text" name="address" required maxlength="255" placeholder="Số nhà, đường, phường, quận, tỉnh">
                    </label>
                    <label class="checkbox">
                        <input type="checkbox" name="isDefault" value="true">
                        Đặt làm địa chỉ mặc định
                    </label>
                    <button class="btn btn-primary" type="submit">+ Lưu địa chỉ</button>
                </form>
            </div>
        </div>
    </section>

    <section class="section">
        <div class="section-head">
            <h2>Đơn hàng của tôi</h2>
            <a href="${ctx}/payments">Lịch sử thanh toán →</a>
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
                        <th>Thao tác</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="order" items="${orders}">
                        <tr>
                            <td><strong><c:out value="${order.orderCode}"/></strong></td>
                            <td>${order.createdAt}</td>
                            <td>${fn:length(order.items)} sản phẩm</td>
                            <td><fmt:formatNumber value="${order.total}" type="number"/>đ</td>
                            <td><span class="status-pill status-${order.status}">${order.statusLabel}</span></td>
                            <td class="cell-actions">
                                <a class="link-brand" href="${ctx}/orders?code=${order.orderCode}">Chi tiết</a>
                                <c:if test="${order.status == 'PENDING'}">
                                    <form method="post" action="${ctx}/order-cancel"
                                          onsubmit="return confirm('Bạn chắc chắn muốn huỷ đơn hàng ${order.orderCode}?');">
                                        <input type="hidden" name="code" value="${order.orderCode}">
                                        <button class="link-danger" type="submit">Huỷ đơn</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
                <p class="hint">Chỉ đơn đang ở trạng thái "Chờ xác nhận" mới tự huỷ được. Đơn đã xác nhận vui lòng liên hệ hotline 1900 1234.</p>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
