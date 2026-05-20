<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html>
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Worker Filmography</title>
    <meta name="description" content="Wise movie rental app - Movie person page">
    <link rel="stylesheet" href="<c:url value='/css/movie-details.css'/>">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>
<main class="wise-container">
<div class="wd-eyebrow-row">
    <h1 class="wise-page-title"><c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></h1>
    <p class="wise-mono">Filmography</p>
</div>

<c:choose>
    <c:when test="${empty movies}">
        <p>No movies found.</p>
    </c:when>
    <c:otherwise>
        <div class="wise-card-grid">
            <c:forEach items="${movies}" var="movie">

                <a class="wise-card" href ="<c:url value="/auth/movie"><c:param name="id" value="${movie.id}"/></c:url>">
                    <img class="wise-card__poster"
                         src="<c:url value='/uploads/${movie.posterPic}'/>"
                         alt="Poster of ${movie.title}">
                    <div class="wise-card__overlay">
                        <h3 class="wise-card__title"><c:out value="${movie.title}"/></h3>
                        <p class="wise-card__price"><c:out value="${movie.basePriceEur}"/>€/day</p>
                        <span class="wise-card__rent-btn">Rent</span>
                    </div>
                </a>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

</main>
<c:import url="/jsp/include/foot.jsp"/>
<jsp:include page="/jsp/include/footer.jsp" />
</body>
</html>