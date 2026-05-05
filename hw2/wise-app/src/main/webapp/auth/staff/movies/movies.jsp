<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Manage Movies</title>
</head>
<body>

<main>
    <c:import url="/jsp/include/header.jsp"/>

    <div>
        <h1>Manage Movies</h1>
        <input type="text" id="search-input" placeholder="Search Movie by title, actor or genre..." autocomplete="off"
            autofocus>
    </div>

    <hr>

    <c:if test="${not empty message}">
        <c:choose>
            <c:when test="${message.error}">
                <p role="alert" style="color: red; border: 1px solid red; padding: 10px;">
                    <strong><c:out value="${message.message}"/></strong><br/>
                    <c:if test="${not empty message.errorDetails}">
                        <small>Details: <c:out value="${message.errorDetails}"/></small>
                    </c:if>
                </p>
            </c:when>
            <c:otherwise>
                <p role="alert" style="color: green; border: 1px solid green; padding: 10px;">
                    <strong><c:out value="${message.message}"/></strong>
                </p>
            </c:otherwise>
        </c:choose>
    </c:if>

    <div style="margin: 10px 0;">
        <a href="<c:url value='/auth/staff/movies/save-movie'/>">Add New Movie</a>
    </div>

    <div id="result-container">
        <table id="movie-table" border="1">
            <thead>
            <tr>
                <th>ID</th>
                <th>Title</th>
                <th>Year</th>
                <th>Price</th>
                <th>Status</th>
                <th>Relations</th>
                <th>Actions</th>
            </tr>
            </thead>
            <tbody></tbody>
        </table>
        <div id="pagination-area" style="margin: 10px;">
            <ol style="list-style-type: none; padding-inline-start: 0; display: flex; align-items: center; flex-wrap: wrap; gap: 10px;"></ol>
        </div>
    </div> 
</main>
<c:import url="/jsp/include/foot.jsp"/>
<script src="${pageContext.request.contextPath}/js/search_movies.js"></script>
</body>
</html>