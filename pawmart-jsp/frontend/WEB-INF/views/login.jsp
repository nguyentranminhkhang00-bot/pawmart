<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng nhập — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <div class="auth-box">
        <h1>Đăng nhập</h1>
        <p class="hint">Chào mừng bạn quay lại PawMart!</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${ctx}/login" class="stack">
            <input type="hidden" name="next" value="${fn:escapeXml(param.next)}">
            <label>
                Tài khoản
                <input type="text" name="username" required autocomplete="username"
                       placeholder="VD: email@example.com"
                       value="${fn:escapeXml(username)}">
            </label>
            <label>
                Mật khẩu
                <input type="password" name="password" required>
            </label>
            <button class="btn btn-primary btn-block" type="submit">Đăng nhập</button>
        </form>

        <p class="hint center">Chưa có tài khoản? <a href="${ctx}/register">Đăng ký ngay</a></p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
