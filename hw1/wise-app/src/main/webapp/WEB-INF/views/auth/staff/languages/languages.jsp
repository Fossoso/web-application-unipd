<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Manage Languages</title>
</head>
<body>

<main>
    <%-- Import the standard header for the application --%>
    <c:import url="../../../include/header.jsp"/>

    <h2>Manage Languages</h2>

    <c:if test="${not empty message}">
        <c:choose>
            <c:when test="${message.error}">
                <p role="alert" style="color: red; border: 1px solid red; padding: 10px;">
                    <strong><c:out value="${message.message}"/></strong><br/>
                    <c:if test="${not empty message.errorDetails}">
                        <small>Details: <c:out value="${message.errorDetails}"/></small>
                    </c:if>
                </p>
            </c:when>
            <c:otherwise>
                <p role="alert" style="color: green; border: 1px solid green; padding: 10px;">
                    <strong><c:out value="${message.message}"/></strong>
                </p>
            </c:otherwise>
        </c:choose>
    </c:if>

    <div style="margin: 10px 0;">
        <a href="<c:url value='/auth/staff/languages/add-language'/>">
            Add New Language
        </a>
    </div>

    <c:choose>
        <c:when test="${empty languages}">
            <p>No languages found.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="language" items="${languages}">
                    <tr>
                        <td><c:out value="${language.id}"/></td>
                        <td><strong><c:out value="${language.name}"/></strong></td>
                        <td>
                            <div style="display: flex; gap: 15px;">
                                    <%-- Action: Edit --%>
                                <a href="<c:url value='/auth/staff/languages/edit-language'><c:param name='id' value='${language.id}'/></c:url>">
                                    Edit
                                </a>

                                    <%-- Action: Delete --%>
                                <a href="<c:url value='/auth/staff/languages/delete-language'><c:param name='id' value='${language.id}'/></c:url>">
                                    Delete
                                </a>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>
</main>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>