<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/WEB-INF/views/include/head.jsp"/>
    <title>WISE - Login Success</title>
</head>
<body>
<header style="display: flex; justify-content: space-around; align-items: center; padding: 8px;">
    <img src='<c:url value="/assets/logo.svg"/>' width="150" alt="logo Wise app"/>
</header>

<main style="display: flex; flex-direction: column; align-items: center; padding: 2rem 1rem;">

    <h2>
        <c:choose>
            <c:when test="${not empty AppUser.firstName and not empty AppUser.lastName}">
                Welcome, <c:out value="${AppUser.firstName}"/> <c:out value="${AppUser.lastName}"/>!
            </c:when>
            <c:when test="${not empty AppUser.firstName and empty AppUser.lastName}">
                Welcome, <c:out value="${AppUser.firstName}"/>!
            </c:when>
            <c:otherwise>
                Welcome!
            </c:otherwise>
        </c:choose>
    </h2>

    <p style="font-size: 0.9rem; color: #555;">You are now logged into the WISE application.</p>

    <div style="
        width: 100%;
        max-width: 400px;
        border: 1px solid #ccc;
        border-radius: 6px;
        padding: 1rem;
        margin-top: 1rem;
    ">
        <p style="margin: 0 0 0.5rem 0; font-size: 0.9rem;">
            <strong>Email:</strong> <c:out value="${AppUser.email}"/>
        </p>
        <p style="margin: 0; font-size: 0.9rem;">
            <strong>Role:</strong> <c:out value="${AppUser.userRole.description}"/>
        </p>
    </div>

    <p style="margin-top: 1.5rem; font-size: 1rem;">Take a look at our movies catalog!</p>

    <a href="<c:url value="/auth/catalog"/>">
        <button type="button" style="
            padding: 0.75rem 1.5rem;
            background-color: #B28521;
            color: white;
            border: none;
            border-radius: 6px;
            font-size: 1rem;
            cursor: pointer;
        ">Watch</button>
    </a>

    <div style="margin-top: 2rem; font-size: 0.9rem;">
        <a href="<c:url value="/logout"/>">Logout</a>
    </div>

</main>
<c:import url="/WEB-INF/views/include/foot.jsp"/>
<c:import url="/WEB-INF/views/include/footer.jsp"/>
</body>
</html>