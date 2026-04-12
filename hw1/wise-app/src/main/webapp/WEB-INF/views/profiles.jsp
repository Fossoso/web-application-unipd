<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="include/head.jsp"/>
    <title>Profiles</title>
</head>
<body>

<c:import url="include/header.jsp"/>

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

<script>
    const CONTEXT_PATH = '${pageContext.request.contextPath}';
    const LOGGED_USER_ROLE_ID = ${not empty sessionScope.AppUser ? sessionScope.AppUser.userRole.id : 'undefined'};
</script>

<script src="${pageContext.request.contextPath}/js/search_users_ajax.js"></script>
</body>
</html>