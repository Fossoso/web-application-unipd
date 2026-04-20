<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Link Categories to Movie</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>
    <h2>Link Categories to <c:out value="${movie.title}"/> (<c:out value="${movie.releaseYear}"/>)</h2>

    <c:if test="${not empty message}">
        <div role="alert"
             style="color: ${message.error ? 'red' : 'green'}; border: 1px solid ${message.error ? 'red' : 'green'}; padding: 10px; margin-bottom: 10px;">
            <strong><c:out value="${message.message}"/></strong>
        </div>
    </c:if>

    <c:choose>
        <c:when test="${empty categories}">
            <p>No categories found.</p>
        </c:when>
        <c:otherwise>
            <table border="1" id="entity-table" data-movie-id="${movie.id}" data-entity-type="category">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Description</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="category" items="${categories}">
                    <c:set var="resource" value="${category.resource}"/>
                    <tr class="entity-row" data-entity-id="${resource.id}">
                        <td><c:out value="${resource.id}"/></td>
                        <td><strong><c:out value="${resource.name}"/></strong></td>
                        <td><c:out value="${resource.description}"/></td>
                        <td>
                            <div style="display: flex; gap: 15px; align-items: center; justify-content: center; padding: 5px;">
                                <button type="button" class="action-button"
                                        style="color: ${category.selected ? '#665f5f' : '#000'}; cursor: pointer; display: flex; align-items: center; font-size: 22px; padding: 0; background-color: transparent; border: none;">
                                    <i class="action-icon ${category.selected ? 'fa-solid fa-circle-minus' : 'fa-solid fa-circle-plus'}"
                                       data-type="action-icon" data-value="${category.selected}"></i>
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
<c:import url="../../../include/toast.jsp"/>
<c:import url="../../../include/foot.jsp"/>
<script type="text/javascript" src='<c:url value="/js/link_entity_to_movie.js"/>'></script>
</body>
</html>