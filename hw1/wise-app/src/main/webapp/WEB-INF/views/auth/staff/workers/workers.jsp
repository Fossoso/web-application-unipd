<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Manage Workers</title>
</head>
<body>

<main>
    <%-- Import the standard header for the application --%>
    <c:import url="../../../include/header.jsp"/>

    <h2>Manage Workers</h2>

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

    <%-- Navigation to create a new worker entry --%>
    <div style="margin: 10px 0;">
        <a href="<c:url value='/auth/staff/workers/add-worker'/>">
            Add New Worker
        </a>
    </div>

    <c:choose>
        <%-- Check if the workers list retrieved by the servlet is empty --%>
        <c:when test="${empty workers}">
            <p>No workers found.</p>
        </c:when>
        <c:otherwise>
            <%-- Table displaying worker details based on the database schema --%>
            <table border="1">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>First Name</th>
                    <th>Last Name</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="worker" items="${workers}">
                    <tr>
                        <td><c:out value="${worker.id}"/></td>
                        <td><c:out value="${worker.name}"/></td>
                        <td><strong><c:out value="${worker.surname}"/></strong></td>
                        <td>
                            <div style="display: flex; gap: 15px;">
                                    <%-- Action: Edit --%>
                                <a href="<c:url value='/auth/staff/workers/edit-worker'><c:param name='id' value='${worker.id}'/></c:url>">
                                    Edit
                                </a>

                                    <%-- Action: Delete --%>
                                <a href="<c:url value='/auth/staff/workers/delete-worker'><c:param name='id' value='${worker.id}'/></c:url>">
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