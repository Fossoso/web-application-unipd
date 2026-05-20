<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Movie Search</title>
    <meta name="description" content="Wise movie rental app - Movie search page">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>


<h1 class="wise-page-title">Search in the catalog</h1>


<div class="search-container">
    <span class="search-container__icon">
        <i class="fa-solid fa-magnifying-glass"></i>
    </span>
    <input type="text" 
            id="search-input" 
            placeholder="Search movies by title, actor or genre..." 
            aria-label="Search movies" 
            autocomplete="off" 
            autofocus
            class="search-container__input">
</div>

<hr>

<main id="result-container">
    <ul id="movie-list"
        style="list-style-type: none; padding-inline-start: 0; display: flex; justify-content: flex-start; gap: 30px; flex-wrap: wrap; text-align: center;"></ul>
    <div id="status-container" style="text-align: center;">
        <p id="status-message"
           style="font-size: 20px; color: #000; background-color: #f3f2f2; font-weight: bold; font-style: italic; padding: 20px 10px; border-radius: 10px;">
            Loading...</p>
    </div>
    <div id="pagination-area" style="display: flex; justify-content: center; margin: 10px;">
        <button id="load-more-btn"
                style="display: none; color: #fff; background-color: #B28521; font-size: 20px; padding: 10px 20px; cursor: pointer; border-radius: 5px; border: none;">
            Load More
        </button>
    </div>
</main>
<c:import url="/jsp/include/foot.jsp"/>
<script src="${pageContext.request.contextPath}/js/search.js"></script>
<jsp:include page="/jsp/include/footer.jsp" />
</body>
</html>