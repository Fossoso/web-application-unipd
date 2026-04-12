<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
  <c:import url="include/head.jsp"/>
  <title>Edit Age Rating</title>
</head>
<body>

<main>
  <c:import url="include/header.jsp"/>
  <h2>Edit Age Rating</h2>

  <c:if test="${message.error}">
    <div role="alert" style="color: red; border: 1px solid red; padding: 10px; margin-bottom: 15px;">
      <strong>Error: <c:out value="${message.message}"/></strong>
      <c:if test="${not empty message.errorDetails}">
        <br/>Details: <c:out value="${message.errorDetails}"/>
      </c:if>
    </div>
  </c:if>

  <form action="<c:url value='/auth/staff/age-ratings/edit-age-rating'/>" method="post">

    <%-- Hidden input to maintain the worker ID across requests --%>
    <input type="hidden" name="id" value="<c:out value='${ageRating.id}'/>"/>

    <div style="margin-bottom: 10px;">
      <label for="name">Name:</label><br/>
      <input type="text" id="name" name="name" required
             maxlength="50"
             value="<c:out value='${ageRating.name}'/>"/>
    </div>
    <div style="margin-bottom: 10px;">
      <label for="description">Description:</label>
      <textarea id="description" name="description" required rows="4" cols="50"><c:out value='${ageRating.description}'/></textarea>
    </div>
    <div style="margin-bottom: 10px;">
      <input type="checkbox" id="isRestricted" name="isRestricted" value="true" ${ageRating.restricted ? 'checked' : ''}>
      <label for="isRestricted">Is a warning required before viewing?</label>
    </div>
    <div style="display: flex; gap: 10px;">
      <button type="submit">Update</button>
      <a href="<c:url value='/auth/staff/age-ratings'/>">
        Cancel
      </a>
    </div>
  </form>
</main>

</body>
</html>