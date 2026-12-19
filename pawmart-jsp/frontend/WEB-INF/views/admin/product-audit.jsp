<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Lịch sử xoá sản phẩm — Quản trị PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=20">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <nav class="breadcrumb">
        <a href="${ctx}/admin/products">Quản lý sản phẩm</a> /
        <span>Lịch sử xoá sản phẩm</span>
    </nav>

    <div class="page-head">
        <h1>Lịch sử xoá mềm sản phẩm</h1>
        <p>Ghi lại ai đã xoá mềm sản phẩm nào, lúc nào và lý do — không sửa/xoá được để giữ audit.</p>
    </div>

    <c:choose>
        <c:when test="${empty audits}">
            <div class="empty-state">
                <p>Chưa có sản phẩm nào bị xoá mềm.</p>
                <a class="btn btn-outline" href="${ctx}/admin/products">← Về quản lý sản phẩm</a>
            </div>
        </c:when>
        <c:otherwise>
            <table class="table">
                <thead>
                <tr>
                    <th>Thời điểm</th>
                    <th>Sản phẩm</th>
                    <th>Người thực hiện</th>
                    <th>Lý do / Chi tiết</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="a" items="${audits}">
                    <tr>
                        <td>${a.deletedAt}</td>
                        <td>
                            <strong><c:out value="${a.goodName}"/></strong><br>
                            <span class="hint">Mã SP: <c:out value="${a.goodId}"/></span>
                        </td>
                        <td>
                            <c:out value="${a.adminName}"/><br>
                            <span class="hint">Admin: <c:out value="${a.managerId}"/></span>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${not empty a.details}"><c:out value="${a.details}"/></c:when>
                                <c:otherwise><span class="hint">Không ghi lý do</span></c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
            <p class="hint">Muốn khôi phục sản phẩm đã xoá: vào <a class="link-brand" href="${ctx}/admin/products">Quản lý sản phẩm</a> và bấm "Khôi phục" ở dòng tương ứng.</p>
        </c:otherwise>
    </c:choose>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
