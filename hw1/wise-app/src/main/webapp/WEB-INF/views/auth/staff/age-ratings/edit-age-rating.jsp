<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Edit Age Rating</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>
    <h2>Edit Age Rating: <c:out value="${ageRating.name}"/></h2>

    <c:if test="${message.error}">
        <div role="alert" style="color: red; border: 1px solid red; padding: 10px; margin-bottom: 15px;">
            <strong>Error: <c:out value="${message.message}"/></strong>
            <c:if test="${not empty message.errorDetails}">
                <br/>Details: <c:out value="${message.errorDetails}"/>
            </c:if>
        </div>
    </c:if>

    <form action="<c:url value='/auth/staff/age-ratings/edit-age-rating'/>" method="post">

        <input type="hidden" name="id" value="<c:out value='${ageRating.id}'/>"/>

        <div style="margin-bottom: 10px;">
            <label for="name">Name:</label><br/>
            <input type="text" id="name" name="name" required
                   maxlength="50"
                   value="<c:out value='${not empty param.name ? param.name : ageRating.name}'/>"/>
        </div>
        <div style="margin-bottom: 10px;">
            <label for="description">Description:</label>
            <textarea id="description" name="description" required rows="4" cols="50"><c:out
                    value='${not empty param.description ? param.description : ageRating.description}'/></textarea>
        </div>
        <div style="margin-bottom: 10px;">
            <label for="age">Age (between 0 and 18):</label>
            <input type="number" id="age" name="age" required min="0" max="18"
                   value="<c:out value='${not empty param.age ? param.age : ageRating.age}'/>">
        </div>
        <div style="display: flex; gap: 10px;">
            <button type="submit">Update</button>
            <a href="<c:url value='/auth/staff/age-ratings'/>">
                Cancel
            </a>
        </div>
    </form>
</main>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>