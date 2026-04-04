<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
  <head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Movie Rent Home</title>
    <meta name="description" content="Home page of the Wise movie rental app">  
  </head>
  <body>
    <header>
      <img src="<c:url value="/assets/logo.svg"/>" width="150" alt="logo Wise app"/>
    </header>
    <h1>Hello World!</h1>
    <div>
      <ul>
        <li>
          <a href='<c:url value="/register"/>'>Register</a>
        </li>
        <li>
          <a href='<c:url value="/login"/>'>Login</a>
        </li>
        <li>
          <a href='<c:url value="/catalog"/>'>See movie catalog</a>
        </li>
      </ul>
    </div>
  </body>
</html>
