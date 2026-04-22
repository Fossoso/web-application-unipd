<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Edit Worker</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>

    <h2>Edit Worker: <c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></h2>
    <p>Modify the details of the worker below.</p>

    <c:if test="${not empty message}">
        <div role="alert" style="color: red; border: 1px solid red; padding: 10px; margin-bottom: 15px;">
            <strong>Error: <c:out value="${message.message}"/></strong>
            <c:if test="${not empty message.errorDetails}">
                <br/>Details: <c:out value="${message.errorDetails}"/>
            </c:if>
        </div>
    </c:if>

    <%-- The form points back to the servlet to execute the POST update --%>
    <form action="<c:url value='/auth/staff/workers/edit-worker'/>" method="POST">

        <%-- Hidden input to maintain the worker ID across requests --%>
        <input type="hidden" name="id" value="<c:out value='${worker.id}'/>"/>

        <div style="margin-bottom: 10px;">
            <label for="name">First Name:</label><br/>
            <input type="text" id="name" name="name" required
                   maxlength="50"
                   pattern="^[\p{L}\s\-']{1,50}$"
                   title="Only letters, spaces, hyphens, and apostrophes are allowed."
                   value="<c:out value='${not empty param.name ? param.name : worker.name}'/>"/>
        </div>

        <div style="margin-bottom: 15px;">
            <label for="surname">Last Name:</label><br/>
            <input type="text" id="surname" name="surname" required
                   maxlength="50"
                   pattern="^[\p{L}\s\-']{1,50}$"
                   title="Only letters, spaces, hyphens, and apostrophes are allowed."
                   value="<c:out value='${not empty param.surname ? param.surname : worker.surname}'/>"/>
        </div>

        <div style="display: flex; gap: 10px;">
            <button type="submit">Update Worker</button>

            <a href="<c:url value='/auth/staff/workers'/>">
                <button type="button">Cancel</button>
            </a>
        </div>

    </form>

</main>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>