<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>${empty movie ? 'Add New Movie' : 'Edit Movie'}</title>
    <meta name="description" content="Wise movie rental app - ${empty movie ? 'Add new movie' : 'Edit movie'}">
    <link rel="stylesheet" href="<c:url value="/css/auth.css"/>">
    <link rel="stylesheet" href="<c:url value='/css/forms.css'/>">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">

    <a href="<c:url value='/auth/staff/movies'/>"
       class="wise-btn wise-btn--ghost go-back">
        <i class="fa-solid fa-circle-arrow-left"></i><span>Back to Movie Management</span>
    </a>

    <div class="wise-auth-form-wrap">
        <h2 class="wise-auth-form-title">${empty movie ? 'Add a Movie' : 'Edit Movie'}</h2>
        <p class="wise-auth-form-deck">
            <c:choose>
                <c:when test="${empty movie}">
                    Fill out the form below to add a new movie to the database. 
                </c:when>
                <c:otherwise>
                    Fill out the form below to edit <c:out value="${movie.title}"/> (<c:out value="${movie.releaseYear}"/>).
                </c:otherwise>
            </c:choose>
        </p>

        <c:if test="${message.error}">
            <div class="wise-strength-label wise-auth-error-text" role="alert">
                <c:out value="${message.message}"/>
            </div>
        </c:if>

        <form id="worker-add-form" 
              class="wise-form" 
              action="<c:url value='/auth/staff/movies/save-movie'/>" 
              method="post" 
              enctype="multipart/form-data">

            <c:if test="${not empty movie}">
                <input class="wise-input" type="hidden" name="id" value="${movie.id}">
            </c:if>

            <div class="wise-field">
                <label class="wise-field-label" for="title">
                    <span>Title</span>
                </label>
                <input class="wise-input" type="text" id="title" name="title" 
                       placeholder="Pulp Fiction"
                       required
                       maxlength="200"
                       value="<c:out value='${not empty param.title ? param.title : movie.title}'/>">
            </div>

            <div class="wise-field">
                <label class="wise-field-label" for="synopsis">
                    <span>Synopsis</span>
                </label>
                <textarea class="wise-input" id="synopsis" name="synopsis" 
                          placeholder="Brief description of the movie..."
                          required><c:out value='${not empty param.synopsis ? param.synopsis : movie.synopsis}'/></textarea>
            </div>

            <div class="wise-field-row">
                <div class="wise-field">
                    <label class="wise-field-label" for="releaseYear">
                        <span>Release Year</span>
                    </label>
                    <input class="wise-input" type="number" id="releaseYear" name="releaseYear"
                           min="1888" 
                           max="2100"
                           required
                           value="${not empty param.releaseYear ? param.releaseYear : movie.releaseYear}">
                </div>
                <div class="wise-field">
                    <label class="wise-field-label" for="runningTime">
                        <span>Running Time (minutes)</span>
                    </label>
                    <input class="wise-input" type="number" id="runningTime" name="runningTime" 
                           min="1"
                           required
                           value="${not empty param.runningTime ? param.runningTime : movie.runningTime}">
                </div>
            </div>

            <div class="wise-field-row">
                <div class="wise-field">
                    <label class="wise-field-label" for="basePriceEur">
                        <span>Base Price (&euro;)</span>
                    </label>
                    <input class="wise-input" type="number" id="basePriceEur" name="basePriceEur"
                           step="0.01" 
                           min="0"
                           required
                           value="${not empty param.basePriceEur ? param.basePriceEur : movie.basePriceEur}">
                </div>
                <div class="wise-field">
                    <label class="wise-field-label" for="rating">
                        <span>Age Rating</span>
                    </label>
                    <select class="wise-input" id="rating" name="rating" required>
                        <option value="" disabled ${empty param.rating and empty movie.ageRating ? 'selected' : ''}>Choose one</option>
                        <c:forEach var="ratingObj" items="${ageRatings}">
                            <option value="${ratingObj.id}" ${(not empty param.rating ? param.rating : movie.ageRating.id) == ratingObj.id ? 'selected' : ''}>
                                ${ratingObj.name}
                            </option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="wise-field">
                <label class="wise-field-label" for="trailer">
                    <span>Trailer (YouTube ID ONLY)</span>
                </label>
                <input class="wise-input" type="text" id="trailer" name="trailer" 
                       placeholder="dQw4w9WgXcQ"
                       required
                       pattern="[a-zA-Z0-9_\-]{11}" 
                       title="Please enter exactly the 11-character YouTube ID."
                       value="${not empty param.trailer ? param.trailer : movie.trailer}">
            </div>

            <c:if test="${not empty movie.posterPic}">
                <div class="wise-field">
                    <label class="wise-field-label">
                        <span>Current Poster (preview)</span>
                    </label>
                    <div class="wise-form__poster-container">
                        <img src="<c:url value='/uploads/${movie.posterPic}'/>" 
                             class="wise-form__poster"
                             alt="Current Poster of ${movie.title}">
                    </div>
                </div>
            </c:if>

            <div class="wise-field">
                <label class="wise-field-label" for="posterPic">
                    <span>${empty movie ? 'Poster Image (Vertical, 2:3)' : 'New Poster Image (Vertical, 2:3)'}</span>
                    <c:if test="${not empty movie}">
                        <span class="wise-field-optional">Optional</span>
                    </c:if>
                </label>
                <input class="wise-input" type="file" id="posterPic" name="posterPic" 
                       accept=".png, .jpg, .jpeg, image/png, image/jpeg" 
                       ${empty movie ? 'required' : ''}>
            </div>

            <div class="wise-field-row">
                <button type="submit" class="wise-btn wise-btn--primary wise-btn--lg wise-btn--block">
                    ${empty movie ? 'Create Movie' : 'Update Movie'}
                </button>

                <%-- Cancel button returning to the list --%>
                <a href="<c:url value='/auth/staff/movies'/>">
                    <button type="button" class="wise-btn wise-btn--ghost wise-btn--lg wise-btn--block">Cancel</button>
                </a>
            </div>
        </div>
    </form>
</main>
<c:import url="/jsp/include/foot.jsp"/>
</body>
</html>