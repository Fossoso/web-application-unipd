<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Edit Worker</title>
    <meta />
    <link rel="stylesheet" href="<c:url value="/css/auth.css"/>">
    <link rel="stylesheet" href="<c:url value='/css/forms.css'/>">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">

    <div class="wise-auth-form-wrap">

        <h2 class="wise-page-title"><c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></h2>
        <p class="wise-auth-form-deck">Modify the details of the worker below.</p>

        <c:if test="${not empty message}">
            <div class="wise-strength-label wise-auth-error-text" role="alert">
                <c:out value="${message.message}"/>
                <c:if test="${not empty message.errorDetails}">
                    <br/>Details: <c:out value="${message.errorDetails}"/>
                </c:if>
            </div>
        </c:if>

        <%-- The form points back to the servlet to execute the POST update --%>
        <form id="worker-edit-form" class="wise-form" action="<c:url value='/auth/staff/workers/edit-worker'/>" method="POST">

            <%-- Hidden input to maintain the worker ID across requests --%>
            <input type="hidden" name="id" value="<c:out value='${worker.id}'/>"/>

            <div class="wise-field">
                <label class="wise-field-label" for="name">
                    First Name
                </label>
                <input class="wise-input" type="text" id="name" name="name"
                       required
                       maxlength="50"
                       pattern="^[\p{L}\s\-']{1,50}$"
                       title="Only letters, spaces, hyphens, and apostrophes are allowed."
                       value="<c:out value='${not empty param.name ? param.name : worker.name}'/>"/>
            </div>

            <div class="wise-field">
                <label class="wise-field-label" for="surname">
                    Last Name
                </label>
                <input class="wise-input" type="text" id="surname" name="surname"
                       required
                       maxlength="50"
                       pattern="^[\p{L}\s\-']{1,50}$"
                       title="Only letters, spaces, hyphens, and apostrophes are allowed."
                       value="<c:out value='${not empty param.surname ? param.surname : worker.surname}'/>"/>
            </div>

            <div class="wise-field-row">
                <button type="submit" class="wise-btn wise-btn--primary wise-btn--lg wise-btn--block">Update Worker</button>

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
        new WiseValidator('#worker-edit-form');
    });
</script>

</body>
</html>