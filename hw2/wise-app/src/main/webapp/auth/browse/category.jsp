<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Category Movies</title>
    <style>
        /* This is the magic bit for horizontal layout */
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
<c:import url="/jsp/include/header.jsp"/>
<h1><c:out value="${category.name}"/></h1>
<h3><c:out value="${category.description}"/></h3>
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
<c:import url="/jsp/include/foot.jsp"/>
<jsp:include page="/jsp/include/footer.jsp" />
</body>
</html>
