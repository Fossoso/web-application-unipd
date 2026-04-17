<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<header style="display: flex; align-items: center; gap: 30px;">
    <img src="<c:url value="/assets/logo.svg"/>" width="150" alt="logo Wise app"/>
    <nav style="font-size: 20px; display: flex; align-items: center;">
        <a href='<c:url value="/auth/catalog"/>' style="text-decoration: none; color: #000;">Catalog</a>
    </nav>
    <div style="font-size: 20px; display: flex; gap: 20px; margin-left: auto; align-items: center;">
        <a href='<c:url value="/auth/search"/>' style="text-decoration: none; color: #000;">
            <i class="fa-solid fa-magnifying-glass"></i>
        </a>
        <a href='<c:url value="/auth/wishlist"/>' style="text-decoration: none; color: #000;">
            <i class="fa-regular fa-heart"></i>
        </a>
        <c:if test="${AppUser.userRole.id >= 1}">
            <a href='<c:url value="/auth/staff/dashboard"/>' style="text-decoration: none; color: #000;">Dashboard</a>
        </c:if>
        <a href='<c:url value="/auth/profile"/>' style="text-decoration: none; color: #000;">Profile</a>
        <a href='<c:url value="/logout"/>' style="text-decoration: none; color: #000;">Logout</a>
    </div>
</header>