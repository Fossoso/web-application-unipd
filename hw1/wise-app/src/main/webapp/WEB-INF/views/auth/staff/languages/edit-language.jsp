<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Edit Language</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>
    <h2>Edit Language: <c:out value="${language.name}"/></h2>

    <c:if test="${message.error}">
        <div role="alert" style="color: red; border: 1px solid red; padding: 10px; margin-bottom: 15px;">
            <strong>Error: <c:out value="${message.message}"/></strong>
            <c:if test="${not empty message.errorDetails}">
                <br/>Details: <c:out value="${message.errorDetails}"/>
            </c:if>
        </div>
    </c:if>

    <form action="<c:url value='/auth/staff/languages/edit-language'/>" method="post">
        <input type="hidden" name="id" value="<c:out value='${language.id}'/>"/>

        <div style="margin-bottom: 10px;">
            <label for="name">Name:</label><br/>
            <input type="text" id="name" name="name" required
                   maxlength="50"
                   value="<c:out value='${not empty param.name ? param.name : language.name}'/>"/>
        </div>
        <div style="display: flex; gap: 10px;">
            <button type="submit">Update</button>
            <a href="<c:url value='/auth/staff/languages'/>">
                Cancel
            </a>
        </div>
    </form>
</main>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>