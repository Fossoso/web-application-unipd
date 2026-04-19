<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Delete Worker</title>
</head>
<body>

<h1>Delete Worker</h1>

<p>Warning: Permanent deletion.</p>

<ul>
    <li>ID: <c:out value="${worker.id}"/></li>
    <li>Name: <c:out value="${worker.name}"/></li>
    <li>Surname: <c:out value="${worker.surname}"/></li>
</ul>

<p>Are you sure?</p>

<form action="<c:url value='/auth/staff/workers/delete-worker'/>" method="POST">
    <input type="hidden" name="id" value="<c:out value='${worker.id}'/>">
    <button type="submit">Yes, Delete</button>
    <a href="<c:url value='/auth/staff/workers'/>">Cancel</a>
</form>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>