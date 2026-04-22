<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="../../../include/head.jsp"/>
    <title>${empty movie ? 'Add New Movie' : 'Edit Movie'}</title>
</head>
<body>

<main>
    <c:import url="../../../include/header.jsp"/>

    <h2>${empty movie ? 'Add New Movie' : 'Edit Movie: ' += movie.title}</h2>

    <c:if test="${message.error}">
        <p style="color: red;"><strong><c:out value="${message.message}"/></strong></p>
    </c:if>

    <form action="<c:url value='/auth/staff/movies/save-movie'/>" method="post" enctype="multipart/form-data">

        <c:if test="${not empty movie}">
            <input type="hidden" name="id" value="${movie.id}">
        </c:if>

        <p>
            <label for="title">Title:</label><br/>
            <input type="text" id="title" name="title" value="<c:out value='${not empty param.title ? param.title : movie.title}'/>" required>
        </p>

        <p>
            <label for="synopsis">Synopsis:</label><br/>
            <textarea id="synopsis" name="synopsis" rows="4" cols="50" required><c:out
                    value='${not empty param.synopsis ? param.synopsis : movie.synopsis}'/></textarea>
        </p>

        <p>
            <label for="releaseYear">Release Year:</label><br/>
            <input type="number" id="releaseYear" name="releaseYear" value="${not empty param.releaseYear ? param.releaseYear : movie.releaseYear}" min="1888" max="2100"
                   required>
        </p>

        <p>
            <label for="runningTime">Running Time (minutes):</label><br/>
            <input type="number" id="runningTime" name="runningTime" value="${not empty param.runningTime ? param.runningTime : movie.runningTime}" min="1" required>
        </p>

        <p>
            <label for="basePriceEur">Base Price (&euro;):</label><br/>
            <input type="number" id="basePriceEur" name="basePriceEur" value="${not empty param.basePriceEur ? param.basePriceEur : movie.basePriceEur}" step="0.01" min="0"
                   required>
        </p>

        <p>
            <label for="rating">Age Rating:</label><br/>
            <select id="rating" name="rating" required>
                <option value="">-- Select Age Rating --</option>
                <c:forEach var="ratingObj" items="${ageRatings}">
                    <option value="${ratingObj.id}" ${(not empty param.rating ? param.rating : movie.ageRating.id) == ratingObj.id ? 'selected' : ''}>
                            ${ratingObj.name}
                    </option>
                </c:forEach>
            </select>
        </p>

        <p>
            <label for="trailer">Trailer (YouTube ID ONLY, e.g., dQw4w9WgXcQ):</label><br/>
            <input type="text" id="trailer" name="trailer" value="<c:out value='${not empty param.trailer ? param.trailer : movie.trailer}'/>"
                   pattern="[a-zA-Z0-9_\-]{11}" title="Please enter exactly the 11-character YouTube ID." required>
        </p>

        <p>
            <c:if test="${not empty movie.posterPic}">
                <strong>Current Poster:</strong><br/>
                <img src="<c:url value='/uploads/${movie.posterPic}'/>" alt="Current Poster"
                     style="max-height: 150px; border: 1px solid #ccc; margin-top: 5px;"><br/>
                <br/>
            </c:if>

            <label for="posterPic">
                ${empty movie ? 'Poster Image (Must be vertical (2:3)):' : 'New Poster Image (Leave empty to keep current. Must be vertical (2:3)):'}
            </label><br/>
            <input type="file" id="posterPic" name="posterPic" accept=".png, .jpg, .jpeg, image/png, image/jpeg" ${empty movie ? 'required' : ''}>
        </p>

        <button type="submit">${empty movie ? 'Create Movie' : 'Update Movie'}</button>
        <a href="<c:url value='/auth/staff/movies'/>">Cancel</a>

    </form>
</main>
<c:import url="../../../include/foot.jsp"/>
</body>
</html>