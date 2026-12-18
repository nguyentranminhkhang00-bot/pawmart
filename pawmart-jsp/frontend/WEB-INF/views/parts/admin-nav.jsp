<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<nav class="admin-nav container">
    <a href="${ctx}/admin">Tổng quan</a>
    <a href="${ctx}/admin/products">Sản phẩm</a>
    <a href="${ctx}/admin/orders">Đơn hàng</a>
    <a href="${ctx}/admin/payments">Thanh toán</a>
    <a href="${ctx}/admin/vouchers">Mã giảm giá</a>
    <a href="${ctx}/admin/product-audit">Lịch sử xoá SP</a>
    <a class="admin-back" href="${ctx}/">← Về cửa hàng</a>
</nav>
