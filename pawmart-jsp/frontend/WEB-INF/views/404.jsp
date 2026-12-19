<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Không tìm thấy trang — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
</head>
<body class="error-page">
<div class="error-box">
    <p class="error-code">404</p>
    <h1>Không tìm thấy trang</h1>
    <p>Trang bạn tìm có thể đã bị xoá hoặc đường dẫn không đúng.</p>
    <a class="btn btn-primary" href="${ctx}/">Về trang chủ</a>
</div>
</body>
</html>
