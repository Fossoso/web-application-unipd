<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <c:import url="../../include/head.jsp"/>
    <title>Worker Movies</title>
    <style>
        /* For horizontal layout */
        .movie-card {
            display: inline-block;
            vertical-align: top;
            width: 200px;
            margin: 10px;
            padding: 10px;
            border: 1px solid #ccc; /* Just to see the boundary */
        }

        .movie-card img {
            display: block;
            margin-bottom: 5px;
        }
    </style>
</head>
<body>

<c:import url="../../include/header.jsp"/>
<h1><c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></h1>
<p>Filmography:</p>
<hr/>

<c:choose>
    <c:when test="${empty movies}">
        <p>No movies found.</p>
    </c:when>
    <c:otherwise>
        <c:forEach items="${movies}" var="movie">
            <div class="movie-card">
                <img src="<c:url value='/uploads/${movie.posterPic}'/>" width="180" alt="Poster">

                <strong><c:out value="${movie.title}"/></strong><br/>
                Year: <c:out value="${movie.releaseYear}"/><br/>
                Duration: <c:out value="${movie.runningTime}"/> min<br/>
                Price: €<c:out value="${movie.basePriceEur}"/><br/>
                <a href='<c:url value="/auth/movie"><c:param name="id" value="${movie.id}"/></c:url>'>View Details</a>
            </div>
        </c:forEach>
    </c:otherwise>
</c:choose>
<c:import url="../../include/foot.jsp"/>
</body>
</html>