<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="include/head.jsp"/>
    <title>Movie Catalog</title>
    <meta name="description" content="Wise movie rental app - Movie catalog page">
</head>
<body>
<c:import url="include/header.jsp"/>
<h1>Movie Catalog</h1>
<hr/>
<c:import url="include/show-message.jsp"/>
<c:if test='${!message.error}'>
    <ul style="list-style-type: none; padding-inline-start: 0; display: flex; flex-direction: column; gap: 30px;">
        <c:forEach var="collection" items="${collections}">
            <li>
                <c:set var="category" value="${collection.category}"/>
                <div style="display: flex; align-items: center; gap: 24px">
                    <h2><c:out value="${category.name}"/></h2>
                    <a href='<c:url value="/auth/category"><c:param name="id" value="${category.id}"/></c:url>'
                       style="display: flex; flex-direction: column; align-items: center;">
                        <span>Show more</span>
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 640" width="30" height="30">
                            <!--!Font Awesome Free v7.2.0 by @fontawesome - https://fontawesome.com License - https://fontawesome.com/license/free Copyright 2026 Fonticons, Inc.-->
                            <path d="M598.6 297.4C611.1 309.9 611.1 330.2 598.6 342.7L470.6 470.7C461.4 479.9 447.7 482.6 435.7 477.6C423.7 472.6 416 460.9 416 448L416 384L80 384C53.5 384 32 362.5 32 336L32 304C32 277.5 53.5 256 80 256L416 256L416 192C416 179.1 423.8 167.4 435.8 162.4C447.8 157.4 461.5 160.2 470.7 169.3L598.7 297.3z"/>
                        </svg>
                    </a>
                </div>
                <ul style="list-style-type: none; padding-inline-start: 0; display: flex; gap: 30px; overflow-x: scroll; text-align: center;">
                    <c:forEach var="movie" items="${collection.movies}">
                        <li>
                            <a href='<c:url value="/auth/movie"><c:param name="id" value="${movie.id}"/></c:url>'
                               style="display: block; text-decoration: none; color: black;">
                                <img src='<c:url value="/uploads/${movie.posterPic}"/>' width="150" height="225"
                                     alt="Poster of ${movie.title}">
                                <h3><c:out value="${movie.title}"/></h3>
                                <span>Price: <c:out value="${movie.basePriceEur}"/>€</span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </li>
        </c:forEach>
    </ul>
</c:if>
<c:import url="include/foot.jsp"/>
</body>
</html>
