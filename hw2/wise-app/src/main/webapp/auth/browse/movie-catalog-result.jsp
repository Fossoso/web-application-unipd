<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Movie Catalog | Wise</title>
    <meta name="description" content="Explore our movie collections.">
    <link rel="stylesheet" href="<c:url value="/css/card.css"/>">
    <link rel="stylesheet" href="<c:url value="/css/cards_row.css"/>">
    <link rel="stylesheet" href="<c:url value="/css/catalog_page.css"/>">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main>
    <div class="catalog-page-title-container">
        <h1 class="wise-page-title" id="top">Movie Catalog</h1>
    </div>

    <c:if test='${!message.error}'>
        <c:forEach var="collection" items="${collections}">
            <section class="carousel-section">
                <c:set var="category" value="${collection.category}"/>

                <div class="catalog-section-head">
                    <div class="catalog-category-title-container">
                        <h2 class="catalog-category-title"><c:out value="${category.name}"/></h2>
                        <span class="catalog-category-label">Category</span>
                    </div>

                    <a href='<c:url value="/auth/category"><c:param name="id" value="${category.id}"/></c:url>'
                    class="wise-clean-link wise-mono catalog-more-link">
                        <span>Show more</span>
                        <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 640" width="12" height="12" fill="currentColor">
                            <path d="M598.6 297.4C611.1 309.9 611.1 330.2 598.6 342.7L470.6 470.7C461.4 479.9 447.7 482.6 435.7 477.6C423.7 472.6 416 460.9 416 448L416 384L80 384C53.5 384 32 362.5 32 336L32 304C32 277.5 53.5 256 80 256L416 256L416 192C416 179.1 423.8 167.4 435.8 162.4C447.8 157.4 461.5 160.2 470.7 169.3L598.7 297.3z"/>
                        </svg>
                    </a>
                </div>

                <div class="wise-card-row-container">
                    <button class="nav-btn prev" onclick="scrollRow(this, -1)" aria-label="Scroll left">&#10094;</button>
                    <button class="nav-btn next" onclick="scrollRow(this, 1)" aria-label="Scroll right">&#10095;</button>

                    <ul class="wise-card-row">
                        <c:forEach var="movie" items="${collection.movies}">
                            <li class="wise-card-item">
                                <a href='<c:url value="/auth/movie"><c:param name="id" value="${movie.id}"/></c:url>'
                                class="wise-card wise-clean-link">
                                    <img class="wise-card__poster"
                                        src='<c:url value="/uploads/${movie.posterPic}"/>'
                                        alt="Poster of ${movie.title}">

                                    <div class="wise-card__overlay">
                                        <p class="wise-card__title"><c:out value="${movie.title}"/></p>
                                        <p class="wise-card__price"><c:out value="${movie.basePriceEur}"/>€/day</p>
                                        <span class="wise-card__show-btn">Show</span>
                                    </div>
                                </a>
                            </li>
                        </c:forEach>
                    </ul>
                </div>
            </section>
        </c:forEach>
    </c:if>
</main>

<c:import url="/jsp/include/back-to-top.jsp" />
<c:import url="/jsp/include/foot.jsp"/>
<script src="<c:url value='/js/scroll_row_card.js'/>"></script>
<script src="<c:url value='/js/back_to_top.js'/>"></script>

<jsp:include page="/jsp/include/footer.jsp" />
</body>
</html>