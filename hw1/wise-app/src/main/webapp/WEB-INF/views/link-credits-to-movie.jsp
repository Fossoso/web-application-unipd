<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="include/head.jsp"/>
    <title>Link Credits to Movie</title>
</head>
<body>

<main>
    <c:import url="include/header.jsp"/>
    <h2>Link Credits to Movie</h2>

    <c:if test="${not empty message}">
        <div role="alert"
             style="color: ${message.error ? 'red' : 'green'}; border: 1px solid ${message.error ? 'red' : 'green'}; padding: 10px; margin-bottom: 10px;">
            <strong><c:out value="${message.message}"/></strong>
        </div>
    </c:if>

    <div style="display: flex; align-items: center; gap: 20px; margin-bottom: 50px;">
        <input type="hidden" name="movie-id" value="${movieId}">
        <input type="hidden" id="selected-worker-id" value="">
        <div style="position: relative;">
            <input type="text" id="search-input" placeholder="Search Worker..." autocomplete="off" autofocus>
            <div id="suggestions"
                 style="display: none; background-color: #fff; position: absolute; top: 100%; left: 0; width: 100%; border: 1px solid #000; z-index: 999;"></div>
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

    <c:choose>
        <c:when test="${empty credits}">
            <p>No credits found.</p>
        </c:when>
        <c:otherwise>
            <table border="1" id="credits-table" data-movie-id="${movieId}">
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
                    <tr class="credit-row">
                        <td><c:out value="${worker.name}"/></td>
                        <td><strong><c:out value="${worker.surname}"/></strong></td>
                        <td><strong><c:out value="${role.name}"/></strong></td>
                        <td>
                            <div style="display: flex; gap: 15px; align-items: center; justify-content: center; padding: 5px;">
                                <button type="button" class="action-button"
                                        style="color: #770e0e; cursor: pointer; display: flex; align-items: center; font-size: 22px; padding: 0; background-color: transparent; border: none;">
                                    <i class="action-icon fa-solid fa-trash-can" data-type="action-icon"></i>
                                </button>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
<c:import url="include/toast.jsp"/>
<c:import url="include/foot.jsp"/>
<script type="text/javascript" src='<c:url value="/js/link_credits_to_movie.js"/>'></script>
</body>
</html>