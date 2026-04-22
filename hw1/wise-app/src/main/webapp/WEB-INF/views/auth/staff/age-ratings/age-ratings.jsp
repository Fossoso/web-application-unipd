<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Manage Age Ratings</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>
    <h2>Manage Age Ratings</h2>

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
        <a href="<c:url value='/auth/staff/age-ratings/add-age-rating'/>">
            Add New Age Rating
        </a>
    </div>

    <c:choose>
        <c:when test="${empty ratings}">
            <p>No age ratings found.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Name</th>
                    <th>Description</th>
                    <th>Actions</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="rating" items="${ratings}">
                    <tr>
                        <td><c:out value="${rating.id}"/></td>
                        <td><strong><c:out value="${rating.name}"/></strong></td>
                        <td><c:out value="${rating.description}"/></td>
                        <td>
                            <div style="display: flex; gap: 15px;">
                                    <%-- Action: Edit --%>
                                <a href="<c:url value='/auth/staff/age-ratings/edit-age-rating'><c:param name='id' value='${rating.id}'/></c:url>">
                                    Edit
                                </a>

                                    <%-- Action: Delete --%>
                                <a href="<c:url value='/auth/staff/age-ratings/delete-age-rating'><c:param name='id' value='${rating.id}'/></c:url>">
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