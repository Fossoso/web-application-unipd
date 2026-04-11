<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8">
  <c:import url="include/head.jsp"/>
  <title>Manage Workers</title>
</head>
<body>

<main>
  <%-- Import the standard header for the application --%>
  <c:import url="include/header.jsp"/>

  <h2>Manage Workers</h2>

  <%-- Display error messages (intercepted by the Servlet from the URL or database exceptions) --%>
  <c:if test="${not empty message}">
    <p role="alert" style="color: red; border: 1px solid red; padding: 10px;">
      <strong><c:out value="${message.message}"/></strong><br/>
      <c:if test="${not empty message.errorDetails}">
        <small>Details: <c:out value="${message.errorDetails}"/></small>
      </c:if>
    </p>
  </c:if>

  <%-- Display dynamic success messages (intercepted by the Servlet) --%>
  <c:if test="${not empty successMessage}">
    <p role="alert" style="color: green; border: 1px solid green; padding: 10px;">
      <strong><c:out value="${successMessage}"/></strong>
    </p>
  </c:if>

  <c:choose>
    <%-- Check if the workers list retrieved by the servlet is empty --%>
    <c:when test="${empty workers}">
      <p>No workers found in the database.</p>
    </c:when>
    <c:otherwise>
      <%-- Table displaying worker details based on the database schema --%>
      <table border="1">
        <thead>
        <tr>
          <th>ID</th>
          <th>First Name</th>
          <th>Last Name</th>
          <th>Actions</th>
        </tr>
        </thead>
        <tbody>
        <c:forEach var="worker" items="${workers}">
          <tr>
            <td><c:out value="${worker.id}"/></td>
            <td><c:out value="${worker.name}"/></td>
            <td><strong><c:out value="${worker.surname}"/></strong></td>
            <td>
              <div style="display: flex; gap: 5px;">
                  <%-- Action: Edit --%>
                <a href="<c:url value='/auth/staff/workers/edit-worker'><c:param name='id' value='${worker.id}'/></c:url>">
                  <button type="button">Edit</button>
                </a>

                  <%-- Action: Delete --%>
                <a href="<c:url value='/auth/staff/workers/delete-worker'><c:param name='id' value='${worker.id}'/></c:url>">
                  <button type="button">Delete</button>
                </a>
              </div>
            </td>
          </tr>
        </c:forEach>
        </tbody>
      </table>
    </c:otherwise>
  </c:choose>

  <br/>

  <%-- Navigation to create a new worker entry --%>
  <div>
    <a href="<c:url value='/auth/staff/workers/add-worker'/>">
      <button type="button">Add New Worker</button>
    </a>
  </div>

  <hr/>
  <%-- Return link to the administrative dashboard --%>
  <p><a href="<c:url value='/auth/staff/dashboard'/>">Back to Dashboard</a></p>

</main>

</body>
</html>