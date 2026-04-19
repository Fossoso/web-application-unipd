<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Manage Genres</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>
    <h2>Manage Genres</h2>

    <c:if test="${not empty message}">
        <div role="alert"
             style="color: ${message.error ? 'red' : 'green'}; border: 1px solid ${message.error ? 'red' : 'green'}; padding: 10px; margin-bottom: 10px;">
            <strong><c:out value="${message.message}"/></strong>
        </div>
    </c:if>

    <div style="margin: 10px 0;">
        <a href="<c:url value='/auth/staff/genres/add-genre'/>">Add New Genre</a>
    </div>

    <c:choose>
        <c:when test="${empty genres}">
            <p>No genres found.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Genre Name</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="genre" items="${genres}">
                    <tr>
                        <td><c:out value="${genre.id}"/></td>
                        <td><strong><c:out value="${genre.name}"/></strong></td>
                        <td>
                            <div style="display: flex; gap: 15px;">
                                <a href="<c:url value='/auth/staff/genres/edit-genre'><c:param name='id' value='${genre.id}'/></c:url>">Edit</a>
                                <a href="<c:url value='/auth/staff/genres/delete-genre'><c:param name='id' value='${genre.id}'/></c:url>">Delete</a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>