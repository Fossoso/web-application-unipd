<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="include/head.jsp"/>
    <title>${empty movie.id ? 'Add New Movie' : 'Edit Movie'}</title>
</head>
<body>

<main>
    <c:import url="include/header.jsp"/>

    <h2>${empty movie.id ? 'Add New Movie' : 'Edit Movie: ' += movie.title}</h2>

    <c:if test="${not empty message}">
        <p style="color: red;"><strong><c:out value="${message.message}"/></strong></p>
    </c:if>

    <form action="<c:url value='/auth/staff/movies/save-movie'/>" method="post" enctype="multipart/form-data">

        <c:if test="${not empty movie.id}">
            <input type="hidden" name="id" value="${movie.id}">
        </c:if>

        <p>
            <label for="title">Title:</label><br/>
            <input type="text" id="title" name="title" value="<c:out value='${movie.title}'/>" required>
        </p>

        <p>
            <label for="synopsis">Synopsis:</label><br/>
            <textarea id="synopsis" name="synopsis" rows="4" cols="50" required><c:out
                    value='${movie.synopsis}'/></textarea>
        </p>

        <p>
            <label for="releaseYear">Release Year:</label><br/>
            <input type="number" id="releaseYear" name="releaseYear" value="${movie.releaseYear}" min="1888" max="2100"
                   required>
        </p>

        <p>
            <label for="runningTime">Running Time (minutes):</label><br/>
            <input type="number" id="runningTime" name="runningTime" value="${movie.runningTime}" min="1" required>
        </p>

        <p>
            <label for="basePriceEur">Base Price (&euro;):</label><br/>
            <input type="number" id="basePriceEur" name="basePriceEur" value="${movie.basePriceEur}" step="0.01" min="0"
                   required>
        </p>

        <p>
            <label for="rating">Age Rating:</label><br/>
            <select id="rating" name="rating" required>
                <option value="">-- Select Age Rating --</option>
                <c:forEach var="ratingObj" items="${ageRatings}">
                    <option value="${ratingObj.id}" ${ratingObj.id == movie.ageRating.id ? 'selected' : ''}>
                            ${ratingObj.name}
                    </option>
                </c:forEach>
            </select>
        </p>

        <p>
            <label for="trailer">Trailer (YouTube ID ONLY, e.g., dQw4w9WgXcQ):</label><br/>
            <input type="text" id="trailer" name="trailer" value="<c:out value='${movie.trailer}'/>"
                   pattern="[a-zA-Z0-9_-]{11}" title="Please enter exactly the 11-character YouTube ID." required>
        </p>

        <p>
            <c:if test="${not empty movie.posterPic}">
                <strong>Current Poster:</strong><br/>
                <c:set var="posterPath" value="${movie.posterPic}"/>
                <c:if test="${!posterPath.contains('/')}">
                    <c:set var="posterPath" value="uploads/${posterPath}"/>
                </c:if>
                <img src="<c:url value='/${posterPath}'/>" alt="Current Poster"
                     style="max-height: 150px; border: 1px solid #ccc; margin-top: 5px;"><br/>
                <br/>
            </c:if>

            <label for="posterPic">
                ${empty movie.id ? 'Poster Image (Must be exactly 1200x1765 pixels):' : 'New Poster Image (Leave empty to keep current. Must be exactly 1200x1765 pixels):'}
            </label><br/>
            <input type="file" id="posterPic" name="posterPic" accept="image/*" ${empty movie.id ? 'required' : ''}>
        </p>

        <p>
            <label>
                <input type="checkbox" name="isActive" value="true" ${empty movie or movie.active ? 'checked' : ''}> Is
                Active
            </label>
        </p>

        <button type="submit">${empty movie.id ? 'Create Movie' : 'Update Movie'}</button>
        <a href="<c:url value='/auth/staff/movies'/>">Cancel</a>

    </form>
</main>
<c:import url="include/foot.jsp"/>
</body>
</html>