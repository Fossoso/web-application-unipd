<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!--
To-Do: check if movieDetails != null
-->
<c:set var="movie" value="${movieDetails.movie}"/>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Watching: <c:out value="${movie.title}"/></title>
</head>
<body>
<c:import url="/jsp/include/header.jsp"/>
<h1><c:out value="${movie.title}"/></h1>
<p>Rental expires: <c:out value="${expiration}"/></p>
<a href="<c:url value='/auth/movie'><c:param name='id' value='${movie.id}'/></c:url>">
    &larr; Go Back
</a>

<hr/>

<main>
    <iframe
            width="800"
            height="450"
            src="https://www.youtube.com/embed/${movie.trailer}?autoplay=1"
            title="<c:out value='${movie.title}'/> Player"
            frameborder="0"
            allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
            allowfullscreen>
    </iframe>
</main>
<c:import url="/jsp/include/foot.jsp"/>
</body>
</html>