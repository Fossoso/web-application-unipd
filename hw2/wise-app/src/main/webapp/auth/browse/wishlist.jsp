<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Wishlist</title>
    <meta name="description" content="Wise movie rental app - Wishlist page">
</head>
<body>
<c:import url="/jsp/include/header.jsp"/>
<h1 style="text-align: center;">Wishlist</h1>
<hr>
<div id="wishlist-container">
    <c:choose>
        <c:when test='${!message.error && not empty movies}'>
            <ul id="movie-list"
                style="list-style-type: none; padding-inline-start: 0; display: flex; justify-content: flex-start; gap: 30px; flex-wrap: wrap; text-align: center;">
                <c:forEach var="movie" items="${movies}">
                    <li data-movie-id="${movie.id}" class="movie-card"
                        style="flex: 0 1 200px; display: flex; flex-direction: column; align-items: center;">
                        <div style="position: relative; width: 150px; height: 225px;">
                            <a href='<c:url value="/auth/movie"><c:param name="id" value="${movie.id}"/></c:url>'
                               style="display: block; text-decoration: none; color: black;">
                                <img src='<c:url value="/uploads/${movie.posterPic}"/>'
                                     style="display: block; width: 100%; height: auto;" alt="Poster of ${movie.title}">
                            </a>
                            <button class="wishlist-btn"
                                    style="position: absolute; right: 0; bottom: 0; background-color: #fff; font-size: 20px; cursor: pointer; display: flex; align-items: center; padding: 5px; border: 1px solid #000;">
                                <i class="wishlist-icon fa-solid fa-heart" data-type="action-icon"
                                   data-value="true"></i>
                            </button>
                        </div>
                        <a href='<c:url value="/auth/movie"><c:param name="id" value="${movie.id}"/></c:url>'
                           style="display: block; text-decoration: none; color: black;">
                            <h3><c:out value="${movie.title}"/></h3>
                        </a>
                        <span>Price: <c:out value="${movie.basePriceEur}"/>€</span>
                    </li>
                </c:forEach>
            </ul>
        </c:when>
        <c:otherwise>
            <div id="status-container" style="text-align: center;">
                <p id="status-message"
                   style="font-size: 20px; color: #000; background-color: #f3f2f2; font-weight: bold; font-style: italic; margin-bottom: 40px; padding: 20px 10px; border-radius: 10px;">
                    No movies found in the wishlist.</p>
                <a href="/auth/catalog"
                   style="text-decoration: none; color: #fff; background-color: #B28521; margin-top: 20px; padding: 10px 20px; border-radius: 10px;">Go
                    back to the Home</a>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<c:import url="/jsp/include/toast.jsp"/>
<c:import url="/jsp/include/foot.jsp"/>
<script type="text/javascript" src='<c:url value="/js/toast.js"/>'></script>
<script type="text/javascript" src='<c:url value="/js/wishlist.js"/>'></script>
</body>
</html>