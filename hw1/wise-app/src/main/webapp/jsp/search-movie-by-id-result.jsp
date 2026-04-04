<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>


<!DOCTYPE html>
<html lang="en">
  <head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Movie Details</title>
    <meta name="description" content="Wise movie rental app - Movie details page">  
  </head>
  <body>
    <header>
      <img src="<c:url value="/assets/logo.svg"/>" width="150" alt="logo Wise app"/>
    </header>
    <h1>Movie Details</h1>
    <hr/>
    <c:import url="/jsp/show-message.jsp"/>
    <c:if test='${not empty movie && !message.error}'>
      <div>
        <img src='<c:url value="/uploads/${movie.posterPic}"/>' width="200" height="300" alt="Poster of ${movie.title}">
      </div>
      <ul>
        <li>Title: <c:out value="${movie.title}"/></li>
        <li>Synopsis: <c:out value="${movie.synopsis}"/></li>
        <li>Release Year: <c:out value="${movie.releaseYear}"/></li>
        <li>Running Time: <c:out value="${movie.runningTime}"/> minutes</li>
        <li>Age Classification:</li>
        <c:set var="ageRating" value="${movie.ageRating}"/>
        <ul>
          <li><c:out value="${ageRating.name}"/></li>
          <li><c:out value="${ageRating.description}"/></li>
        </ul>
        <li>Genres:</li>
        <ul>
          <c:forEach var="genre" items="${movie.genres}">
            <li><c:out value="${genre.name}"/></li>
          </c:forEach>
        </ul>
        <li>Audio Languages:</li>
        <ul>
          <c:forEach var="audio" items="${movie.audios}">
            <li><c:out value="${audio.name}"/></li>
          </c:forEach>
        </ul>
        <li>Subtitle Languages:</li>
        <ul>
          <c:forEach var="subtitle" items="${movie.subtitles}">
            <li><c:out value="${subtitle.name}"/></li>
          </c:forEach>
        </ul>
        <li>Director:</li>
        <ul>
          <c:forEach var="credit" items="${movie.credits}">
            <c:if test='${fn:toLowerCase(credit.userRole.name) == "director"}'>
              <c:set var="worker" value="${credit.worker}"/>
              <li><c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></li>
            </c:if>  
          </c:forEach>
        </ul>
        <li>Cast:</li>
        <ul>
          <c:forEach var="credit" items="${movie.credits}">
            <c:if test='${fn:toLowerCase(credit.userRole.name) == "actor"}'>
              <c:set var="worker" value="${credit.worker}"/>
              <li>
                <a href='<c:url value="/person"><c:param name="id" value="${worker.id}"/></c:url>'>
                  <c:out value="${worker.name}"/> <c:out value="${worker.surname}"/>
                </a>
              </li>
            </c:if>  
          </c:forEach>
        </ul>
        <li>Base Price: <c:out value="${movie.basePriceEur}"/>€</li>
      </ul>
      <c:if test="${not empty movie.trailer}">
        <iframe width="560" height="315" src="https://www.youtube.com/embed/${movie.trailer}" title="YouTube video player" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe>
      </c:if>
    </c:if>
    <div>
      <a href='<c:url value="/"/>'>Go back home</a>
    </div>
  </body>
</html>
