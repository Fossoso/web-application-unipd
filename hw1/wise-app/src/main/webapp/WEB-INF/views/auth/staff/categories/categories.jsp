<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Manage Categories</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>
    <h2>Manage Categories</h2>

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
        <a href="<c:url value='/auth/staff/categories/add-category'/>">
            Add New Category
        </a>
    </div>

    <c:choose>
        <c:when test="${empty categories || message.error}">
            <p>No categories found.</p>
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
                <c:forEach var="category" items="${categories}">
                    <tr ${!category.active ? 'style="background-color: #D4D3D3;"' : ''}>
                        <td><c:out value="${category.id}"/></td>
                        <td><strong><c:out value="${category.name}"/></strong></td>
                        <td><c:out value="${category.description}"/></td>
                        <td>
                            <div style="display: flex; gap: 15px;">
                                    <%-- Action: Edit --%>
                                <a href="<c:url value='/auth/staff/categories/edit-category'><c:param name='id' value='${category.id}'/></c:url>">
                                    Edit
                                </a>

                                    <%-- Action: Enable/Disable --%>
                                <a href="<c:url value='/auth/staff/categories/toggle-category'><c:param name='id' value='${category.id}'/></c:url>">
                                    <c:choose>
                                        <c:when test="${category.active}">Disable</c:when>
                                        <c:otherwise>Enable</c:otherwise>
                                    </c:choose>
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