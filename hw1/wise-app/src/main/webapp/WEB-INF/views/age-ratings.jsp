<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <c:import url="include/head.jsp"/>
  <title>Manage Age Ratings</title>
</head>
<body>

<main>
  <c:import url="include/header.jsp"/>

  <h2>Manage Age Ratings</h2>

  <c:if test="${not empty message}">
    <p role="alert" style="color: red;">
      <strong><c:out value="${message.message}"/></strong><br/>
      Details: <c:out value="${message.errorDetails}"/>
    </p>
  </c:if>

  <c:choose>
    <c:when test="${empty ratings}">
      <p>No age ratings found.</p>
    </c:when>
    <c:otherwise>
      <table border="1">
        <thead>
        <tr>
          <th>ID</th>
          <th>Name</th>
          <th>Description</th>
          <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="rating" items="${ratings}">
          <tr>
            <td><c:out value="${rating.id}"/></td>
            <td><strong><c:out value="${rating.name}"/></strong></td>
            <td><c:out value="${rating.description}"/></td>
            <td>
              <div style="display: flex; gap: 5px;">
                <a href="<c:url value="/auth/staff/age-rating/view/${rating.id}"/>">
                  <button type="button">Edit</button>
                </a>

                <form action="<c:url value="/auth/staff/age-rating"/>" method="POST" style="display:inline;">
                  <input type="hidden" name="ratingIds" value="${rating.id}">
                  <button type="submit" onclick="return confirm('Are you sure you want to delete this rating?')">
                    Delete
                  </button>
                </form>
              </div>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table>

      <br/>

      <div>
        <a href="<c:url value="/auth/staff/create-age-rating"/>">
          <button type="button">Add New Age Rating</button>
        </a>
      </div>
    </c:otherwise>
  </c:choose>

  <hr/>
  <p><a href="<c:url value="/auth/staff/dashboard"/>">Back to Dashboard</a></p>

</main>

</body>
</html>