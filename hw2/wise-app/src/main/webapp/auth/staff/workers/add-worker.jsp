<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>Add New Worker</title>
    <meta name="description" content="Wise movie rental app - Add new worker">
    <link rel="stylesheet" href="<c:url value="/css/auth.css"/>">
    <link rel="stylesheet" href="<c:url value='/css/forms.css'/>">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">

    <%--<a href="<c:url value='/auth/staff/workers'/>"
       class="wise-btn wise-btn--ghost go-back">
        <i class="fa-solid fa-circle-arrow-left"></i><span>Back to Worker Management</span>
    </a>--%>
    <div class="wise-auth-form-wrap">
        <h2 class="wise-page-title">Add a New Worker</h2>
        <p class="wise-auth-form-deck">Fill out the form below to add a new actor or director to the database.</p>


        <%-- Display server-side error messages (e.g., from validation or DB unique constraint) --%>
        <c:if test="${not empty message}">

            <div class="wise-strength-label wise-auth-error-text" role="alert">
                <c:out value="${message.message}"/>
                <c:if test="${not empty message.errorDetails}">
                    <br/>Details: <c:out value="${message.errorDetails}"/>
                </c:if>
            </div>
        </c:if>

        <%-- Form to submit worker data --%>
        <form id="worker-add-form" class="wise-form" action="<c:url value='/auth/staff/workers/add-worker'/>" method="POST">

            <div class="wise-field">
                <label class="wise-field-label" for="name">
                First Name
                </label>
                <%--
                  Pattern matches the backend Regex: letters, spaces, hyphens, apostrophes.
                  Maxlength is set to 50 to match the DB schema.
                --%>
                <input class="wise-input" type="text" id="name" name="name"
                       placeholder="Jane"
                       required
                       maxlength="50"
                       pattern="^[\p{L}\s\-']{1,50}$"
                       title="Only letters, spaces, hyphens, and apostrophes are allowed."
                       value="<c:out value='${param.name}'/>"/>
            </div>

            <div class="wise-field">
                <label class="wise-field-label" for="surname">
                    Last Name
                </label>
                <input class="wise-input"
                       type="text" id="surname" name="surname"
                       placeholder="Doe"
                       required
                       maxlength="50"
                       pattern="^[\p{L}\s\-']{1,50}$"
                       title="Only letters, spaces, hyphens, and apostrophes are allowed."
                       value="<c:out value='${param.surname}'/>"/>
            </div>

            <div class="wise-field-row">
                <button type="submit" class="wise-btn wise-btn--primary wise-btn--lg wise-btn--block">Save Worker</button>

                <%-- Cancel button returning to the list --%>
                <a href="<c:url value='/auth/staff/workers'/>">
                    <button type="button" class="wise-btn wise-btn--ghost wise-btn--lg wise-btn--block">Cancel</button>
                </a>
            </div>

        </form>
    </div>
</main>

<c:import url="/jsp/include/toast.jsp"/>
<c:import url="/jsp/include/foot.jsp"/>
<script type="text/javascript" src='<c:url value="/js/toast.js"/>'></script>
<script src='<c:url value="/js/form-validation.js"/>'></script>
<script>
    // Initialize the form-validation of the class by passing the ID of the form
    document.addEventListener("DOMContentLoaded", () => {
        new WiseValidator('#worker-add-form');
    });
</script>

</body>
</html>