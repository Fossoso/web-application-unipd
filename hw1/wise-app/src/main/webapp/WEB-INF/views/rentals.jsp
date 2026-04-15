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
        <c:choose>
            <c:when test="${empty rentals}">
                <p>No rentals found.</p>
            </c:when>
            <c:otherwise>
                <table border="1">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>User Email</th>
                        <th>First Name</th>
                        <th>Last Name</th>
                        <th>Movie Title</th>
                        <th>Checkout</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach var="rent" items="${rentals}">
                        <tr>
                            <td><c:out value="${rent.id}"/></td>
                            <td><c:out value="${rent.email}"/></td>
                            <td><c:out value="${rent.firstName}"/></td>
                            <td><c:out value="${rent.lastName}"/></td>
                            <td><c:out value="${rent.movieTitle}"/></td>
                            <td><c:out value="${rent.checkout}"/></td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </c:otherwise>
        </c:choose>
    </div>

</main>

<script>
    const CONTEXT_PATH = '${pageContext.request.contextPath}';
</script>

<script src="${pageContext.request.contextPath}/js/search_rentals_ajax.js"></script>
</body>
</html>