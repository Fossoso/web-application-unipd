<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="include/head.jsp"/>
    <title>WISE - Register</title>
</head>
<body>
<header style="display: flex; justify-content: space-around; align-items: center; padding: 8px;">
    <img src='<c:url value="/assets/logo.svg"/>' width="150" alt="logo Wise app"/>
</header>

<main style="display: flex; flex-direction: column; align-items: center; padding: 2rem 1rem;">
    <h2>Register</h2>

    <form action="<c:url value="/register"/>" method="post" style="display: flex;
              flex-direction: column;
              gap: 1rem;
              width: 100%;
              max-width: 400px;
          ">
        <div style="display: flex; flex-direction: column; gap: 0.25rem;">
            <label for="firstName">First Name (Optional):</label>
            <input type="text" id="firstName" name="firstName" autocomplete="given-name"
                   style="padding: 0.6rem 0.8rem; border: 1px solid #ccc; border-radius: 6px; font-size: 1rem;"/>
        </div>
        <div style="display: flex; flex-direction: column; gap: 0.25rem;">
            <label for="lastName">Last Name (Optional):</label>
            <input type="text" id="lastName" name="lastName" autocomplete="family-name"
                   style="padding: 0.6rem 0.8rem; border: 1px solid #ccc; border-radius: 6px; font-size: 1rem;"/>
        </div>

        <div style="display: flex; flex-direction: column; gap: 0.25rem;">
            <label for="email">Email:</label>
            <input type="email" id="email" name="email" required autocomplete="email"
                   style="padding: 0.6rem 0.8rem; border: 1px solid #ccc; border-radius: 6px; font-size: 1rem;"/>
        </div>
        <div style="display: flex; flex-direction: column; gap: 0.25rem;">
            <label for="password">Password:</label>
            <input type="password" id="password" name="password" required autocomplete="new-password"
                   style="padding: 0.6rem 0.8rem; border: 1px solid #ccc; border-radius: 6px; font-size: 1rem;"/>
        </div>
        <div style="display: flex; flex-direction: column; gap: 0.25rem;">
            <label for="confirmPassword">Confirm Password:</label>
            <input type="password" id="confirmPassword" name="confirmPassword" required autocomplete="new-password"
                   style="padding: 0.6rem 0.8rem; border: 1px solid #ccc; border-radius: 6px; font-size: 1rem;"/>
        </div>

        <button type="submit" style="
                padding: 0.75rem;
                background-color: #B28521;
                color: white;
                border: none;
                border-radius: 6px;
                font-size: 1rem;
                cursor: pointer;
                margin-top: 0.5rem;
                align-self: center;
            ">Register</button>

    </form>

    <c:if test="${not empty message}">
        <p role="alert">
            <c:out value="${message.message}"/>
        </p>
    </c:if>

    <p style="margin-top: 1.5rem; font-size: 0.9rem; color: #555;">
        Already have an account? <a href="<c:url value="/login"/>">Login</a>
    </p>

</main>
<c:import url="include/footer.jsp"/>
<c:import url="include/foot.jsp"/>
</body>
</html>