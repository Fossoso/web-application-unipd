<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Link Credits to Movie</title>
    <meta name="description" content="Wise movie rental app - Link credits to movie page">
    <link rel="stylesheet" href="<c:url value='/css/link-entity-to-movie.css'/>">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">

    <a href="<c:url value='/auth/staff/movies'/>"
       class="wise-btn wise-btn--ghost go-back">
        <i class="fa-solid fa-circle-arrow-left"></i><span>Back to Movie Management</span>
    </a>

    <div class="info-bar">
        <span class="wise-mono ${movie.active 
              ? 'movie--public' 
              : 'movie--private'}">
            <c:choose>
                <c:when test="${movie.active}">
                    Public
                </c:when>
                <c:otherwise>
                    Private
                </c:otherwise>
            </c:choose>
        </span>
        <span class="year"><c:out value="${movie.releaseYear}"/></span>
    </div>

    <h2 class="wise-page-title"><c:out value="${movie.title}"/></h2>

    <h3 class="wise-mono section-title">Link Credits:</h3>

    <div style="display: flex; align-items: center; gap: 20px; margin-bottom: 50px;">
        <input type="hidden" name="selected-worker-id" id="selected-worker-id" value=""> 
        <div id="search-container" style="position: relative;">
            <input type="text" id="search-input" placeholder="Search Worker..." autocomplete="off">
            <div id="suggestions" style="display: none; background-color: #fff; position: absolute; top: 100%; left: 0; width: 100%; border: 1px solid #000; z-index: 999;"></div>
        </div>
        <div style="display: flex; flex-direction: column; gap: 5px;">
            <c:if test="${not empty movieRoles}">
                <label for="movie-roles">Select a movie role:</label>
                <select name="movie-roles" id="movie-roles">
                    <c:forEach var="role" items="${movieRoles}">
                        <option value="${role.id}">
                            <c:out value="${role.name}"/>
                        </option>
                    </c:forEach>
                </select>
            </c:if>
        </div>
        <button type="button" id="add-credit-btn" disabled>Add</button>
    </div>

    <hr/>

    <h3>Credits already associated:</h3> 
    <table border="1" id="credits-table" data-movie-id="${movie.id}">
        <thead>
        <tr>
            <th>Name</th>
            <th>Surname</th>
            <th>Role</th>
            <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="credit" items="${credits}">
            <c:set var="worker" value="${credit.worker}"/>
            <c:set var="role" value="${credit.role}"/>
            <tr class="credit-row" data-worker-id="${worker.id}" data-role-id="${role.id}">
                <td><c:out value="${worker.name}"/></td>
                <td><strong><c:out value="${worker.surname}"/></strong></td>
                <td><c:out value="${role.name}"/></td>
                <td>
                    <div style="display: flex; gap: 15px; align-items: center; justify-content: center; padding: 5px;">
                        <button type="button" class="delete-button" style="color: #770e0e; cursor: pointer; display: flex; align-items: center; font-size: 22px; padding: 0; background-color: transparent; border: none;">
                            <i class="delete-icon fa-solid fa-trash-can" data-type="action-icon"></i>
                        </button>
                    </div>
                </td>
            </tr>
        </c:forEach>
        </tbody>
    </table>
</main>
<c:import url="/jsp/include/toast.jsp"/>
<c:import url="/jsp/include/foot.jsp"/>
<script type="text/javascript" src='<c:url value="/js/toast.js"/>'></script>
<script type="text/javascript" src='<c:url value="/js/link_credits_to_movie.js"/>'></script>
</body>
</html>