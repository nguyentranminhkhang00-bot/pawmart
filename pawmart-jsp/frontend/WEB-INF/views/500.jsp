<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Có lỗi xảy ra — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=21">
</head>
<body class="error-page">
<div class="error-box">
    <p class="error-code">500</p>
    <h1>Có lỗi xảy ra</h1>
    <p>Hệ thống gặp sự cố khi xử lý yêu cầu. Vui lòng thử lại sau.</p>
    <a class="btn btn-primary" href="${ctx}/">Về trang chủ</a>
</div>
</body>
</html>
