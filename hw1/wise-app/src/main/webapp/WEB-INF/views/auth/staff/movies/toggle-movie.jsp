<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Change Movie Status</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>

    <h2>Confirm Status Change</h2>

    <p>Are you sure you want to <strong><c:choose><c:when
            test="${movie.active}">Disable</c:when><c:otherwise>Enable</c:otherwise></c:choose></strong> the movie:
        <c:out value="${movie.title}"/>?</p>

    <form action="<c:url value='/auth/staff/movies/toggle-movie'/>" method="post">
        <input type="hidden" name="id" value="${movie.id}">
        <input type="hidden" name="active" value="${!movie.active}">
        <button type="submit">Confirm</button>
        <a href="<c:url value='/auth/staff/movies'/>">Cancel</a>
    </form>

</main>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>