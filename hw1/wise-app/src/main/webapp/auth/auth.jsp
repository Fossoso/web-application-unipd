<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<html>
<head>
    <title>WISE - Login Success</title>
</head>

<body>

<table>
    <tr>
        <td>
            <h1>Login Successful</h1>
            <hr>
            <h2>
                <c:choose>
                    <c:when test="${not empty AppUser.firstName and not empty AppUser.lastName}">
                        Welcome, <c:out value="${AppUser.firstName}"/> <c:out value="${AppUser.lastName}"/>!
                    </c:when>

                    <c:when test="${not empty AppUser.firstName and empty AppUser.lastName}">
                        Welcome, <c:out value="${AppUser.firstName}"/>!
                    </c:when>

                    <c:otherwise>
                        Welcome!
                    </c:otherwise>
                </c:choose>
            </h2>

            <p>You are now logged into the WISE application.</p>

            <table>
                <tr>
                    <th colspan="2">Your Profile Information</th>
                </tr>
                <tr>
                    <td><b>Email:</b></td>
                    <td><c:out value="${AppUser.email}"/></td>
                </tr>
                <tr>
                    <td><b>Account Role:</b></td>
                    <td><c:out value="${AppUser.userRole.description}"/></td>
                </tr>
            </table>

            <h1>Take a look at our movies catalog!</h1>
            <a href="<c:url value="/auth/catalog"/>">
                <button type="button">Watch</button>
            </a>

            <br><br>
            <hr>
            <p>
                <a href="<c:url value="/logout"/>"><b>Logout</b></a>
            </p>
        </td>
    </tr>
</table>

</body>
</html>
