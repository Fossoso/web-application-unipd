<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="include/head.jsp"/>
    <title>Manage Movies</title>
</head>
<body>

<main>
    <c:import url="include/header.jsp"/>

    <h2>Manage Movies</h2>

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

    <c:choose>
        <c:when test="${empty movies}">
            <p>No active movies found.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <thead>
                <tr>
                    <th>Poster</th>
                    <th>ID</th>
                    <th>Title</th>
                    <th>Year</th>
                    <th>Price</th>
                    <th>Status</th>
                    <th>Relations</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="movie" items="${movies}">
                    <tr>
                        <td>
                            <c:if test="${not empty movie.posterPic}">
                                <%-- Safely handle pathing for older vs newly uploaded images --%>
                                <c:set var="posterPath" value="${movie.posterPic}"/>
                                <c:if test="${!posterPath.contains('/')}">
                                    <c:set var="posterPath" value="uploads/${posterPath}"/>
                                </c:if>
                                <img src="<c:url value='/${posterPath}'/>" alt="Poster" height="50">
                            </c:if>
                        </td>
                        <td><c:out value="${movie.id}"/></td>
                        <td><strong><c:out value="${movie.title}"/></strong></td>
                        <td><c:out value="${movie.releaseYear}"/></td>
                        <td>&euro;<c:out value="${movie.basePriceEur}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${movie.active}">
                                    <span style="color: green;">Active</span>
                                </c:when>
                                <c:otherwise>
                                    <span style="color: red;">Inactive</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <div style="display: flex; flex-direction: column; gap: 5px;">
                                <a href="<c:url value='/auth/staff/movies/link-genres-to-movie'><c:param name='id' value='${movie.id}'/></c:url>">Genres</a>
                                <a href="<c:url value='/auth/staff/movies/link-audios-to-movie'><c:param name='id' value='${movie.id}'/></c:url>">Audios</a>
                                <a href="<c:url value='/auth/staff/movies/link-subtitles-to-movie'><c:param name='id' value='${movie.id}'/></c:url>">Subtitles</a>
                                <a href="<c:url value='/auth/staff/movies/link-categories-to-movie'><c:param name='id' value='${movie.id}'/></c:url>">Categories</a>
                                <a href="<c:url value='/auth/staff/movies/link-credits-to-movie'><c:param name='id' value='${movie.id}'/></c:url>">Credits</a>
                            </div>
                        </td>
                        <td>
                            <div style="display: flex; gap: 15px;">
                                <a href="<c:url value='/auth/staff/movies/save-movie'><c:param name='id' value='${movie.id}'/></c:url>">Edit</a>

                                <a href="<c:url value='/auth/staff/movies/deactivate-movie'><c:param name='id' value='${movie.id}'/></c:url>">
                                    <c:choose>
                                        <c:when test="${movie.active}">Deactivate</c:when>
                                        <c:otherwise>Activate</c:otherwise>
                                    </c:choose>
                                </a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
<c:import url="include/foot.jsp"/>
</body>
</html>