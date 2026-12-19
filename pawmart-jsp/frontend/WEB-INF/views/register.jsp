<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Đăng ký — PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>

<main class="container page">
    <div class="auth-box">
        <h1>Đăng ký thành viên</h1>
        <p class="hint">Tạo tài khoản để tích điểm và theo dõi đơn hàng.</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${ctx}/register" class="stack">
            <label>
                Họ tên *
                <input type="text" name="fullName" required value="${fn:escapeXml(formFullName)}">
            </label>
            <label>
                Email *
                <input type="email" name="email" required value="${fn:escapeXml(formEmail)}">
            </label>
            <label>
                Số điện thoại
                <input type="text" name="phone" value="${fn:escapeXml(formPhone)}">
            </label>
            <label>
                Mật khẩu * (tối thiểu 6 ký tự)
                <input type="password" name="password" required minlength="6">
            </label>
            <label>
                Nhập lại mật khẩu *
                <input type="password" name="confirmPassword" required minlength="6">
            </label>
            <button class="btn btn-primary btn-block" type="submit">Đăng ký</button>
        </form>

        <p class="hint center">Đã có tài khoản? <a href="${ctx}/login">Đăng nhập</a></p>
    </div>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
