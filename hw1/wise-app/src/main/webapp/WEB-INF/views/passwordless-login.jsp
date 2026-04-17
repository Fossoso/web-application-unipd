<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>WISE - Passwordless Login</title>
</head>
<body>

<main>
    <h2>Login</h2>

    <form action="<c:url value="/login-help"/>" method="post">
        <div>
            <label for="email">Email:</label>
            <input type="email" id="email" name="email" required autocomplete="email"/>
        </div>
        <div>
            <button type="submit">Richiedi un link</button>
        </div>
        <p>
            <a href="<c:url value='/login'/>">Prefer to log in with a password? Click here.</a>
        </p>

    </form>

    <c:if test="${not empty message}">
        <p style="color:red;" userRole="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/><br/>
            Details: <c:out value="${message.errorDetails}"/>
        </p>
    </c:if>
</main>
<c:import url="include/foot.jsp"/>
</body>
</html>