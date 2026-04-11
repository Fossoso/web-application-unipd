<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="include/head.jsp"/>
    <title>Profiles</title>
</head>
<body>

<c:import url="include/header.jsp"/>

<header id="search-header">
    <h1>Registered Users</h1>
    <input type="text" id="searchInput" placeholder="Search Users by ..." autocomplete="off" autofocus>
</header>

<%--<main id="resultsContainer">--%>
<%--    <p>Loading catalog...</p>--%>
<%--</main>--%>

<main>

<%--    <h2>Registered Users</h2>--%>

    <c:if test="${not empty message}">
        <p role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/><br/>
            Details: <c:out value="${message.errorDetails}"/>
        </p>
    </c:if>

    <div id="resultsContainer">

    </div>

    <%--    <c:choose>--%>
    <%--        <c:when test="${empty users}">--%>
    <%--            <p>No users registered yet.</p>--%>
    <%--        </c:when>--%>
    <%--        <c:otherwise>--%>
    <%--            <table border="1">--%>
    <%--                <thead>--%>
    <%--                <tr>--%>
    <%--                    <th>ID</th>--%>
    <%--                    <th>Email</th>--%>
    <%--                    <th>First Name</th>--%>
    <%--                    <th>Last Name</th>--%>
    <%--                    <th>Role</th>--%>
    <%--                    <th>Created</th>--%>
    <%--                    <th>Last Update</th>--%>
    <%--                    <th>Active</th>--%>
    <%--                </tr>--%>
    <%--                </thead>--%>
    <%--                <tbody>--%>
    <%--                <c:forEach var="user" items="${users}">--%>
    <%--                    <tr>--%>
    <%--                        <td><c:out value="${user.id}"/></td>--%>
    <%--                        <td><c:out value="${user.email}"/></td>--%>
    <%--                        <td><c:out value="${user.firstName}"/></td>--%>
    <%--                        <td><c:out value="${user.lastName}"/></td>--%>
    <%--                        <td><c:out value="${user.userRole.description}"/></td>--%>
    <%--                        <td><c:out value="${user.created}"/></td>--%>
    <%--                        <td><c:out value="${user.lastUpdate}"/></td>--%>
    <%--                        <td><c:out value="${user.active}"/></td>--%>
    <%--                        <td>--%>
    <%--                            <a href="<c:url value="/auth/profile/${user.id}"/>">--%>
    <%--                                <button type="button">View Profile</button>--%>
    <%--                            </a>--%>
    <%--                            <c:if test="${sessionScope.AppUser.userRole.id == 2}">--%>
    <%--                                <a href="<c:url value="/auth/profile/change-role/${user.id}"/>">--%>
    <%--                                    <button type="button">Set Role</button>--%>
    <%--                                </a>--%>
    <%--                            </c:if>--%>

    <%--                        </td>--%>
    <%--                    </tr>--%>
    <%--                </c:forEach>--%>
    <%--                </tbody>--%>
    <%--            </table>--%>
    <%--        </c:otherwise>--%>
    <%--    </c:choose>--%>

</main>

<script>
    const CONTEXT_PATH = '${pageContext.request.contextPath}';
    const LOGGED_USER_ROLE_ID = ${not empty sessionScope.AppUser ? sessionScope.AppUser.userRole.id : 'undefined'};
</script>

<script src="${pageContext.request.contextPath}/js/search_users_ajax.js"></script>
</body>
</html>