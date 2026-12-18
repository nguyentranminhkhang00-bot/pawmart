<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="isEdit" value="${not empty editing && editing.id > 0}"/>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1">
    <title>Mã giảm giá — Quản trị PawMart</title>
    <link rel="stylesheet" href="${ctx}/assets/style.css?v=8">
    <link rel="icon" href="${ctx}/images/favicon.svg">
</head>
<body>
<jsp:include page="/WEB-INF/views/parts/header.jsp"/>
<jsp:include page="/WEB-INF/views/parts/admin-nav.jsp"/>

<main class="container page">
    <div class="page-head">
        <h1>Mã giảm giá</h1>
        <p>Khách chỉ nhìn thấy mã đang bật, đã đến ngày bắt đầu và chưa hết hạn ở trang chủ / trang /vouchers.</p>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <section class="card">
        <h3>
            <c:choose>
                <c:when test="${isEdit}">Sửa mã <c:out value="${editing.code}"/></c:when>
                <c:otherwise>Thêm mã mới</c:otherwise>
            </c:choose>
        </h3>
        <form method="post" action="${ctx}/admin/vouchers" class="form-grid">
            <input type="hidden" name="action" value="save">
            <input type="hidden" name="id" value="${not empty editing ? editing.id : 0}">

            <label>
                Mã giảm giá * (tối đa 30 ký tự)
                <input type="text" name="code" required maxlength="30" style="text-transform:uppercase"
                       placeholder="Ví dụ: SALE20" value="${fn:escapeXml(editing.code)}">
            </label>

            <label>
                Tên chương trình *
                <input type="text" name="name" required maxlength="200" placeholder="Ví dụ: Giảm 20% cuối tuần"
                       value="${fn:escapeXml(editing.name)}">
            </label>

            <label>
                Loại giảm giá *
                <select name="discountType" id="discountTypeSelect">
                    <option value="PERCENT" ${empty editing || editing.discountType == 'PERCENT' ? 'selected' : ''}>Giảm theo phần trăm (%)</option>
                    <option value="FIXED" ${not empty editing && editing.discountType == 'FIXED' ? 'selected' : ''}>Giảm số tiền cố định (đ)</option>
                </select>
            </label>

            <label>
                Giá trị giảm * <span class="hint">(% nếu PERCENT, số tiền nếu FIXED)</span>
                <input type="number" name="discountValue" required min="1"
                       value="${not empty editing ? editing.discountValue : 10}">
            </label>

            <label>
                Đơn tối thiểu (đ)
                <input type="number" name="minOrder" min="0" step="1000"
                       value="${not empty editing ? editing.minOrder : 0}">
            </label>

            <label>
                Giảm tối đa (đ) <span class="hint">Để trống = không giới hạn</span>
                <input type="number" name="maxDiscountAmount" min="1" step="1000"
                       value="${not empty editing && not empty editing.maxDiscountAmount ? editing.maxDiscountAmount : ''}">
            </label>

            <label>
                Ngày bắt đầu <span class="hint">Để trống = dùng ngay</span>
                <input type="date" name="startDate"
                       value="${not empty editing ? editing.startDate : ''}">
            </label>

            <label>
                Ngày kết thúc (HSD) <span class="hint">Để trống = không hạn</span>
                <input type="date" name="expiryDate"
                       value="${not empty editing ? editing.expiryDate : ''}">
            </label>

            <label>
                Tổng số lượt dùng tối đa <span class="hint">Để trống = không giới hạn</span>
                <input type="number" name="usageLimit" min="1"
                       value="${not empty editing && not empty editing.usageLimit ? editing.usageLimit : ''}">
            </label>

            <label>
                Số lượt tối đa / khách <span class="hint">Để trống = không giới hạn</span>
                <input type="number" name="maxUsesPerCustomer" min="1"
                       value="${not empty editing && not empty editing.maxUsesPerCustomer ? editing.maxUsesPerCustomer : ''}">
            </label>

            <label class="checkbox">
                <input type="checkbox" name="active" value="true"
                       ${empty editing || editing.active ? 'checked' : ''}>
                Đang bật (khách được nhập mã)
            </label>

            <div class="form-actions full">
                <button class="btn btn-primary" type="submit">${isEdit ? 'Lưu thay đổi' : 'Thêm mã'}</button>
                <c:if test="${isEdit}">
                    <a class="btn btn-outline" href="${ctx}/admin/vouchers">Huỷ sửa</a>
                </c:if>
            </div>
        </form>
        <p class="hint">Quy tắc tính giảm: PERCENT giảm <code>tạm tính × giá trị%</code>, FIXED giảm thẳng số tiền; sau đó áp mức giảm tối đa (nếu có) và không vượt quá tạm tính. Số lượt đã dùng không tính các đơn đã huỷ (CANCELLED).</p>
    </section>

    <section class="card">
        <h3>Tất cả mã đã tạo (${fn:length(vouchers)})</h3>
        <c:choose>
            <c:when test="${empty vouchers}">
                <p class="hint">Chưa có mã nào. Thêm mã ở form phía trên.</p>
            </c:when>
            <c:otherwise>
                <table class="table">
                    <thead>
                    <tr>
                        <th>Mã / Tên</th>
                        <th>Giảm</th>
                        <th>Điều kiện</th>
                        <th>Lượt dùng</th>
                        <th>Trạng thái</th>
                        <th>Thao tác</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="v" items="${vouchers}">
                        <tr>
                            <td>
                                <strong><c:out value="${v.code}"/></strong><br>
                                <span class="hint"><c:out value="${v.name}"/></span>
                            </td>
                            <td>
                                <strong><c:out value="${v.discountLabel}"/></strong>
                                <c:if test="${not empty v.maxDiscountAmount}">
                                    <br><span class="hint">Tối đa <fmt:formatNumber value="${v.maxDiscountAmount}" type="number"/>đ</span>
                                </c:if>
                            </td>
                            <td>
                                Đơn từ <fmt:formatNumber value="${v.minOrder}" type="number"/>đ
                                <c:if test="${not empty v.startDate}">
                                    <br><span class="hint">Bắt đầu: ${v.startDate}</span>
                                </c:if>
                                <br><span class="hint">HSD: <c:choose><c:when test="${not empty v.expiryDate}">${v.expiryDate}</c:when><c:otherwise>Không hạn</c:otherwise></c:choose></span>
                            </td>
                            <td>
                                Đã dùng: ${v.usedCount}<c:if test="${not empty v.usageLimit}">/${v.usageLimit}</c:if>
                                <c:if test="${not empty v.maxUsesPerCustomer}">
                                    <br><span class="hint">Tối đa ${v.maxUsesPerCustomer} lượt/khách</span>
                                </c:if>
                            </td>
                            <td>
                                <c:choose>
                                    <c:when test="${v.active}"><span class="status-pill status-COMPLETED">Đang bật</span></c:when>
                                    <c:otherwise><span class="status-pill status-CANCELLED">Đã tắt</span></c:otherwise>
                                </c:choose>
                            </td>
                            <td class="cell-actions">
                                <a class="link-brand" href="${ctx}/admin/vouchers?editId=${v.id}">Sửa</a>
                                <form method="post" action="${ctx}/admin/vouchers">
                                    <input type="hidden" name="action" value="toggle">
                                    <input type="hidden" name="id" value="${v.id}">
                                    <input type="hidden" name="active" value="${not v.active}">
                                    <button class="btn btn-outline btn-sm" type="submit">
                                        <c:choose>
                                            <c:when test="${v.active}">Tắt mã</c:when>
                                            <c:otherwise>Bật lại</c:otherwise>
                                        </c:choose>
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<jsp:include page="/WEB-INF/views/parts/footer.jsp"/>
</body>
</html>
