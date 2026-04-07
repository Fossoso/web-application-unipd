<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Movie Search</title>
</head>
<body>

<header id="search-header">
    <h1>Search in the catalog</h1>
    <input type="text" id="searchInput" placeholder="Search Movie by title, actor or genre..." autocomplete="off" autofocus>
</header>

<hr>

<main id="resultsContainer">
    <p>Loading catalog...</p>
</main>

<script>
    const CONTEXT_PATH = '${pageContext.request.contextPath}';
</script>

<script src="${pageContext.request.contextPath}/js/search.js"></script>

</body>
</html>