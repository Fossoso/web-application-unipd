<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../include/head.jsp"/>
    <title>Movie Details</title>
    <meta name="description" content="Wise movie rental app - Movie details page">
    <style>
        .prop-item:not(:last-child)::after {
            content: ", "
        }
    </style>
</head>
<body>
<c:import url="../../include/header.jsp"/>

<h1>Movie Details</h1>
<hr/>
<c:import url="../../include/show-message.jsp"/>
<c:if test='${not empty movieDetails && !message.error}'>
    <c:set var="movie" value="${movieDetails.movie}"/>
    <div style="display: flex; gap: 40px; flex-wrap: wrap;">
        <img src='<c:url value="/uploads/${movie.posterPic}"/>' width="200" height="300" alt="Poster of ${movie.title}"
             style="border-radius: 24px;">
        <ul style="list-style-type: none; padding-inline-start: 0; display: flex; flex-direction: column; gap: 24px; margin: 0;">
            <li>
                <h2 style="text-transform: uppercase; margin: 0;"><c:out value="${movie.title}"/></h2>
            </li>
            <li>
                <div>
                    <span><c:out value="${movie.releaseYear}"/>,</span>
                    <span><c:out value="${movie.runningTime}"/> minutes</span>
                </div>
                <div>
                    <c:set var="ageRating" value="${movie.ageRating}"/>
                    <span><c:out value="${ageRating.name}"/>:</span>
                    <span><c:out value="${ageRating.description}"/></span>
                </div>
            </li>
            <li>
                <strong>Genres:</strong>
                <c:forEach var="genre" items="${movieDetails.genres}">
                    <span class="prop-item"><c:out value="${genre.name}"/></span>
                </c:forEach>
            </li>
            <li>
                <strong>Direction:</strong>
                <div style="display: inline-flex; gap: 5px;">
                    <c:forEach var="credit" items="${movieDetails.credits}">
                        <c:if test='${fn:toLowerCase(credit.role.name) == "director"}'>
                            <c:set var="worker" value="${credit.worker}"/>
                            <a class="prop-item" href='<c:url value="/auth/person"><c:param name="id" value="${worker.id}"/></c:url>'>
                                <c:out value="${worker.name}"/> <c:out value="${worker.surname}"/>
                            </a>
                        </c:if>
                    </c:forEach>
                </div>
            <li>
                <strong>Audio: </strong>
                <c:forEach var="audio" items="${movieDetails.audios}">
                    <span class="prop-item"><c:out value="${audio.name}"/></span>
                </c:forEach>
            </li>
            <li>
                <strong>Subtitles: </strong>
                <c:forEach var="subtitle" items="${movieDetails.subtitles}">
                    <span class="prop-item"><c:out value="${subtitle.name}"/></span>
                </c:forEach>
            </li>
        </ul>
        <div style="display: flex; flex-direction: column; align-items: center; gap: 10px; align-self: center;">
            <div style="display: flex; flex-direction: column; align-items: center; gap: 10px;">
                <c:choose>
                    <c:when test="${not empty activeRentExpiration}">
                        <a href="<c:url value='/auth/watch/${movie.id}'/>"
                           style="cursor: pointer; background-color: #000; color: #fff; padding: 10px 40px; border-radius: 24px; text-decoration: none; font-weight: bold; text-align: center;">
                            Watch Now
                        </a>
                        <span style="font-size: 0.85em; color: #555;">
                            Expires: <strong><c:out value="${activeRentExpiration}"/></strong>
                        </span>
                        <a href="<c:url value='/auth/extend/${movie.id}'/>">Would you like to extend your rental?</a>
                    </c:when>

                    <c:otherwise>
                        <span>Price per day: <strong><c:out value="${movie.basePriceEur}"/>€</strong></span>
                        <label for="rent-days">Days:</label>
                        <input type="number" id="rent-days" min="1" max="30" value="1"
                               style="width: 60px; text-align: center; padding: 5px; border-radius: 8px; border: 2px solid #000;"/>
                        <button id="rent-btn" data-movie-id="${movie.id}" data-price="${movie.basePriceEur}"
                                style="cursor: pointer; background-color: #fff; padding: 10px 20px; border-radius: 24px; border: 2px solid #000;">
                            Rent for <span id="total-price"><c:out value="${movie.basePriceEur}"/></span>€
                        </button>
                    </c:otherwise>
                </c:choose>
            </div>
            <div style="display: flex; gap: 30px;">
                <button id="like-btn" data-movie-id="${movie.id}"
                        style="cursor: pointer; display: flex; align-items: center; font-size: 30px; padding: 0; background-color: transparent; border: none;">
                    <i id="like-icon" class="${isLiked ? 'fa-solid fa-thumbs-up' : 'fa-regular fa-thumbs-up'}"
                       data-type="action-icon" data-value="${isLiked}"></i>
                </button>
                <button id="wishlist-btn" data-movie-id="${movie.id}"
                        style="cursor: pointer; display: flex; align-items: center; font-size: 30px; padding: 0; background-color: transparent; border: none;">
                    <i id="wishlist-icon" class="${isInWishlist ? 'fa-solid fa-heart' : 'fa-regular fa-heart'}"
                       data-type="action-icon" data-value="${isInWishlist}"></i>
                </button>
            </div>
        </div>
    </div>
    <div>
        <h3>Synopsis:</h3>
        <p><c:out value="${movie.synopsis}"/></p>
    </div>
    <div>
        <h3>Cast:</h3>
        <div style="display: inline-flex; gap: 5px;">
            <c:forEach var="credit" items="${movieDetails.credits}">
                <c:if test='${fn:toLowerCase(credit.role.name) == "actor"}'>
                    <c:set var="worker" value="${credit.worker}"/>
                    <a class="prop-item" href='<c:url value="/auth/person"><c:param name="id" value="${worker.id}"/></c:url>'>
                        <c:out value="${worker.name}"/> <c:out value="${worker.surname}"/>
                    </a>
                </c:if>
            </c:forEach>
        </div>
    </div>
    <c:if test="${not empty movie.trailer}">
        <h3>Trailer:</h3>
        <iframe width="560" height="315" src="https://www.youtube.com/embed/${movie.trailer}"
                title="YouTube video player" frameborder="0"
                allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share"
                referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe>
    </c:if>
</c:if>
<c:import url="../../include/toast.jsp"/>
<c:import url="../../include/foot.jsp"/>
<script type="text/javascript" src='<c:url value="/js/movie_details.js"/>'></script>
</body>
</html>
