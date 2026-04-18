<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en" style="margin: 0; padding: 0; height: 100%;">
<head>
    <c:import url="include/head.jsp"/>
    <title>Movie Rent Home</title>
    <meta name="description" content="Home page of the Wise movie rental app">
</head>
<body style="margin: 0; padding: 0; display: flex; flex-direction: column; min-height: 100vh; height: 100%;">
<header style="display: flex; justify-content: space-around; align-items: center; padding: 8px;">
    <img src='<c:url value="/assets/logo.svg"/>' width="150" alt="logo Wise app"/>
    <a href='<c:url value="/login"/>'
       style="text-decoration: none; color: #fff; background-color: #B28521; padding: 10px 20px; border-radius: 10px;">Login</a>
</header>
<main style="flex: 1 0 auto;">
    <div style="display: flex; flex-direction: column; align-items: center; margin: 50px 0;">
        <h1 style="margin: 0;">Movie Rental Platform</h1>
        <p>Want to rent movies? Sign up with a valid email address.</p>
        <a href='<c:url value="/register"/>'
           style="text-decoration: none; color: #fff; background-color: #B28521; padding: 10px 20px; border-radius: 10px;">Register</a>
    </div>
    <div>
        <h2 style="margin: 8px;">Trending movies</h2>
        <ul style="list-style-type: none; padding-inline-start: 0; display: flex; gap: 30px; overflow-x: scroll; scroll-behavior: smooth; text-align: center; padding: 8px;">
            <c:forEach var="movie" items="${movies}">
                <li style="width: 150px; display: flex; flex-direction: column; align-items: center; gap: 8px;">
                    <img src='<c:url value="/uploads/${movie.posterPic}"/>' width="150" height="225"
                         alt="Poster of ${movie.title}" style="border-radius: 24px; object-fit: cover;">
                    <span style="word-wrap: break-word; line-height: 1.2;"><c:out value="${movie.title}"/></span>
                </li>
            </c:forEach>
        </ul>
    </div>
</main>
<c:import url="include/footer.jsp"/>
<c:import url="include/foot.jsp"/>
</body>
</html>
