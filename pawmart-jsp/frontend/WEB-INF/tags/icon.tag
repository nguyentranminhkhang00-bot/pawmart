<%@ tag pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="name" required="true" type="java.lang.String" %>
<%@ attribute name="size" required="false" type="java.lang.Integer" %>
<%@ attribute name="cssClass" required="false" type="java.lang.String" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%-- Bộ icon nét mảnh (outline) dùng chung: cùng phong cách, kế thừa màu chữ (currentColor). --%>
<c:set var="s" value="${empty size ? 20 : size}"/>
<svg class="ic ${cssClass}" width="${s}" height="${s}" viewBox="0 0 24 24" fill="none"
     stroke="currentColor" stroke-width="1.9" stroke-linecap="round" stroke-linejoin="round"
     aria-hidden="true" focusable="false">
    <c:choose>
        <c:when test="${name == 'phone'}">
            <path d="M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"/>
        </c:when>
        <c:when test="${name == 'paw'}">
            <circle cx="11" cy="4" r="2"/>
            <circle cx="18" cy="8" r="2"/>
            <circle cx="20" cy="16" r="2"/>
            <path d="M9 10a5 5 0 0 1 5 5v3.5a3.5 3.5 0 0 1-6.84 1.045Q6.52 17.48 4.46 16.84A3.5 3.5 0 0 1 5.5 10Z"/>
        </c:when>
        <c:when test="${name == 'user'}">
            <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
            <circle cx="12" cy="7" r="4"/>
        </c:when>
        <c:when test="${name == 'cart'}">
            <circle cx="8" cy="21" r="1"/>
            <circle cx="19" cy="21" r="1"/>
            <path d="M2.05 2.05h2l2.66 12.42a2 2 0 0 0 2 1.58h9.78a2 2 0 0 0 1.95-1.57l1.65-7.43H5.12"/>
        </c:when>
        <c:when test="${name == 'truck'}">
            <path d="M3 6h11v9H3z"/>
            <path d="M14 9h4l3 3v3h-7z"/>
            <circle cx="7" cy="17" r="1.7"/>
            <circle cx="17" cy="17" r="1.7"/>
        </c:when>
        <c:when test="${name == 'package'}">
            <path d="m7.5 4.27 9 5.15"/>
            <path d="M21 8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16Z"/>
            <path d="m3.3 7 8.7 5 8.7-5"/>
            <path d="M12 22V12"/>
        </c:when>
        <c:when test="${name == 'coins'}">
            <circle cx="8" cy="8" r="6"/>
            <path d="M18.09 10.37A6 6 0 1 1 10.34 18"/>
            <path d="M7 6h1v4"/>
            <path d="m16.71 13.88.7.71-2.82 2.82"/>
        </c:when>
        <c:when test="${name == 'rotate'}">
            <path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"/>
            <path d="M3 3v5h5"/>
        </c:when>
        <c:when test="${name == 'ticket'}">
            <path d="M2 9a3 3 0 0 1 0 6v2a2 2 0 0 0 2 2h16a2 2 0 0 0 2-2v-2a3 3 0 0 1 0-6V7a2 2 0 0 0-2-2H4a2 2 0 0 0-2 2Z"/>
            <path d="M13 5v2"/>
            <path d="M13 11v2"/>
            <path d="M13 17v2"/>
        </c:when>
        <c:when test="${name == 'tag'}">
            <path d="M20.59 13.41 13.42 20.58a2 2 0 0 1-2.83 0L2 12V2h10l8.59 8.59a2 2 0 0 1 0 2.82Z"/>
            <circle cx="7" cy="7" r="1.2"/>
        </c:when>
        <c:when test="${name == 'chat'}">
            <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
        </c:when>
        <c:when test="${name == 'dog'}">
            <path d="M11.25 16.25h1.5L12 17z"/>
            <path d="M16 14v.5"/>
            <path d="M4.42 11.247A13.152 13.152 0 0 0 4 14.556C4 18.728 7.582 21 12 21s8-2.272 8-6.444a11.702 11.702 0 0 0-.493-3.309"/>
            <path d="M8 14v.5"/>
            <path d="M8.5 8.5c-.384 1.05-1.083 2.028-2.344 2.5-1.931.722-3.576-.297-3.656-1-.113-.994 1.177-6.53 4-7 1.923-.321 3.651.845 3.651 2.235A7.5 7.5 0 0 1 14 5.277c0-1.39 1.844-2.598 3.767-2.277 2.823.47 4.113 6.006 4 7-.08.703-1.725 1.722-3.656 1-1.261-.472-1.855-1.45-2.239-2.5"/>
        </c:when>
        <c:when test="${name == 'cat'}">
            <path d="M5 9 4 4l4.5 2.6a8 8 0 0 1 7 0L20 4l-1 5"/>
            <path d="M12 21a8 8 0 0 0 8-8v-1a7 7 0 0 0-7-3h-2a7 7 0 0 0-7 3v1a8 8 0 0 0 8 8Z"/>
            <circle cx="9.5" cy="13" r=".8" fill="currentColor" stroke="none"/>
            <circle cx="14.5" cy="13" r=".8" fill="currentColor" stroke="none"/>
            <path d="M12 15v1"/>
            <path d="m9 17.2 1.6-.6"/>
            <path d="m15 17.2-1.6-.6"/>
        </c:when>
        <c:when test="${name == 'receipt'}">
            <path d="M4 2v20l2-1 2 1 2-1 2 1 2-1 2 1 2-1 2 1V2l-2 1-2-1-2 1-2-1-2 1-2-1-2 1Z"/>
            <path d="M14 8H8"/>
            <path d="M16 12H8"/>
            <path d="M13 16H8"/>
        </c:when>
        <c:when test="${name == 'pin'}">
            <path d="M20 10c0 6-8 12-8 12s-8-6-8-12a8 8 0 0 1 16 0Z"/>
            <circle cx="12" cy="10" r="3"/>
        </c:when>
        <c:when test="${name == 'calendar-days'}">
            <rect x="3" y="4" width="18" height="18" rx="2"/>
            <path d="M16 2v4"/>
            <path d="M8 2v4"/>
            <path d="M3 10h18"/>
            <path d="M8 14h.01"/>
            <path d="M12 14h.01"/>
            <path d="M16 14h.01"/>
            <path d="M8 18h.01"/>
            <path d="M12 18h.01"/>
            <path d="M16 18h.01"/>
        </c:when>
        <c:when test="${name == 'calendar'}">
            <rect x="3" y="4" width="18" height="18" rx="2"/>
            <path d="M16 2v4"/>
            <path d="M8 2v4"/>
            <path d="M3 10h18"/>
        </c:when>
        <c:when test="${name == 'calendar-range'}">
            <rect x="3" y="4" width="18" height="18" rx="2"/>
            <path d="M16 2v4"/>
            <path d="M8 2v4"/>
            <path d="M3 10h18"/>
            <path d="M17 14h-6"/>
            <path d="M13 18H7"/>
            <path d="M7 14h.01"/>
            <path d="M17 18h.01"/>
        </c:when>
        <c:when test="${name == 'x-circle'}">
            <circle cx="12" cy="12" r="10"/>
            <path d="m15 9-6 6"/>
            <path d="m9 9 6 6"/>
        </c:when>
        <c:when test="${name == 'check-circle'}">
            <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
            <path d="m9 11 3 3L22 4"/>
        </c:when>
        <c:when test="${name == 'search'}">
            <circle cx="11" cy="11" r="8"/>
            <path d="m21 21-4.3-4.3"/>
        </c:when>
        <c:when test="${name == 'credit-card'}">
            <rect x="2" y="5" width="20" height="14" rx="2"/>
            <path d="M2 10h20"/>
        </c:when>
        <c:when test="${name == 'bank'}">
            <path d="M3 22h18"/>
            <path d="M6 18v-7"/>
            <path d="M10 18v-7"/>
            <path d="M14 18v-7"/>
            <path d="M18 18v-7"/>
            <path d="M12 2 3 7h18Z"/>
        </c:when>
        <c:when test="${name == 'note'}">
            <path d="M12 20h9"/>
            <path d="M16.5 3.5a2.12 2.12 0 0 1 3 3L7 19l-4 1 1-4Z"/>
        </c:when>
        <c:otherwise>
            <circle cx="12" cy="12" r="9"/>
        </c:otherwise>
    </c:choose>
</svg>
