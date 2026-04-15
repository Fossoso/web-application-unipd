<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="include/head.jsp"/>
    <title>WISE - Payment</title>
</head>
<body>

<main>
    <c:import url="include/header.jsp"/>
    <h1>Payment</h1>
    <hr/>

    <c:if test="${not empty message}">
        <p  role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/>
        </p>
    </c:if>

    <c:if test="${not empty movieDetails}">
        <c:set var="movie" value="${movieDetails.movie}"/>
        <p>Movie: <c:out value="${movie.title}"/></p>
        <p>Total: <c:out value="${total}"/>€</p>

        <form action="<c:url value="/auth/payment"/>" method="post">
            <input type="hidden" name="movieId" value="${movie.id}"/>
            <input type="hidden" name="total" value="${total}"/>
            <input type="hidden" name="days" value="${days}"/>
            <button type="submit">Confirm Payment</button>
        </form>
    </c:if>
</main>

</body>
</html>