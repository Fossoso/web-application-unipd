<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Profiles</title>
</head>
<body>

<main>
    <h2>Registered Users</h2>

    <c:if test="${not empty message}">
        <p role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/><br/>
            Details: <c:out value="${message.errorDetails}"/>
        </p>
    </c:if>

    <c:choose>
        <c:when test="${empty users}">
            <p>No users registered yet.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Email</th>
                    <th>First Name</th>
                    <th>Last Name</th>
                    <th>Role</th>
                    <th>Created</th>
                    <th>Last Update</th>
                    <th>Active</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="user" items="${users}">
                    <tr>
                        <td><c:out value="${user.id}"/></td>
                        <td><c:out value="${user.email}"/></td>
                        <td><c:out value="${user.firstName}"/></td>
                        <td><c:out value="${user.lastName}"/></td>
                        <td><c:out value="${user.userRole.description}"/></td>
                        <td><c:out value="${user.created}"/></td>
                        <td><c:out value="${user.lastUpdate}"/></td>
                        <td><c:out value="${user.active}"/></td>
                        <td>
                            <a href="<c:url value="/auth/profile/${user.id}"/>">
                                <button type="button">View Profile</button>
                            </a>
                            <c:if test="${sessionScope.AppUser.userRole.id == 2}">
                                <a href="<c:url value="/auth/profile/change-role/${user.id}"/>">
                                    <button type="button">Set Role</button>
                                </a>
                            </c:if>

                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

</main>

</body>
</html>