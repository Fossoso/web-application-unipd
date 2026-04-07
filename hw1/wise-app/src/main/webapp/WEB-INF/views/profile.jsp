<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>WISE - My Profile</title>
</head>
<body>

<main>
    <h2>Personal Profile Details</h2>

    <form id="profile-form">

        <div>
            <label for="email">Email:</label>
            <input type="email" id="email" name="email" value="<c:out value='${AppUser.email}'/>" readonly/>
        </div>

        <div>
            <label for="name">Name:</label>
            <input type="text" id="name" name="firstName" value="<c:out value='${AppUser.firstName}'/>" readonly
                   class="editable" required/>
        </div>

        <div>
            <label for="surname">Surname:</label>
            <input type="text" id="surname" name="lastName" value="<c:out value='${AppUser.lastName}'/>" readonly
                   class="editable" required/>
        </div>

        <div>
            <label for="role">Role:</label>
            <input type="text" id="role" name="role" value="<c:out value='${AppUser.userRole.description}'/>" readonly/>
        </div>

        <br>

        <div id="view-button">
            <button type="button" onclick="enableEditMode()">Edit Profile</button>
        </div>

        <div id="edit-buttons" style="display: none;">
            <button type="submit">Save Changes</button>
            <button type="button" onclick="cancelEditMode()">Cancel</button>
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




    function enableEditMode() {
        document.querySelectorAll('.editable').forEach(input => input.removeAttribute('readonly'));

        document.getElementById('view-button').style.display = 'none';
        document.getElementById('edit-buttons').style.display = 'block';
    }

    function cancelEditMode() {
        document.querySelectorAll('.editable').forEach(input => input.setAttribute('readonly', 'true'));

        document.getElementById('name').value = "<c:out value='${AppUser.firstName}'/>";
        document.getElementById('surname').value = "<c:out value='${AppUser.lastName}'/>";

        document.getElementById('view-button').style.display = 'block';
        document.getElementById('edit-buttons').style.display = 'none';
    }

    function onFormSubmit(e) {
        console.log(e)
        //AJAX
        const form = e.target;
        const formData = new FormData(form);
        const jsonData = Object.fromEntries(formData.entries());
        console.log(jsonData);
        // fetch("/api/profile", {
        //     method: "POST",
        //     headers: {
        //         "Content-Type": "application/json"
        //     },
        //     body: JSON.stringify(jsonData)
        // });
    }

    document.getElementById("profile-form").addEventListener("submit", function (e) {
        e.preventDefault();
        onFormSubmit(e);
    });
</script>

</body>
</html>
