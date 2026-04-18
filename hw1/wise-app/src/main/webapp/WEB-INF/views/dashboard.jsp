<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="include/head.jsp"/>
    <title>WISE - Dashboard</title>
    <meta name="description" content="Wise movie rental app - Dashboard">
</head>
<body>

<main>
    <c:import url="include/header.jsp"/>
    <h2>Dashboard</h2>
    <hr>
    <h2>User</h2>
    <a href='<c:url value="/auth/staff/profiles"/>'>Profiles</a>
    <hr>
    <h2>Rentals</h2>
    <a href='<c:url value="/auth/staff/rentals"/>'>Rentals</a>
    <hr>
    <h2>Movie</h2>
    <div style="display: flex; gap: 30px;">
        <a href='<c:url value="/auth/staff/categories"/>'>Categories</a>
        <a href='<c:url value="/auth/staff/workers"/>'>Workers</a>
        <a href='<c:url value="/auth/staff/age-ratings"/>'>Age Ratings</a>
        <a href='<c:url value="/auth/staff/languages"/>'>Languages</a>
        <a href='<c:url value="/auth/staff/genres"/>'>Genres</a>
        <a href='<c:url value="/auth/staff/movies"/>'>Movies</a>
    </div>
    <c:if test="${AppUser.userRole.id == 2}">
        <hr>
        <h2>Admin Tools</h2>
        <a href='<c:url value="/auth/staff/stats"/>'>Application Statistics</a>
    </c:if>
</main>
<c:import url="include/foot.jsp"/>
</body>
</html>
