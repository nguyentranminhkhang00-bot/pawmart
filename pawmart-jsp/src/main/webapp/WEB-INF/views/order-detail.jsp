<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đơn hàng <c:out value="${order.code}"/> — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <c:if test="${justCreated}">
        <div class="success-box">
            <span class="success-icon">🎉</span>
            <div>
                <h2>Đặt hàng thành công!</h2>
                <p>Cảm ơn bạn đã mua sắm tại PawMart. PawMart sẽ liên hệ xác nhận đơn hàng sớm nhất.</p>
            </div>
        </div>
    </c:if>

    <div class="page-head">
        <h1>Đơn hàng <c:out value="${order.code}"/></h1>
        <p>Đặt lúc ${order.createdAt}</p>
    </div>

    <div class="order-layout">
        <div class="order-main">
            <div class="card">
                <h3>Sản phẩm</h3>
                <c:forEach var="item" items="${order.items}">
                    <div class="order-item">
                        <c:if test="${not empty item.image}">
                            <img src="${ctx}${item.image}" alt="">
                        </c:if>
                        <div class="order-item-info">
                            <strong><c:out value="${item.productName}"/></strong>
                            <span><fmt:formatNumber value="${item.unitPrice}" type="number"/>đ × ${item.quantity}</span>
                        </div>
                        <strong><fmt:formatNumber value="${item.lineTotal}" type="number"/>đ</strong>
                    </div>
                </c:forEach>
            </div>

            <div class="card">
                <h3>Thông tin giao hàng</h3>
                <p><strong>Người nhận:</strong> <c:out value="${order.receiverName}"/></p>
                <p><strong>Điện thoại:</strong> <c:out value="${order.phone}"/></p>
                <p><strong>Địa chỉ:</strong> <c:out value="${order.address}"/></p>
                <c:if test="${not empty order.note}">
                    <p><strong>Ghi chú:</strong> <c:out value="${order.note}"/></p>
                </c:if>
                <p><strong>Thanh toán:</strong> ${order.paymentLabel}</p>
            </div>

            <c:if test="${order.paymentMethod == 'BANK_TRANSFER'}">
                <div class="card bank-box">
                    <h3>🏦 Thông tin chuyển khoản</h3>
                    <p><strong>Ngân hàng:</strong> MB Bank</p>
                    <p><strong>Số tài khoản:</strong> 0123 456 789
                        <button type="button" class="btn btn-outline btn-sm copy-btn" data-copy="0123456789">Sao chép</button></p>
                    <p><strong>Chủ tài khoản:</strong> PAWMART</p>
                    <p><strong>Số tiền:</strong> <fmt:formatNumber value="${order.total}" type="number"/>đ
                        <button type="button" class="btn btn-outline btn-sm copy-btn" data-copy="${order.total}">Sao chép</button></p>
                    <p><strong>Nội dung chuyển khoản:</strong> <c:out value="${order.code}"/>
                        <button type="button" class="btn btn-outline btn-sm copy-btn" data-copy="${order.code}">Sao chép</button></p>
                    <p class="hint">Chuyển đúng số tiền và nội dung mã đơn. Shop đối chiếu giao dịch rồi xác nhận đơn
                        (quy trình thủ công phía shop — đồ án chưa kết nối cổng thanh toán tự động).</p>
                </div>
            </c:if>
        </div>

        <aside class="summary">
            <h3>Trạng thái</h3>
            <p class="status-pill status-${order.status}">${order.statusLabel}</p>

            <div class="summary-row">
                <span>Tạm tính</span>
                <strong><fmt:formatNumber value="${order.subtotal}" type="number"/>đ</strong>
            </div>
            <c:if test="${order.discountAmount > 0}">
                <div class="summary-row discount-row">
                    <span>Mã <c:out value="${order.voucherCode}"/> giảm</span>
                    <strong>−<fmt:formatNumber value="${order.discountAmount}" type="number"/>đ</strong>
                </div>
            </c:if>
            <c:if test="${order.pointsUsed > 0}">
                <div class="summary-row discount-row">
                    <span>Điểm đã dùng (${order.pointsUsed} điểm)</span>
                    <strong>−<fmt:formatNumber value="${order.pointsUsed * 1000}" type="number"/>đ</strong>
                </div>
            </c:if>
            <div class="summary-row">
                <span>Phí giao hàng</span>
                <strong>
                    <c:choose>
                        <c:when test="${order.shippingFee == 0}">Miễn phí</c:when>
                        <c:otherwise><fmt:formatNumber value="${order.shippingFee}" type="number"/>đ</c:otherwise>
                    </c:choose>
                </strong>
            </div>
            <div class="summary-total">
                <span>Tổng cộng</span>
                <strong><fmt:formatNumber value="${order.total}" type="number"/>đ</strong>
            </div>

            <a class="btn btn-outline btn-block" href="${ctx}/account">Xem tất cả đơn hàng</a>
            <a class="btn btn-primary btn-block" href="${ctx}/products">Tiếp tục mua sắm</a>
        </aside>
    </div>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
