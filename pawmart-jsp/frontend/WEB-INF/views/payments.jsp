<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lịch sử thanh toán — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=21">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <nav class="breadcrumb">
        <a href="${ctx}/account">Tài khoản</a> /
        <span>Lịch sử thanh toán</span>
    </nav>

    <div class="page-head">
        <h1><span class="title-icon"><ui:icon name="receipt"/></span>Lịch sử thanh toán</h1>
        <p>Các giao dịch thanh toán gắn với đơn hàng của bạn. Chuyển khoản ngân hàng được shop xác nhận thủ công sau khi đối chiếu.</p>
    </div>

    <c:choose>
        <c:when test="${empty payments}">
            <div class="empty-state">
                <p>Bạn chưa có giao dịch thanh toán nào.</p>
                <a class="btn btn-primary" href="${ctx}/products">Mua sắm ngay</a>
            </div>
        </c:when>
        <c:otherwise>
            <table class="table">
                <thead>
                <tr>
                    <th>Mã đơn</th>
                    <th>Phương thức</th>
                    <th>Số tiền</th>
                    <th>Trạng thái</th>
                    <th>Xác nhận</th>
                    <th>Tạo lúc</th>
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
                        <td>
                            <c:choose>
                                <c:when test="${not empty p.paidAt}">
                                    ${p.paidAt}
                                    <c:if test="${not empty p.confirmedBy}">
                                        <br><span class="hint">bởi <c:out value="${p.confirmedBy}"/></span>
                                    </c:if>
                                </c:when>
                                <c:otherwise><span class="hint">Chưa xác nhận</span></c:otherwise>
                            </c:choose>
                        </td>
                        <td>${p.createdAt}</td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <p class="hint">Thanh toán COD được thu tiền mặt khi shipper giao hàng. Thanh toán chuyển khoản sẽ chuyển sang "Đã thanh toán" sau khi shop kiểm tra giao dịch.</p>
        </c:otherwise>
    </c:choose>

    <a class="btn btn-outline" href="${ctx}/account">← Về trang tài khoản</a>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
