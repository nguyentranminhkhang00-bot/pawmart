<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="ui" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>

<footer class="site-footer">
    <div class="container footer-grid">
        <div>
            <div class="logo logo-small">
                <span class="logo-paw"><ui:icon name="paw"/></span>
                <span class="logo-text">paw<strong>mart</strong></span>
            </div>
            <p class="footer-text">Siêu thị thú cưng online — thức ăn, pate, phụ kiện cho chó mèo.<br>
                Giao nhanh 2 giờ nội thành Đà Nẵng.</p>
        </div>

        <div>
            <h4>Mua sắm</h4>
            <c:forEach var="cat" items="${categories}">
                <a href="${ctx}/products?category=${cat.id}"><c:out value="${cat.name}"/></a>
            </c:forEach>
        </div>

        <div>
            <h4>Hỗ trợ</h4>
            <a href="${ctx}/products">Tất cả sản phẩm</a>
            <a href="${ctx}/cart">Giỏ hàng</a>
            <a href="${ctx}/account">Đơn hàng của tôi</a>
            <a href="${ctx}/register">Đăng ký thành viên</a>
        </div>

        <div>
            <h4>Liên hệ</h4>
            <p class="footer-text">Hotline: 1900 1234<br>
                Email: khangntm.25gt@vku.udn.vn || hoangnv.25gt@vku.udn.vn
                <br>
                Địa chỉ: 56 Hải Sơn, Quận Hải Châu, TP. Đà Nẵng</p>
            <a class="footer-zalo" href="https://zalo.me/0905140507" target="_blank" rel="noopener"><ui:icon name="chat" size="16"/> Chat Zalo: 0901 234 567</a>
        </div>
    </div>

    <div class="footer-bottom">
        <div class="container">© 2026 PawMart — Đồ án Java Web.</div>
    </div>
</footer>

<%-- Nút chat Zalo nổi ở góc phải dưới mọi trang (số demo — thay bằng số/OA thật khi vận hành).
     Footer được include ở mọi trang nên nút này luôn hiện. --%>
<a class="zalo-float" href="https://zalo.me/0905140507" target="_blank" rel="noopener" aria-label="Chat Zalo với PawMart">Zalo</a>
