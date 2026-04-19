<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html>
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>Delete Language</title>
</head>
<body>

<h1>Delete Language</h1>
<p>Warning: Permanent deletion.</p>

<ul>
    <li>ID: <c:out value="${language.id}"/></li>
    <li>Name: <c:out value="${language.name}"/></li>
</ul>

<p>Are you sure?</p>

<form action="<c:url value='/auth/staff/languages/delete-language'/>" method="POST">
    <input type="hidden" name="id" value="<c:out value='${language.id}'/>">
    <button type="submit">Yes, Delete</button>
    <a href="<c:url value='/auth/staff/languages'/>">Cancel</a>
</form>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>