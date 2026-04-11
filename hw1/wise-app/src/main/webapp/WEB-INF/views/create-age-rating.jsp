<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>WISE - Create Age Rating</title>
</head>
<body>

<main>
    <h2>Age Rating</h2>

    <form action='<c:url value="/auth/create-age-rating"/>' method="post">
        <div>
          <label for="name">Name:</label>
          <input type="text" id="name" name="name" required />
        </div>
        <div>
          <label for="description">Description:</label>
          <textarea id="description" name="description" required rows="4" cols="50"></textarea>
        </div>
        <div>
          <button type="submit">Save</button>
        </div>
    </form>

    <c:if test="${not empty param.error}">
      <p style="color:red;" userRole="alert">Wrong credentials</p>
    </c:if>

    <c:if test="${not empty message}">
      <p style="color:red;" userRole="alert">
        <c:out value="${message.message}"/><br/>
        Code: <c:out value="${message.errorCode}"/><br/>
        Details: <c:out value="${message.errorDetails}"/>
      </p>
    </c:if>
</main>

</body>
</html>