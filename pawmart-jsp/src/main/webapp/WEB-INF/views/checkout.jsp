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
    <title>Thanh toán — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=7">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <h1>Thanh toán</h1>

    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <form class="checkout-layout" method="post" action="${ctx}/checkout">
        <div class="checkout-form">
            <h3>Thông tin người nhận</h3>

            <label>
                Họ tên người nhận *
                <input type="text" name="receiverName" required
                       value="${fn:escapeXml(not empty formReceiverName ? formReceiverName : sessionScope.user.fullName)}">
            </label>

            <label>
                Số điện thoại *
                <input type="text" name="phone" required placeholder="0912345678"
                       value="${fn:escapeXml(not empty formPhone ? formPhone : sessionScope.user.phone)}">
            </label>

            <label>
                Địa chỉ giao hàng *
                <input type="text" name="address" required placeholder="Số nhà, đường, phường, quận, tỉnh"
                       value="${fn:escapeXml(formAddress)}">
            </label>

            <label>
                Ghi chú
                <textarea name="note" rows="3" placeholder="Ví dụ: gọi trước khi giao"><c:out value="${formNote}"/></textarea>
            </label>

            <h3>Phương thức thanh toán</h3>
            <label class="radio">
                <input type="radio" name="paymentMethod" value="COD" checked>
                <span>Thanh toán khi nhận hàng (COD)
                    <small class="radio-hint">Trả tiền mặt cho shipper khi nhận hàng</small>
                </span>
            </label>
            <label class="radio">
                <input type="radio" name="paymentMethod" value="BANK_TRANSFER">
                <span>Chuyển khoản ngân hàng
                    <small class="radio-hint">Đặt hàng xong, trang chi tiết đơn sẽ hiện số tài khoản + nội dung chuyển khoản để bạn chuyển đúng</small>
                </span>
            </label>
        </div>

        <aside class="summary">
            <h3>Đơn hàng (${fn:length(lines)} sản phẩm)</h3>

            <c:forEach var="line" items="${lines}">
                <div class="summary-item">
                    <span><c:out value="${line.product.name}"/> × ${line.quantity}</span>
                    <strong><fmt:formatNumber value="${line.lineTotal}" type="number"/>đ</strong>
                </div>
            </c:forEach>

            <label>
                🎟️ Mã giảm giá
                <input type="text" name="voucherCode" placeholder="Ví dụ: WELCOME15"
                       value="${fn:escapeXml(formVoucherCode)}" style="text-transform:uppercase">
            </label>
            <label>
                💰 Dùng điểm (1 điểm = 1.000đ)
                <input type="number" name="pointsUsed" id="pointsUsedInput" min="0"
                       max="${pointsBalance}" value="${fn:escapeXml(formPointsUsed)}" placeholder="0">
                <small class="hint">Bạn có <strong>${pointsBalance}</strong> điểm. <span id="pointsPreview"></span></small>
            </label>

            <div class="summary-row">
                <span>Tạm tính</span>
                <strong><fmt:formatNumber value="${subtotal}" type="number"/>đ</strong>
            </div>
            <c:if test="${voucherDiscount > 0}">
                <div class="summary-row discount-row">
                    <span>Mã <c:out value="${voucherCodeUsed}"/> giảm</span>
                    <strong>−<fmt:formatNumber value="${voucherDiscount}" type="number"/>đ</strong>
                </div>
            </c:if>
            <c:if test="${pointsValue > 0}">
                <div class="summary-row discount-row">
                    <span>Điểm giảm</span>
                    <strong>−<fmt:formatNumber value="${pointsValue}" type="number"/>đ</strong>
                </div>
            </c:if>
            <div class="summary-row">
                <span>Phí giao hàng</span>
                <strong>
                    <c:choose>
                        <c:when test="${shippingFee == 0}">Miễn phí</c:when>
                        <c:otherwise><fmt:formatNumber value="${shippingFee}" type="number"/>đ</c:otherwise>
                    </c:choose>
                </strong>
            </div>
            <div class="summary-total">
                <span>Tổng cộng</span>
                <strong><fmt:formatNumber value="${total}" type="number"/>đ</strong>
            </div>

            <button class="btn btn-primary btn-block" type="submit">Đặt hàng</button>
            <a class="link-muted center" href="${ctx}/cart">← Quay lại giỏ hàng</a>
        </aside>
    </form>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>

<script>
    // Hiện ước tính số tiền được giảm theo số điểm đang nhập (chỉ là xem trước,
    // số tiền giảm cuối cùng do server tính lại cho chắc chắn).
    var pointsInput = document.getElementById("pointsUsedInput");
    var pointsPreview = document.getElementById("pointsPreview");
    function updatePointsPreview() {
        var points = parseInt(pointsInput.value || "0", 10) || 0;
        pointsPreview.textContent = points > 0
            ? "≈ giảm tối đa " + (points * 1000).toLocaleString("vi-VN") + "đ."
            : "";
    }
    pointsInput.addEventListener("input", updatePointsPreview);
    updatePointsPreview();
</script>
</body>
</html>
