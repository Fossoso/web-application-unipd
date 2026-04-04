<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="en">
  <head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>Movie Details</title>
    <meta name="description" content="Wise movie rental app - Movie details page">  
    <style>
      .prop-item:not(:last-child)::after {
        content: ", "
      }
    </style>
  </head>
  <body>
    <header>
      <img src="<c:url value="/assets/logo.svg"/>" width="150" alt="logo Wise app"/>
    </header>
    <h1>Movie Details</h1>
    <hr/>
    <c:import url="/jsp/show-message.jsp"/>
    <c:if test='${not empty movie && !message.error}'>
      <div style="display: flex; gap: 40px; flex-wrap: wrap;">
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
            </div>
          </li>
          <li>
            <strong>Genres:</strong>
            <c:forEach var="genre" items="${movie.genres}">
              <span class="prop-item"><c:out value="${genre.name}"/></span>
            </c:forEach>
          </li>
          <li>
            <strong>Direction:</strong>
            <c:forEach var="credit" items="${movie.credits}">
              <c:if test='${fn:toLowerCase(credit.role.name) == "director"}'>
                <c:set var="worker" value="${credit.worker}"/>
                <a href='<c:url value="/person"><c:param name="id" value="${worker.id}"/></c:url>'>
                  <span class="prop-item"><c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></span>
                </a>
              </c:if>  
            </c:forEach>
          <li>
            <strong>Audio: </strong>
            <c:forEach var="audio" items="${movie.audios}">
              <span class="prop-item"><c:out value="${audio.name}"/></span>
            </c:forEach>
          </li>
          <li>
            <strong>Subtitles: </strong>
            <c:forEach var="subtitle" items="${movie.subtitles}">
              <span class="prop-item"><c:out value="${subtitle.name}"/></span>
            </c:forEach>
          </li>
        </ul>
        <div style="display: flex; flex-direction: column; align-items: center; gap: 10px; align-self: center;">
          <button id="rent-btn" style="cursor: pointer; background-color: #fff; padding: 10px 20px; border-radius: 24px; border: 2px solid #000;">Rent for <c:out value="${movie.basePriceEur}"/>€</button>
          <div style="display: flex; gap: 30px;">
            <button id="like-btn" style="cursor: pointer; display: flex; padding: 0; background-color: transparent; border: none;">
              <svg id="empty-hand" style="display: block;" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 640" width="40"><!--!Font Awesome Free v7.2.0 by @fontawesome - https://fontawesome.com License - https://fontawesome.com/license/free Copyright 2026 Fonticons, Inc.--><path d="M235.5 102.8C256.3 68 300.5 54 338 71.6L345.2 75.4C380 96.3 394 140.5 376.4 178L376.4 178L362.3 208L472 208L479.4 208.4C515.7 212.1 544 242.8 544 280C544 293.2 540.4 305.4 534.2 316C540.3 326.6 543.9 338.8 544 352C544 370.3 537.1 386.8 526 399.5C527.3 404.8 528 410.3 528 416C528 441.1 515.1 463 495.8 475.9C493.9 511.4 466.4 540.1 431.4 543.6L424 544L319.9 544C301.9 544 284 540.6 267.3 534.1L260.2 531.1L259.5 530.8L252.9 527.6L252.2 527.3L240 520.8C227.7 514.3 216.7 506.1 207.1 496.7C203 523.6 179.8 544.1 151.8 544.1L119.8 544.1C88.9 544.1 63.8 519 63.8 488.1L64 264C64 233.1 89.1 208 120 208L152 208C162.8 208 172.9 211.1 181.5 216.5L231.6 110L232.2 108.8L234.9 103.8L235.5 102.9zM120 256C115.6 256 112 259.6 112 264L112 488C112 492.4 115.6 496 120 496L152 496C156.4 496 160 492.4 160 488L160 264C160 259.6 156.4 256 152 256L120 256zM317.6 115C302.8 108.1 285.3 113.4 276.9 127L274.7 131L217.9 251.9C214.4 259.4 212.4 267.4 211.9 275.6L211.8 279.8L211.8 392.7L212 400.6C214.4 433.3 233.4 462.7 262.7 478.3L274.2 484.4L280.5 487.5C292.9 493.1 306.3 496 319.9 496L424 496L426.4 495.9C438.5 494.7 448 484.4 448 472L447.8 469.4C447.7 468.5 447.6 467.7 447.4 466.8C444.7 454.7 451.7 442.6 463.4 438.8C473.1 435.7 480 426.6 480 416C480 411.7 478.9 407.8 476.9 404.2C470.6 393.1 474.1 379 484.9 372.2C491.7 367.9 496.1 360.4 496.1 352C496.1 344.9 493 338.5 487.9 334C482.7 329.4 479.7 322.9 479.7 316C479.7 309.1 482.7 302.6 487.9 298C493 293.5 496.1 287.1 496.1 280L496 277.6C494.9 266.3 485.9 257.3 474.6 256.2L472.2 256.1L324.7 256.1C316.5 256.1 308.9 251.9 304.5 245C300.1 238.1 299.5 229.3 303 221.9L333 157.6C340 142.6 334.4 124.9 320.5 116.6L317.6 115z"/></svg>
              <svg id="full-hand" style="display: none;" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 640" width="40"><!--!Font Awesome Free v7.2.0 by @fontawesome - https://fontawesome.com License - https://fontawesome.com/license/free Copyright 2026 Fonticons, Inc.--><path d="M144 224C161.7 224 176 238.3 176 256L176 512C176 529.7 161.7 544 144 544L96 544C78.3 544 64 529.7 64 512L64 256C64 238.3 78.3 224 96 224L144 224zM334.6 80C361.9 80 384 102.1 384 129.4L384 133.6C384 140.4 382.7 147.2 380.2 153.5L352 224L512 224C538.5 224 560 245.5 560 272C560 291.7 548.1 308.6 531.1 316C548.1 323.4 560 340.3 560 360C560 383.4 543.2 402.9 521 407.1C525.4 414.4 528 422.9 528 432C528 454.2 513 472.8 492.6 478.3C494.8 483.8 496 489.8 496 496C496 522.5 474.5 544 448 544L360.1 544C323.8 544 288.5 531.6 260.2 508.9L248 499.2C232.8 487.1 224 468.7 224 449.2L224 262.6C224 247.7 227.5 233 234.1 219.7L290.3 107.3C298.7 90.6 315.8 80 334.6 80z"/></svg>
            </button>
            <button id="wishlist-btn" style="cursor: pointer; display: flex; padding: 0; background-color: transparent; border: none;">
              <svg id="empty-heart" style="display: block;" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 640" width="40"><!--!Font Awesome Free v7.2.0 by @fontawesome - https://fontawesome.com License - https://fontawesome.com/license/free Copyright 2026 Fonticons, Inc.--><path d="M442.9 144C415.6 144 389.9 157.1 373.9 179.2L339.5 226.8C335 233 327.8 236.7 320.1 236.7C312.4 236.7 305.2 233 300.7 226.8L266.3 179.2C250.3 157.1 224.6 144 197.3 144C150.3 144 112.2 182.1 112.2 229.1C112.2 279 144.2 327.5 180.3 371.4C221.4 421.4 271.7 465.4 306.2 491.7C309.4 494.1 314.1 495.9 320.2 495.9C326.3 495.9 331 494.1 334.2 491.7C368.7 465.4 419 421.3 460.1 371.4C496.3 327.5 528.2 279 528.2 229.1C528.2 182.1 490.1 144 443.1 144zM335 151.1C360 116.5 400.2 96 442.9 96C516.4 96 576 155.6 576 229.1C576 297.7 533.1 358 496.9 401.9C452.8 455.5 399.6 502 363.1 529.8C350.8 539.2 335.6 543.9 320 543.9C304.4 543.9 289.2 539.2 276.9 529.8C240.4 502 187.2 455.5 143.1 402C106.9 358.1 64 297.7 64 229.1C64 155.6 123.6 96 197.1 96C239.8 96 280 116.5 305 151.1L320 171.8L335 151.1z"/></svg>
              <svg id="full-heart" style="display: none;" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 640 640" width="40"><!--!Font Awesome Free v7.2.0 by @fontawesome - https://fontawesome.com License - https://fontawesome.com/license/free Copyright 2026 Fonticons, Inc.--><path d="M305 151.1L320 171.8L335 151.1C360 116.5 400.2 96 442.9 96C516.4 96 576 155.6 576 229.1L576 231.7C576 343.9 436.1 474.2 363.1 529.9C350.7 539.3 335.5 544 320 544C304.5 544 289.2 539.4 276.9 529.9C203.9 474.2 64 343.9 64 231.7L64 229.1C64 155.6 123.6 96 197.1 96C239.8 96 280 116.5 305 151.1z"/></svg>
            </button>
          </div> 
        </div>
      </div>
      <div>
        <h3>Synopsis:</h3>
        <p><c:out value="${movie.synopsis}"/></p>
      </div>
      <div>
        <h3>Cast:</h3>
        <c:forEach var="credit" items="${movie.credits}">
          <c:if test='${fn:toLowerCase(credit.role.name) == "actor"}'>
            <c:set var="worker" value="${credit.worker}"/>
            <a href='<c:url value="/person"><c:param name="id" value="${worker.id}"/></c:url>'>
              <span class="prop-item"><c:out value="${worker.name}"/> <c:out value="${worker.surname}"/></span>
            </a>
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
    <script type="text/javascript" src='<c:url value="/js/ajax_movie.js"/>'></script>
  </body>
</html>
