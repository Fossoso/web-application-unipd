<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>WISE - My Profile</title>
</head>
<body>

<main>
    <c:import url="/jsp/include/header.jsp"/>
    <h2>Personal Profile Details</h2>

    <form id="profile-form" action="${pageContext.request.contextPath}/auth/profile-update" method="POST">

        <input type="hidden" name="id" value="${AppUser.id}"/>

        <div>
            <label for="email">Email:</label>
            <input type="email" id="email" name="email" value="<c:out value='${AppUser.email}'/>" readonly/>
        </div>

        <div>
            <label for="name">Name:</label>
            <input type="text" id="name" name="firstName" value="<c:out value='${AppUser.firstName}'/>" readonly
                   class="editable-profile" />
        </div>

        <div>
            <label for="surname">Surname:</label>
            <input type="text" id="surname" name="lastName" value="<c:out value='${AppUser.lastName}'/>" readonly
                   class="editable-profile" />
        </div>

        <div>
            <label for="role">Role:</label>
            <input type="text" id="role" name="role" value="<c:out value='${AppUser.userRole.description}'/>" readonly/>
        </div>

        <br>

        <c:if test="${AccessingUser.id == AppUser.id}">
            <div id="view-profile-button">
                <button type="button" onclick="enableProfileEditMode()">Edit Profile</button>
            </div>

            <div id="edit-profile-buttons" style="display: none;">
                <button type="submit">Save Changes</button>
                <button type="button" onclick="cancelProfileEditMode()">Cancel</button>
            </div>
        </c:if>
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
                    <th>Amount</th>
                    <th>Expiration</th>
                    <th>Refunded</th>

                        <%--
                          Show the 'Actions' column header ONLY if the logged-in user
                          is staff/admin AND they are looking at someone else's profile.
                        --%>
                    <c:if test="${AccessingUser.userRole.id >= 1 && AccessingUser.id != AppUser.id}">
                        <th>Actions</th>
                    </c:if>

                        <%--
                          Show the 'Watch' column header ONLY if the logged-in user
                          is looking at their own personal profile.
                        --%>
                    <c:if test="${AccessingUser.id == AppUser.id}">
                        <th>Watch</th>
                    </c:if>
                </tr>
                </thead>
                <tbody>
                <c:forEach var="rent" items="${rentals}">

                    <%-- retrieve the Double[] array passed from ViewProfileServlet. --%>
                    <c:set var="financialData" value="${refundableAmounts[rent.id]}"/>
                    <c:set var="maxRefundable" value="${not empty financialData ? financialData[0] : 0.0}"/>
                    <c:set var="totalRefunded" value="${not empty financialData ? financialData[1] : 0.0}"/>

                    <tr>

                        <td><c:out value="${rent.id}"/></td>
                        <td><c:out value="${rent.movieTitle}"/></td>
                        <td><c:out value="${rent.checkout}"/></td>
                        <td style="text-align: right;"><fmt:formatNumber value="${rent.amount}" minFractionDigits="2" maxFractionDigits="2"/>&euro;</td>
                        <td><c:out value="${rent.expiration}"/></td>

                        <td>
                            <c:choose>
                                <%-- if any money has been refunded, mark as 'Yes' --%>
                                <c:when test="${totalRefunded > 0.0}">Yes</c:when>
                                <c:otherwise>No</c:otherwise>
                            </c:choose>
                        </td>

                            <%-- REFUND BUTTON: Wiewable only by Admins/Staff looking at OTHER profiles --%>
                        <c:if test="${AccessingUser.userRole.id >= 1 && AccessingUser.id != AppUser.id}">
                            <td>
                                    <%-- show the 'Refund' button only if there is still money that can be refunded --%>
                                <c:if test="${maxRefundable > 0.0}">
                                    <button type="button"
                                            onclick="openRefundModal(${rent.id}, ${maxRefundable}, ${AppUser.id})">
                                        Refund
                                    </button>
                                </c:if>
                            </td>
                        </c:if>

                            <%-- WATCH BUTTON: Only visible in the user's OWN profile --%>
                        <c:if test="${AccessingUser.id == AppUser.id}">
                            <td>
                                    <%-- Button visible only if the rental is not expired --%>
                                <c:if test="${rent.expiration != null && rent.expiration.time > now.time}">
                                    <a href="<c:url value="/auth/watch/${rent.movieId}"/>">
                                        <button type="button">Watch</button>
                                    </a>
                                </c:if>
                            </td>
                        </c:if>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </c:otherwise>
    </c:choose>

    <div id="refundOverlay"
         style="display:none; position:fixed; top:0; left:0; width:100%; height:100%; background:rgba(0,0,0,0.5);">
        <div style="position:absolute; top:50%; left:50%; transform:translate(-50%, -50%); background:white; padding:20px;">
            <h3>Issue Refund</h3>

            <form action="${pageContext.request.contextPath}/auth/refund-rent" method="POST">
                <input type="hidden" name="targetUserId" id="modalTargetUserId" value=""/>
                <input type="hidden" name="rentId" id="modalRentId" value=""/>

                <label>Amount to Refund:</label><br>
                <input type="number" step="0.01" name="amount" id="refundAmount" min="0.01" required/>
                <br><br>

                <button type="submit">Confirm Refund</button>
                <button type="button" onclick="document.getElementById('refundOverlay').style.display='none'">Cancel
                </button>
            </form>
        </div>
    </div>

    <hr>

    <h3>Refunds</h3>
    <p>
        Do you need a refund?<br>
        Write an email to <a href="mailto:admin@wise.com">admin@wise.com</a> specifying the rental ID and your
        motivations for the request.
    </p>

    <hr>

    <h3>Change Password</h3>
    <form id="password-form" action="${pageContext.request.contextPath}/auth/change-password" method="POST">
        <input type="hidden" name="id" value="${AppUser.id}"/>

        <div>
            <label for="password">New Password:</label>
            <input type="password" id="password" name="password" readonly class="editable-password" required/>
        </div>

        <div>
            <label for="confirmPassword">Confirm New Password:</label>
            <input type="password" id="confirmPassword" name="confirmPassword" readonly class="editable-password"
                   required/>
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
<c:import url="/jsp/include/foot.jsp"/>
<script>
    /**
     * Enables profile editing by removing the 'readonly' attribute
     * from designated inputs and swapping the action buttons.
     */
    function enableProfileEditMode() {
        document.querySelectorAll('.editable-profile').forEach(input => input.removeAttribute('readonly'));
        document.getElementById('view-profile-button').style.display = 'none';
        document.getElementById('edit-profile-buttons').style.display = 'block';
    }

    /**
     * Cancels profile editing, restores the 'readonly' state,
     * and resets the input values back to their original state using JSTL.
     */
    function cancelProfileEditMode() {
        document.querySelectorAll('.editable-profile').forEach(input => input.setAttribute('readonly', 'true'));
        document.getElementById('name').value = "<c:out value='${AppUser.firstName}'/>";
        document.getElementById('surname').value = "<c:out value='${AppUser.lastName}'/>";

        document.getElementById('view-profile-button').style.display = 'block';
        document.getElementById('edit-profile-buttons').style.display = 'none';
    }

    /**
     * Enables password editing mode.
     */
    function enablePasswordEditMode() {
        document.querySelectorAll('.editable-password').forEach(input => input.removeAttribute('readonly'));
        document.getElementById('view-password-button').style.display = 'none';
        document.getElementById('edit-password-buttons').style.display = 'block';
    }

    /**
     * Cancels password editing, restores 'readonly', and clears the typed passwords.
     */
    function cancelPasswordEditMode() {
        document.querySelectorAll('.editable-password').forEach(input => {
            input.setAttribute('readonly', 'true');
            input.value = ""; // Clear out any typed text for security
        });

        document.getElementById('view-password-button').style.display = 'block';
        document.getElementById('edit-password-buttons').style.display = 'none';
    }

    /**
     * Opens the Refund Modal and populates the hidden fields and max limits.
     * * @param rentId The ID of the rental being refunded.
     * @param maxAmount The maximum available limit for this specific rental.
     * @param targetUserId The ID of the user receiving the refund.
     */
    function openRefundModal(rentId, maxAmount, targetUserId) {
        document.getElementById('modalRentId').value = rentId;
        document.getElementById('modalTargetUserId').value = targetUserId;

        var amountInput = document.getElementById('refundAmount');

        // .toFixed(2) solves floating-point precision issues
        var formattedAmount = maxAmount.toFixed(2);

        // bound the input field so the user cannot type a higher number
        amountInput.max = formattedAmount;
        amountInput.value = formattedAmount;

        document.getElementById('refundOverlay').style.display = 'block';
    }

</script>
<jsp:include page="/jsp/include/footer.jsp" />
</body>
</html>