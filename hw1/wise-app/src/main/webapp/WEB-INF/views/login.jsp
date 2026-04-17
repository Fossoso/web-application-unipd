<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>WISE - Login</title>
</head>
<body>

<main>
    <h2>Login</h2>

    <form action="<c:url value="/login"/>" method="post">
        <div>
            <label for="email">Email:</label>
            <input type="email" id="email" name="email" required autocomplete="email" />
        </div>
        <div>
            <label for="password">Password:</label>
            <input type="password" id="password" name="password" required autocomplete="current-password" />
        </div>
        <div>
            <button type="submit">Login</button>
        </div>
        <p>
            <a href="<c:url value='/login-help'/>">Forgot your password?</a>
        </p>
        <p>
            <a href="<c:url value='/register'/>">Don't have an account? Register here.</a>
        </p>

    </form>
    
    
    

    <c:if test="${not empty param.error}">
        <p style="color:red;" userRole="alert">Wrong credentials</p>
    </c:if>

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