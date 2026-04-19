<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Add New Worker</title>
</head>
<body>

<main>
    <%-- Import the standard header for the application --%>

    <c:import url="../../../include/header.jsp"/>

    <h2>Add a New Worker</h2>
    <p>Fill out the form below to add a new actor or director to the database.</p>

    <%-- Display server-side error messages (e.g., from validation or DB unique constraint) --%>
    <c:if test="${not empty message}">
        <div role="alert" style="color: red; border: 1px solid red; padding: 10px; margin-bottom: 15px;">
            <strong>Error: <c:out value="${message.message}"/></strong>
            <c:if test="${not empty message.errorDetails}">
                <br/>Details: <c:out value="${message.errorDetails}"/>
            </c:if>
        </div>
    </c:if>

    <%-- Form to submit worker data --%>
    <form action="<c:url value='/auth/staff/workers/add-worker'/>" method="POST">

        <div style="margin-bottom: 10px;">
            <label for="name">First Name:</label><br/>
            <%--
              Pattern matches the backend Regex: letters, spaces, hyphens, apostrophes.
              Maxlength is set to 50 to match the DB schema.
            --%>
            <input type="text" id="name" name="name" required
                   maxlength="50"
                   pattern="^[\p{L}\s\-']{1,50}$"
                   title="Only letters, spaces, hyphens, and apostrophes are allowed."
                   value="<c:out value='${param.name}'/>"/>
        </div>

        <div style="margin-bottom: 15px;">
            <label for="surname">Last Name:</label><br/>
            <input type="text" id="surname" name="surname" required
                   maxlength="50"
                   pattern="^[\p{L}\s\-']{1,50}$"
                   title="Only letters, spaces, hyphens, and apostrophes are allowed."
                   value="<c:out value='${param.surname}'/>"/>
        </div>

        <div style="display: flex; gap: 10px;">
            <button type="submit">Save Worker</button>

            <%-- Cancel button returning to the list --%>
            <a href="<c:url value='/auth/staff/workers'/>">
                <button type="button">Cancel</button>
            </a>
        </div>

    </form>

</main>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>