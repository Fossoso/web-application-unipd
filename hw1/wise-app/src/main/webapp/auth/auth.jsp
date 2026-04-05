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
            <h2>Welcome, ${sessionScope.AppUser.firstName} ${sessionScope.AppUser.lastName}!</h2>

            <p>You are now logged into the WISE application.</p>

            <table>
                <tr>
                    <th colspan="2">Your Profile Information</th>
                </tr>
                <tr>
                    <td><b>Email:</b></td>
                    <td>${sessionScope.AppUser.email}</td>
                </tr>
                <tr>
                    <td><b>Account Role:</b></td>
                    <td>${sessionScope.AppUser.userRole.id}</td>
                    <td>${sessionScope.AppUser.userRole.description}</td>
                </tr>
            </table>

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
