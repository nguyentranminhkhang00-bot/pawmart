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
    <title>Quản lý thanh toán — Quản trị PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=21">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <div class="page-head">
        <h1>Quản lý thanh toán</h1>
        <p>${fn:length(payments)} giao dịch · Xác nhận thủ công giao dịch chuyển khoản ngân hàng đang chờ (PENDING → PAID). Trạng thái thanh toán độc lập với trạng thái đơn hàng.</p>
    </div>

    <c:choose>
        <c:when test="${empty payments}">
            <div class="empty-state"><p>Chưa có giao dịch thanh toán nào.</p></div>
        </c:when>
        <c:otherwise>
            <table class="table">
                <thead>
                <tr>
                    <th>Mã đơn</th>
                    <th>Phương thức</th>
                    <th>Số tiền</th>
                    <th>Trạng thái</th>
                    <th>Tạo lúc</th>
                    <th>Xác nhận</th>
                    <th>Thao tác</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="p" items="${payments}">
                    <tr>
                        <td>
                            <a class="link-brand" href="${ctx}/orders?code=${p.orderCode}">
                                <c:out value="${p.orderCode}"/>
                            </a>
                        </td>
                        <td>${p.methodLabel}</td>
                        <td><strong><fmt:formatNumber value="${p.amount}" type="number"/>đ</strong></td>
                        <td><span class="status-pill status-${p.status}">${p.statusLabel}</span></td>
                        <td>${p.createdAt}</td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty p.paidAt}">
                                    ${p.paidAt}
                                    <c:if test="${not empty p.confirmedBy}">
                                        <br><span class="hint">bởi <c:out value="${p.confirmedBy}"/></span>
                                    </c:if>
                                </c:when>
                                <c:otherwise><span class="hint">—</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${p.bankTransfer and p.pending}">
                                    <form method="post" action="${ctx}/admin/payments"
                                          onsubmit="return confirm('Xác nhận đã nhận được tiền chuyển khoản cho đơn ${p.orderCode}?');">
                                        <input type="hidden" name="action" value="confirm">
                                        <input type="hidden" name="id" value="${p.id}">
                                        <button class="btn btn-primary btn-sm" type="submit">Xác nhận đã nhận tiền</button>
                                    </form>
                                </c:when>
                                <c:when test="${p.bankTransfer and not p.pending}">
                                    <span class="hint">Đã xác nhận: <c:out value="${p.confirmedBy}"/></span>
                                </c:when>
                                <c:otherwise>
                                    <span class="hint">COD thu tiền khi giao hàng</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <p class="hint">Lưu ý: chỉ bản ghi có phương thức BANK_TRANSFER và đang PENDING mới xác nhận được; bấm hai lần hoặc hai admin cùng lúc cũng chỉ ghi nhận một lần.</p>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
