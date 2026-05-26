<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Manage Categories</title>
    <meta name="description" content="Wise movie rental app - Category management page">
    <link rel="stylesheet" href="<c:url value='/css/table.css'/>"/>
    <link rel="stylesheet" href="<c:url value='/css/movie-dashboard.css'/>"/>
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">
    <a href="<c:url value='/auth/staff/dashboard'/>" class="wise-btn wise-btn--ghost go-back">
        <i class="fa-solid fa-circle-arrow-left"></i><span>Back to the Dashboard</span>
    </a>

    <h2 class="wise-page-title">Manage Categories</h2>

    <c:if test="${not empty message}">
        <div class="wise-status-msg ${message.error ? 'wise-status-msg--error' : 'wise-status-msg--success'}">
            <i class="fa-solid ${message.error ? 'fa-circle-exclamation' : 'fa-check'}"></i>
            <span>
                <c:out value="${message.message}"/>
                <c:if test="${not empty message.errorDetails}">
                    — <c:out value="${message.errorDetails}"/>
                </c:if>
            </span>
        </div>
    </c:if>

    <div class="main-actions">
        <a href="<c:url value='/auth/staff/categories/add-category'/>" class="wise-btn wise-btn--primary">
            Add New Category <i class="fa-solid fa-circle-plus"></i>
        </a>
    </div>

    <c:choose>
        <c:when test="${empty categories}">
            <div class="wise-no-entity">No categories found.</div>
        </c:when>
        <c:otherwise>
            <div class="wise-table-container w-full">
                <table class="wise-table min-w-full wise-table--mini-lower-spacing">
                    <thead class="wise-table__head">
                    <tr class="wise-table__row">
                        <th>ID</th>
                        <th>Name</th>
                        <th>Description</th>
                        <th>Status</th>
                        <th>Actions</th>
                    </tr>
                    </thead>
                    <tbody class="wise-table__body">
                    <c:forEach var="category" items="${categories}">
                        <tr class="wise-table__row">
                            <td class="wise-table__entity-id wise-table__entity-main"><c:out value="${category.id}"/></td>
                            <td><c:out value="${category.name}"/></td>
                            <td>
                                    <span class="wise-table__entity-desc">
                                        <c:out value="${category.description}"/>
                                    </span>
                            </td>
                            <td>
                                    <span class="wise-table__entity-status ${category.active ? 'wise-table__entity-status--active' : 'wise-table__entity-status--inactive'}">
                                        <c:out value="${category.active ? 'Active' : 'Inactive'}"/>
                                    </span>
                            </td>
                            <td>
                                <div class="wise-table__action-container">
                                    <a href="<c:url value='/auth/staff/categories/edit-category'><c:param name='id' value='${category.id}'/></c:url>"
                                       class="wise-table__action-btn wise-table__action-btn--normal" title="Edit">
                                        <i class="fa-solid fa-pen"></i>
                                    </a>
                                    <a href="<c:url value='/auth/staff/categories/toggle-category'><c:param name='id' value='${category.id}'/></c:url>"
                                       class="wise-table__action-btn ${category.active ? 'wise-table__action-btn--private' : 'wise-table__action-btn--public'}"
                                       title="${category.active ? 'Disable' : 'Enable'}">
                                        <i class="fa-solid ${category.active ? 'fa-eye-slash' : 'fa-eye'}"></i>
                                    </a>
                                </div>
                            </td>
                        </tr>
                    </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<c:import url="/jsp/include/foot.jsp"/>
</body>
</html>