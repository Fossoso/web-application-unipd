<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>Change User Role</title>
</head>
<body>

<main>
    <c:import url="/jsp/include/header.jsp"/>
    <h2>Change Role for User ID: <c:out value="${targetUserId}"/></h2>

    <c:if test="${not empty message}">
        <p role="alert" style="color: red;">
            <strong><c:out value="${message.message}"/></strong><br/>
            Code: <c:out value="${message.errorCode}"/><br/>
            Details: <c:out value="${message.errorDetails}"/>
        </p>
    </c:if>

    <form action="" method="post">
        <label for="newRoleId">Select New Role:</label>
        <select name="newRoleId" id="newRoleId" required>
            <option value="" disabled selected>-- Select a Role --</option>
            <option value="0">User</option>
            <option value="1">Staff</option>
            <option value="2">Admin</option>
        </select>

        <br><br>

        <button type="submit">Update Role</button>
        <a href="<c:url value="/auth/staff/profiles"/>">
            <button type="button">Cancel</button>
        </a>
    </form>
</main>
<c:import url="/jsp/include/foot.jsp"/>
</body>
</html>