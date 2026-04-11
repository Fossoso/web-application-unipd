<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Profiles</title>
</head>
<body>

<main>
    <c:import url="include/header.jsp"/>
    <h2>Registered Users</h2>

    <c:if test="${not empty message}">
        <p role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/><br/>
            Details: <c:out value="${message.errorDetails}"/>
        </p>
    </c:if>

    <c:choose>
        <c:when test="${empty users}">
            <p>No users registered yet.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Email</th>
                    <th>First Name</th>
                    <th>Last Name</th>
                    <th>Role</th>
                    <th>Created</th>
                    <th>Last Update</th>
                    <th>Active</th>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="user" items="${users}">
                    <tr>
                        <td><c:out value="${user.id}"/></td>
                        <td><c:out value="${user.email}"/></td>
                        <td><c:out value="${user.firstName}"/></td>
                        <td><c:out value="${user.lastName}"/></td>
                        <td><c:out value="${user.userRole.description}"/></td>
                        <td><c:out value="${user.created}"/></td>
                        <td><c:out value="${user.lastUpdate}"/></td>
                        <td><c:out value="${user.active}"/></td>
                        <td>
                            <a href="<c:url value="/auth/profile/${user.id}"/>">
                                <button type="button">View Profile</button>
                            </a>
                            <c:if test="${sessionScope.AppUser.userRole.id == 2}">
                                <a href="<c:url value="/auth/profile/change-role/${user.id}"/>">
                                    <button type="button">Set Role</button>
                                </a>
                            </c:if>

                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

</main>

<script>
    const CONTEXT_PATH = '${pageContext.request.contextPath}';
    // Add event listener to the search input
    // document.getElementById('searchInput').addEventListener('input', handleTyping);
    // console.log("Event listener added to Search Input.");

    // Variables for the typing timer
    // let typingTimer;
    // let doneTypingInterval = 300; // Time to wait after the user stops typing (in milliseconds)

    // This function runs every single time a key is pressed
    // function handleTyping() {
    //     const query = document.getElementById('searchInput').value;
    //
    //     // Clear the previous timer
    //     clearTimeout(typingTimer);
    //
    //     // Start a new timer. When the timer finishes, it runs searchMovies()
    //     typingTimer = setTimeout(function () {
    //         searchMovies(query);
    //     }, doneTypingInterval);
    // }

    const query = "fil"
    searchUsers(query);

    // Make AJAX call to backend
    function searchUsers(query) {
        console.log("Searching database for: " + query);
        //
        // const resultsContainer = document.getElementById('resultsContainer');
        // resultsContainer.innerHTML = '<p>Loading...</p>';

        const url = '/rest/profiles?q=' + encodeURIComponent(query);

        // Using standard fetch for the AJAX request
        fetch(url, {
            method: 'GET',
            headers: {
                // AbstractRR requires this header to validate the request!
                'Accept': 'application/json'
            }
        })
            .then(function (response) {
                if (!response.ok) {
                    throw new Error('Network response was not ok');
                }
                return response.json();
            })
            .then(function (data) {
                console.log("Search successful. Passing data to render function.");
                console.log(data['resource-list']);
            })
            .catch(function (error) {
                console.log("Error during search: " + error);
                // resultsContainer.innerHTML = '<p>Network error occurred or no movies found.</p>';
            });
    }
</script>

</body>
</html>