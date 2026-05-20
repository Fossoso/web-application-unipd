<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Wishlist</title>
    <meta name="description" content="Wise movie rental app - Wishlist page">
    <link rel="stylesheet" href="<c:url value="/css/card.css"/>">
    <link rel="stylesheet" href="<c:url value="/css/cards_grid.css"/>">
</head>

<body>

<c:import url="/jsp/include/header.jsp"/>

<main id="wise-wishlist" class="wise-container">
    
    <h1 class="wise-page-title" id="top">Your Wishlist</h1>

    <section>
        <ul id="movie-list" class="cards-grid">
            <c:forEach var="movie" items="${movies}">
                <li data-movie-id="${movie.id}" class="wise-card-item">
                    <a href='<c:url value="/auth/movie"><c:param name="id" value="${movie.id}"/></c:url>'
                        class="wise-card wise-clean-link" >
                        <img class="wise-card__poster"
                                src='<c:url value="/uploads/${movie.posterPic}"/>'
                                alt="Poster of ${movie.title}">

                        <button class="wise-card__heart wishlist-btn"
                                data-movie-id="${movie.id}">
                            <i class="wishlist-icon fa-solid fa-heart"
                                data-type="action-icon"
                                data-value="true"></i>
                        </button>

                        <div class="wise-card__overlay">
                            <p class="wise-card__title"><c:out value="${movie.title}"/></p>
                            <p class="wise-card__price"><c:out value="${movie.basePriceEur}"/>€/day</p>
                            <span class="wise-card__show-btn">Show</span>
                        </div>
                    </a>
                </li>
            </c:forEach>
        </section>
    </section>
</div>
<c:import url="/jsp/include/toast.jsp"/>
<c:import url="/jsp/include/foot.jsp"/>
<script type="text/javascript" src='<c:url value="/js/toast.js"/>'></script>
<script type="text/javascript" src='<c:url value="/js/wishlist.js"/>'></script>
<jsp:include page="/jsp/include/footer.jsp" />
</body>
</html>