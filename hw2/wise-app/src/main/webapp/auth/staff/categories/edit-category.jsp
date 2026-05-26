<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Edit Category</title>
    <meta name="description" content="Wise movie rental app - Edit category">
    <link rel="stylesheet" href="<c:url value='/css/forms.css'/>">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">

    <div class="wise-form-wrap">
        <h2 class="wise-form-title">Edit Category</h2>
        <p class="wise-form-deck">Fill out the form below to edit <c:out value="${category.name}"/>.</p>

        <c:if test="${message.error}">
            <div class="wise-strength-label wise-error-text" role="alert">
                <c:out value="${message.message}"/>
                <c:if test="${not empty message.errorDetails}">
                    <br/>Details: <c:out value="${message.errorDetails}"/>
                </c:if>
            </div>
        </c:if>

        <form id="category-edit-form" class="wise-form" action="<c:url value='/auth/staff/categories/edit-category'/>" method="POST">

            <input class="wise-input" type="hidden" name="id" value="<c:out value='${category.id}'/>"/>

            <div class="wise-field">
                <label class="wise-field-label" for="name">
                    <span>Name</span>
                </label>
                <input class="wise-input" type="text" id="name" name="name"
                       required
                       maxlength="100"
                       value="<c:out value='${not empty param.name ? param.name : category.name}'/>"/>
                <span class="wise-strength-label wise-error-text hidden" data-error-for="name"></span>
            </div>

            <div class="wise-field">
                <label class="wise-field-label" for="description">
                    <span>Description</span>
                </label>
                <textarea class="wise-input" id="description" name="description" required><c:out value='${not empty param.description ? param.description : category.description}'/></textarea>
                <span class="wise-strength-label wise-error-text hidden" data-error-for="description"></span>
            </div>

            <div class="wise-field-row">
                <button type="submit" class="wise-btn wise-btn--primary wise-btn--lg wise-btn--block">Update Category</button>
                <a href="<c:url value='/auth/staff/categories'/>">
                    <button type="button" class="wise-btn wise-btn--ghost wise-btn--lg wise-btn--block">Cancel</button>
                </a>
            </div>

        </form>
    </div>
</main>

<c:import url="/jsp/include/foot.jsp"/>
<script src='<c:url value="/js/form-validation.js"/>'></script>
<script>
    document.addEventListener("DOMContentLoaded", () => {
        new WiseValidator('#category-edit-form');
    });
</script>
</body>
</html>