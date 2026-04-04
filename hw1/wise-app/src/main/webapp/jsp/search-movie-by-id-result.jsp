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
      <div style="display: flex; gap: 40px;">
        <img src='<c:url value="/uploads/${movie.posterPic}"/>' width="200" height="300" alt="Poster of ${movie.title}" style="border-radius: 24px;">
        <ul style="list-style-type: none; padding-inline-start: 0; display: flex; flex-direction: column; gap: 24px; margin: 0;">
          <li>
            <h2 style="text-transform: uppercase; margin: 0;"><c:out value="${movie.title}"/></h2>
          </li>
          <li>
            <div>
              <span><c:out value="${movie.releaseYear}"/>,<span>
              <span><c:out value="${movie.runningTime}"/> minutes</span>
            </div>
            <div>
              <c:set var="ageRating" value="${movie.ageRating}"/>
              <span><c:out value="${ageRating.name}"/>:</span>
              <span><c:out value="${ageRating.description}"/></span>
            <div>
            <div>
              <c:forEach var="genre" varStatus="status" items="${movie.genres}">
                <span><c:out value="${genre.name}"/></span>
                <c:if test='${!status.last}'>
                  <span>, </span>
                </c:if>
              </c:forEach>
            </div>
          </li>
          <li>Direction:</li>
          <ul>
            <c:set var="firstDirector" value="true"/>
            <c:forEach var="credit" items="${movie.credits}">
              <c:if test='${fn:toLowerCase(credit.role.name) == "director"}'>
                <c:set var="worker" value="${credit.worker}"/>
                <c:if test="${!firstDirector}">
                  <span> ,</span>
                </c:if>
                <a href='<c:url value="/person"><c:param name="id" value="${worker.id}"/></c:url>'>
                  <span><c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></span>
                </a>
                <c:set var="firstDirector" value="false"/>
              </c:if>  
            </c:forEach>
          </ul>
          <li>
            <strong>Audio: </strong>
            <c:forEach var="audio" varStatus="status" items="${movie.audios}">
              <span><c:out value="${audio.name}"/></span>
              <c:if test='${!status.last}'>
                <span>, </span>
              </c:if>
            </c:forEach>
          </li>
          <li>
            <strong>Subtitles: </strong>
            <c:forEach var="subtitle" varStatus="status" items="${movie.subtitles}">
              <span><c:out value="${subtitle.name}"/></span>
              <c:if test='${!status.last}'>
                <span>, </span>
              </c:if>
            </c:forEach>
          </li>
          <li>Base Price: <c:out value="${movie.basePriceEur}"/>€</li>
        </ul>
      </div>
      <div>
        <h3>Synopsis:</h3>
        <p><c:out value="${movie.synopsis}"/></p>
      </div>
      <div>
        <h3>Cast:</h3>
        <c:set var="firstActor" value="true"/>
        <c:forEach var="credit" items="${movie.credits}">
          <c:if test='${fn:toLowerCase(credit.role.name) == "actor"}'>
            <c:set var="worker" value="${credit.worker}"/>
            <c:if test="${!firstDirector}">
              <span> ,</span>
            </c:if>
            <a href='<c:url value="/person"><c:param name="id" value="${worker.id}"/></c:url>'>
              <span><c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></span>
            </a>
            <c:set var="firstActor" value="false"/>
          </c:if>  
        </c:forEach>
      </div>
      <c:if test="${not empty movie.trailer}">
        <h3>Trailer:</h3>
        <iframe width="560" height="315" src="https://www.youtube.com/embed/${movie.trailer}" title="YouTube video player" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" referrerpolicy="strict-origin-when-cross-origin" allowfullscreen></iframe>
      </c:if>
    </c:if>
    <div>
      <a href='<c:url value="/"/>'>Go back home</a>
    </div>
  </body>
</html>
