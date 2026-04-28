<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>Rentals</title> </head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<header id="search-header">
    <h1>Rentals</h1>
    <input type="text" id="searchInput" placeholder="Search Rental by Email or Movie Title" autocomplete="off" autofocus>
    <label>
        <input type="checkbox" id="checkEmail" checked> Email
    </label>
    <label>
        <input type="checkbox" id="checkTitle" checked> Film Title
    </label>
</header>

<main>

    <c:if test="${not empty message}">
        <p role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/>
        </p>
    </c:if>

    <div id="resultsContainer">
        <!-- Search results will be loaded here via AJAX -->
    </div>

</main>

<c:import url="/jsp/include/foot.jsp"/>
<script>
    const CONTEXT_PATH = '${pageContext.request.contextPath}';
</script>
<script src="${pageContext.request.contextPath}/js/search_rentals_ajax.js"></script>
</body>
</html>