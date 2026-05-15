<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Manage Movies</title>
    <meta name="description" content="Wise movie rental app - Movie management page">
    <link rel="stylesheet" href="<c:url value='/css/movie-dashboard.css'/>"/>
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">

    <a href="<c:url value='/auth/staff/movies'/>"
       class="wise-btn wise-btn--ghost go-back">
        <i class="fa-solid fa-circle-arrow-left"></i><span>Back to the Dashboard</span>
    </a>

    <h2 class="wise-page-title">Manage Movies</h2>

    <div class="main-actions">
        <a href="<c:url value='/auth/staff/movies/save-movie'/>"
           class="wise-btn wise-btn--primary">
            Add New Movie
            <i class="fa-solid fa-circle-plus"></i>
        </a>
        <div class="search-container">
            <span class="search-container__icon">
                <i class="fa-solid fa-magnifying-glass"></i>
            </span>
            <input type="text" 
                id="search-input" 
                placeholder="Search movies by title, actor or genre..." 
                aria-label="Search movie" 
                autocomplete="off" 
                autofocus
                class="search-container__input">
        </div>
    </div>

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