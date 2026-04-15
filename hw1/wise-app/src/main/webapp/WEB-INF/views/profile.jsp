<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="include/head.jsp"/>
    <title>WISE - My Profile</title>
</head>
<body>

<main>
    <c:import url="include/header.jsp"/>
    <h2>Personal Profile Details</h2>

    <!-- Form for updating user profile information -->
    <form id="profile-form" action="${pageContext.request.contextPath}/auth/profile-update" method="POST">

        <input type="hidden" name="id" value="${AppUser.id}"/>

        <div>
            <label for="email">Email:</label>
            <input type="email" id="email" name="email" value="<c:out value='${AppUser.email}'/>" readonly/>
        </div>

        <div>
            <label for="name">Name:</label>
            <input type="text" id="name" name="firstName" value="<c:out value='${AppUser.firstName}'/>" readonly
                   class="editable-profile" required/>
        </div>

        <div>
            <label for="surname">Surname:</label>
            <input type="text" id="surname" name="lastName" value="<c:out value='${AppUser.lastName}'/>" readonly
                   class="editable-profile" required/>
        </div>

        <div>
            <label for="role">Role:</label>
            <input type="text" id="role" name="role" value="<c:out value='${AppUser.userRole.description}'/>" readonly/>
        </div>

        <br>

        <div id="view-profile-button">
            <button type="button" onclick="enableProfileEditMode()">Edit Profile</button>
        </div>

        <div id="edit-profile-buttons" style="display: none;">
            <button type="submit">Save Changes</button>
            <button type="button" onclick="cancelProfileEditMode()">Cancel</button>
        </div>
    </form>

    <hr>
    <h3>Rentals History</h3>

    <c:choose>
        <c:when test="${empty rentals}">
            <p>No rentals yet.</p>
        </c:when>
        <c:otherwise>
            <table border="1">
                <thead>
                <tr>
                    <th>ID</th>
                    <th>Movie</th>
                    <th>Checkout</th>
                    <th>Expiration</th>
                    <th>Active</th>
                    <th>Refunded</th> </tr>
                </thead>
                <tbody>
                <c:forEach var="rent" items="${rentals}">

                    <c:set var="maxRefundable" value="${refundableAmounts[rent.id]}" />

                    <tr>
                        <td><c:out value="${rent.id}"/></td>
                        <td><c:out value="${rent.movieTitle}"/></td>
                        <td><c:out value="${rent.checkout}"/></td>
                        <td><c:out value="${rent.expiration}"/></td>
                        <td><c:out value="${rent.active}"/></td>

                        <td>
                            <c:choose>
                                <c:when test="${maxRefundable <= 0.0}">Yes</c:when>
                                <c:otherwise>No</c:otherwise>
                            </c:choose>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <hr>

    <h3>Refunds</h3>
    <p>
        Do you need a refund?<br>
        Write an email to <a href="mailto:admin@wise.com">admin@wise.com</a> specifying the rental ID and your motivations for the request.
    </p>

    <hr>

    <h3>Change Password</h3>
    <!-- Form for changing user password -->
    <form id="password-form" action="${pageContext.request.contextPath}/auth/change-password" method="POST">
        <input type="hidden" name="id" value="${AppUser.id}"/>

        <div>
            <label for="password">New Password:</label>
            <input type="password" id="password" name="password" readonly class="editable-password" required/>
        </div>

        <div>
            <label for="confirmPassword">Confirm New Password:</label>
            <input type="password" id="confirmPassword" name="confirmPassword" readonly class="editable-password" required/>
        </div>

        <br>

        <div id="view-password-button">
            <button type="button" onclick="enablePasswordEditMode()">Change Password</button>
        </div>

        <div id="edit-password-buttons" style="display: none;">
            <button type="submit">Update Password</button>
            <button type="button" onclick="cancelPasswordEditMode()">Cancel</button>
        </div>
    </form>

    <c:if test="${not empty message}">
        <p style="color:red;" role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/><br/>
            Details: <c:out value="${message.errorDetails}"/>
        </p>
    </c:if>

</main>

<script>




    function enableProfileEditMode() {
        document.querySelectorAll('.editable-profile').forEach(input => input.removeAttribute('readonly'));

        document.getElementById('view-profile-button').style.display = 'none';
        document.getElementById('edit-profile-buttons').style.display = 'block';
    }

    function cancelProfileEditMode() {
        document.querySelectorAll('.editable-profile').forEach(input => input.setAttribute('readonly', 'true'));

        document.getElementById('name').value = "<c:out value='${AppUser.firstName}'/>";
        document.getElementById('surname').value = "<c:out value='${AppUser.lastName}'/>";

        document.getElementById('view-profile-button').style.display = 'block';
        document.getElementById('edit-profile-buttons').style.display = 'none';
    }

    function enablePasswordEditMode() {
        document.querySelectorAll('.editable-password').forEach(input => input.removeAttribute('readonly'));

        document.getElementById('view-password-button').style.display = 'none';
        document.getElementById('edit-password-buttons').style.display = 'block';
    }

    function cancelPasswordEditMode() {
        document.querySelectorAll('.editable-password').forEach(input => {
            input.setAttribute('readonly', 'true');
            input.value = "";
        });

        document.getElementById('view-password-button').style.display = 'block';
        document.getElementById('edit-password-buttons').style.display = 'none';
    }
</script>

</body>
</html>
