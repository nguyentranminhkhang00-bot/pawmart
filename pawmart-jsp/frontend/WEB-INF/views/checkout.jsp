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
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=8">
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
            <div class="form-title-row">
                <h3>📍 Địa chỉ giao hàng</h3>
                <a class="link-brand" href="${ctx}/account#addresses">Quản lý sổ địa chỉ</a>
            </div>

            <c:choose>
                <c:when test="${not empty addresses}">
                    <p class="hint">Chọn một địa chỉ đã lưu bên dưới, hoặc chọn "Nhập địa chỉ mới" để điền thông tin người nhận.</p>
                    <div class="address-options">
                        <c:forEach var="addr" items="${addresses}">
                            <label class="address-option">
                                <input type="radio" name="addressId" value="${addr.id}"
                                       ${formAddressId == addr.id ? 'checked' : ''}>
                                <span>
                                    <strong><c:out value="${addr.receiverName}"/></strong> · <c:out value="${addr.phone}"/>
                                    <c:if test="${addr.defaultAddress}">
                                        <span class="address-badge">Mặc định</span>
                                    </c:if>
                                    <br>
                                    <small class="radio-hint"><c:out value="${addr.address}"/></small>
                                </span>
                            </label>
                        </c:forEach>
                        <label class="address-option">
                            <input type="radio" name="addressId" value="0"
                                   ${empty formAddressId || formAddressId == '0' ? 'checked' : ''}>
                            <span><strong>Nhập địa chỉ mới</strong>
                                <small class="radio-hint">Điền vào các ô bên dưới</small>
                            </span>
                        </label>
                    </div>
                </c:when>
                <c:otherwise>
                    <input type="hidden" name="addressId" value="0">
                    <p class="hint">Bạn chưa lưu địa chỉ nào. Nhập thông tin người nhận bên dưới — có thể tích lưu vào sổ địa chỉ cho lần sau.</p>
                </c:otherwise>
            </c:choose>

            <h3>Thông tin người nhận <c:if test="${not empty addresses}">(cho địa chỉ mới)</c:if></h3>
            <div id="newAddressBox" class="new-address-box">
                <label>
                    Họ tên người nhận *
                    <input type="text" name="receiverName" id="receiverNameInput" maxlength="100"
                           value="${fn:escapeXml(not empty formReceiverName ? formReceiverName : sessionScope.user.fullName)}">
                </label>

                <label>
                    Số điện thoại *
                    <input type="text" name="phone" id="phoneInput" placeholder="0912345678"
                           value="${fn:escapeXml(not empty formPhone ? formPhone : sessionScope.user.phone)}">
                </label>

                <label>
                    Địa chỉ giao hàng *
                    <input type="text" name="address" id="addressInput" maxlength="255"
                           placeholder="Số nhà, đường, phường, quận, tỉnh"
                           value="${fn:escapeXml(formAddress)}">
                </label>

                <label class="check-line">
                    <input type="checkbox" name="saveAddress" value="true" ${formSaveAddress ? 'checked' : ''}>
                    <span>Lưu địa chỉ này vào sổ địa chỉ</span>
                </label>
            </div>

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

    // Chọn địa chỉ đã lưu thì khoá ô nhập địa chỉ mới (server vẫn tự kiểm tra lại).
    (function () {
        var radios = document.querySelectorAll('input[name="addressId"][type="radio"]');
        var box = document.getElementById("newAddressBox");
        if (!box || radios.length === 0) {
            // Không có sổ địa chỉ: các ô nhập địa chỉ mới là bắt buộc.
            document.getElementById("receiverNameInput").required = true;
            document.getElementById("phoneInput").required = true;
            document.getElementById("addressInput").required = true;
            return;
        }
        var inputs = box.querySelectorAll("input");
        function syncAddressMode() {
            var selected = document.querySelector('input[name="addressId"]:checked');
            var useSaved = selected && selected.value !== "0";
            box.classList.toggle("is-disabled", !!useSaved);
            inputs.forEach(function (input) { input.disabled = !!useSaved; });
            document.getElementById("receiverNameInput").required = !useSaved;
            document.getElementById("phoneInput").required = !useSaved;
            document.getElementById("addressInput").required = !useSaved;
        }
        radios.forEach(function (radio) { radio.addEventListener("change", syncAddressMode); });
        syncAddressMode();
    })();
</script>
</body>
</html>
