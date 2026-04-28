<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>Profiles</title>
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<header id="search-header">
    <h1>Registered Users</h1>
    <input type="text" id="searchInput" placeholder="Search Users by ..." autocomplete="off" autofocus>
</header>

<main>
    <c:if test="${not empty message}">
        <p role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/><br/>
            Details: <c:out value="${message.errorDetails}"/>
        </p>
    </c:if>

    <div id="resultsContainer">
        <!-- Search results will be loaded here via AJAX -->
    </div>
</main>

<c:import url="/jsp/include/foot.jsp"/>
<script>
    const LOGGED_USER_ROLE_ID = ${not empty AppUser ? AppUser.userRole.id : 'undefined'};
    const LOGGED_USER_ID = ${not empty AppUser ? AppUser.id : 'undefined'};
</script>
<script src="${pageContext.request.contextPath}/js/search_users_ajax.js"></script>
</body>
</html>