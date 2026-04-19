<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>WISE - Register</title>
</head>
<body>

<main>
    <h2>Register</h2>

    <form action="<c:url value="/register"/>" method="post">
        <div>
            <label for="firstName">First Name (Optional):</label>
            <input type="text" id="firstName" name="firstName" autocomplete="given-name"/>
        </div>
        <div>
            <label for="lastName">Last Name (Optional):</label>
            <input type="text" id="lastName" name="lastName" autocomplete="family-name"/>
        </div>
        <div>
            <label for="email">Email:</label>
            <input type="email" id="email" name="email" required autocomplete="email"/>
        </div>
        <div>
            <label for="password">Password:</label>
            <input type="password" id="password" name="password" required autocomplete="new-password"/>
        </div>
        <div>
            <label for="confirmPassword">Confirm Password:</label>
            <input type="password" id="confirmPassword" name="confirmPassword" required autocomplete="new-password"/>
        </div>
        <div>
            <button type="submit">Register</button>
        </div>
    </form>

    <c:if test="${not empty param.error}">
        <p userRole="alert">Wrong credential</p>
    </c:if>

    <c:if test="${not empty message}">
        <p userRole="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/><br/>
            Details: <c:out value="${message.errorDetails}"/>
        </p>
    </c:if>

    <p>Already have an account? <a href="<c:url value="/login"/>">Login</a></p>

</main>
<c:import url="include/foot.jsp"/>
</body>
</html>