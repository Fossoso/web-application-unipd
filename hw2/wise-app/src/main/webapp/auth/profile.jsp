<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>WISE - My Profile</title>
    <link rel="stylesheet" href="<c:url value='/css/table.css'/>">
    <link rel="stylesheet" href="<c:url value='/css/profile.css'/>">
</head>
<body>

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">
    <header class="mb-10 pb-6 border-b border-[var(--line-soft)]">
        <h1 class="wise-page-title">
            <c:choose>
                <c:when test="${AccessingUser.id == AppUser.id}">My Profile</c:when>
                <c:otherwise>User Profile: <c:out value="${AppUser.firstName}"/> <c:out value="${AppUser.lastName}"/></c:otherwise>
            </c:choose>
        </h1>
        <p class="wise-page-description">Manage profile information, rental history, and security settings.</p>
    </header>

    <div class="flex flex-col md:flex-row gap-12">
        <!-- Sidebar -->
        <aside class="w-full md:w-64 flex-shrink-0">
            <nav class="flex flex-col gap-2">
                <button onclick="showSection('profile-info')" id="btn-profile-info" class="wise-profile-sidebar-btn active">
                    <i class="fa-solid fa-user-gear w-5 mr-3"></i> Profile Info
                </button>
                <button onclick="showSection('rents')" id="btn-rents" class="wise-profile-sidebar-btn">
                    <i class="fa-solid fa-clock-history w-5 mr-3"></i> Rentals History
                </button>
                <c:if test="${AccessingUser.id == AppUser.id}">
                    <button onclick="showSection('password-update')" id="btn-password-update" class="wise-profile-sidebar-btn">
                        <i class="fa-solid fa-shield-halved w-5 mr-3"></i> Password Update
                    </button>
                </c:if>
            </nav>
        </aside>

        <!-- Content Area -->
        <div class="flex-1">
            <!-- Section: Profile Info -->
            <div id="section-profile-info" class="wise-profile-section-content">
                <div class="wise-profile-card">
                    <h2 class="wise-profile-section-title">Personal Details</h2>
                    <form id="profile-form" action="${pageContext.request.contextPath}/auth/profile-update" method="POST" class="wise-form">
                        <input type="hidden" name="id" value="${AppUser.id}"/>

                        <div class="wise-field">
                            <label class="wise-field-label" for="email">Email</label>
                            <input type="email" id="email" name="email" value="<c:out value='${AppUser.email}'/>" readonly class="wise-input opacity-60"/>
                        </div>

                        <div class="grid grid-cols-1 md:grid-cols-2 gap-6">
                            <div class="wise-field">
                                <label class="wise-field-label" for="name">First Name</label>
                                <input type="text" id="name" name="firstName" value="<c:out value='${AppUser.firstName}'/>" readonly
                                       class="wise-input wise-profile-editable-field" />
                            </div>

                            <div class="wise-field">
                                <label class="wise-field-label" for="surname">Last Name</label>
                                <input type="text" id="surname" name="lastName" value="<c:out value='${AppUser.lastName}'/>" readonly
                                       class="wise-input wise-profile-editable-field" />
                            </div>
                        </div>

                        <div class="wise-field">
                            <label class="wise-field-label" for="role">Role</label>
                            <input type="text" id="role" name="role" value="<c:out value='${AppUser.userRole.description}'/>" readonly class="wise-input opacity-60"/>
                        </div>

                        <c:if test="${AccessingUser.id == AppUser.id}">
                            <div class="mt-4">
                                <div id="view-profile-button">
                                    <button type="button" class="wise-btn wise-btn--primary" onclick="enableProfileEditMode()">
                                        <i class="fa-solid fa-pen-to-square"></i> Edit Profile
                                    </button>
                                </div>

                                <div id="edit-profile-buttons" style="display: none;" class="flex gap-4">
                                    <button type="submit" class="wise-btn wise-btn--primary">Save Changes</button>
                                    <button type="button" class="wise-btn wise-btn--ghost" onclick="cancelProfileEditMode()">Cancel</button>
                                </div>
                            </div>
                        </c:if>
                    </form>
                </div>
            </div>

            <!-- Section: Rentals History -->
            <div id="section-rents" class="wise-profile-section-content hidden">
                <div class="wise-profile-card">
                    <h2 class="wise-profile-section-title">Rentals History</h2>
                    <c:choose>
                        <c:when test="${empty rentals}">
                            <p class="text-[var(--ink-muted)] italic">No rentals yet.</p>
                        </c:when>
                        <c:otherwise>
                            <div class="wise-table-container">
                                <table class="wise-table w-full">
                                    <thead class="wise-table__head">
                                    <tr class="wise-table__row">
                                        <th>ID</th>
                                        <th>Movie</th>
                                        <th>Checkout</th>
                                        <th>Amount</th>
                                        <th>Expiration</th>
                                        <th>Refunded</th>
                                        <c:choose>
                                            <c:when test="${AccessingUser.userRole.id >= 1 && AccessingUser.id != AppUser.id}">
                                                <th>Actions</th>
                                            </c:when>
                                            <c:when test="${AccessingUser.id == AppUser.id}">
                                                <th>Watch</th>
                                            </c:when>
                                        </c:choose>
                                    </tr>
                                    </thead>
                                    <tbody class="wise-table__body">
                                    <c:forEach var="rent" items="${rentals}">
                                        <c:set var="financialData" value="${refundableAmounts[rent.id]}"/>
                                        <c:set var="maxRefundable" value="${not empty financialData ? financialData[0] : 0.0}"/>
                                        <c:set var="totalRefunded" value="${not empty financialData ? financialData[1] : 0.0}"/>

                                        <tr class="wise-table__row">
                                            <td class="wise-table__entity-id"><c:out value="${rent.id}"/></td>
                                            <td class="wise-table__entity-main"><c:out value="${rent.movieTitle}"/></td>
                                            <td><c:out value="${rent.checkout}"/></td>
                                            <td class="wise-mono text-right"><fmt:formatNumber value="${rent.amount}" minFractionDigits="2" maxFractionDigits="2"/>&euro;</td>
                                            <td><c:out value="${rent.expiration}"/></td>
                                            <td>
                                                <c:choose>
                                                    <c:when test="${totalRefunded > 0.0}">
                                                        <span class="wise-table__entity-status wise-table__entity-status--active">Yes</span>
                                                    </c:when>
                                                    <c:otherwise>
                                                        <span class="wise-table__entity-status wise-table__entity-status--inactive">No</span>
                                                    </c:otherwise>
                                                </c:choose>
                                            </td>

                                            <c:if test="${AccessingUser.userRole.id >= 1 && AccessingUser.id != AppUser.id}">
                                                <td>
                                                    <c:if test="${maxRefundable > 0.0}">
                                                        <button type="button" class="wise-btn wise-btn--primary wise-btn--sm"
                                                                onclick="openRefundModal(${rent.id}, ${maxRefundable}, ${AppUser.id})">
                                                            Refund
                                                        </button>
                                                    </c:if>
                                                </td>
                                            </c:if>

                                            <c:if test="${AccessingUser.id == AppUser.id}">
                                                <td>
                                                    <c:if test="${rent.expiration != null && rent.expiration.time > now.time}">
                                                        <a href="<c:url value="/auth/watch/${rent.movieId}"/>" class="wise-clean-link">
                                                            <button type="button" class="wise-btn wise-btn--primary wise-btn--sm">Watch</button>
                                                        </a>
                                                    </c:if>
                                                </td>
                                            </c:if>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:otherwise>
                    </c:choose>

                    <div class="mt-12 p-6 border border-[var(--line)] rounded-[var(--radius)] bg-[var(--bg-0)]">
                        <h3 class="font-serif text-xl mb-2 text-[var(--accent)]">Need a refund?</h3>
                        <p class="text-[var(--ink-muted)]">
                            Write an email to <a href="mailto:admin@wise.com" class="text-[var(--ink)] underline hover:text-[var(--accent)] transition-colors">admin@wise.com</a> 
                            specifying the rental ID and your motivations for the request.
                        </p>
                    </div>
                </div>
            </div>

            <!-- Section: Password Update -->
            <c:if test="${AccessingUser.id == AppUser.id}">
                <div id="section-password-update" class="wise-profile-section-content hidden">
                    <div class="wise-profile-card">
                        <h2 class="wise-profile-section-title">Change Password</h2>
                        <form id="password-form" action="${pageContext.request.contextPath}/auth/change-password" method="POST" class="wise-form">
                            <input type="hidden" name="id" value="${AppUser.id}"/>

                            <div class="wise-field">
                                <label class="wise-field-label" for="password">New Password</label>
                                <input type="password" id="password" name="password" readonly class="wise-input wise-profile-editable-password" required/>
                            </div>

                            <div class="wise-field">
                                <label class="wise-field-label" for="confirmPassword">Confirm New Password</label>
                                <input type="password" id="confirmPassword" name="confirmPassword" readonly class="wise-input wise-profile-editable-password" required/>
                            </div>

                            <div class="mt-4">
                                <div id="view-password-button">
                                    <button type="button" class="wise-btn wise-btn--primary" onclick="enablePasswordEditMode()">
                                        <i class="fa-solid fa-key"></i> Change Password
                                    </button>
                                </div>

                                <div id="edit-password-buttons" style="display: none;" class="flex gap-4">
                                    <button type="submit" class="wise-btn wise-btn--primary">Update Password</button>
                                    <button type="button" class="wise-btn wise-btn--ghost" onclick="cancelPasswordEditMode()">Cancel</button>
                                </div>
                            </div>
                        </form>
                    </div>
                </div>
            </c:if>
        </div>
    </div>

    <div id="refundOverlay" class="hidden fixed inset-0 z-[100] bg-black/60 flex items-center justify-center p-4">
        <div class="bg-[var(--bg-1)] border border-[var(--line)] rounded-[var(--card-radius)] p-8 max-w-md w-full">
            <h3 class="font-serif text-2xl mb-6">Issue Refund</h3>

            <form action="${pageContext.request.contextPath}/auth/refund-rent" method="POST" class="wise-form">
                <input type="hidden" name="targetUserId" id="modalTargetUserId" value=""/>
                <input type="hidden" name="rentId" id="modalRentId" value=""/>

                <div class="wise-field">
                    <label class="wise-field-label">Amount to Refund</label>
                    <div class="relative">
                        <input type="number" step="0.01" name="amount" id="refundAmount" min="0.01" required class="wise-input pr-12"/>
                        <span class="absolute right-4 top-1/2 -translate-y-1/2 text-[var(--ink-muted)]">&euro;</span>
                    </div>
                </div>

                <div class="flex gap-4 mt-4">
                    <button type="submit" class="wise-btn wise-btn--primary flex-1 justify-center">Confirm Refund</button>
                    <button type="button" class="wise-btn wise-btn--ghost flex-1 justify-center" 
                            onclick="document.getElementById('refundOverlay').classList.add('hidden')">Cancel</button>
                </div>
            </form>
        </div>
    </div>

    <c:if test="${not empty message}">
        <div class="mt-8 p-4 bg-red-900/20 border border-red-500/50 rounded text-red-200" role="alert">
            <p class="font-bold"><c:out value="${message.message}"/></p>
            <p class="text-sm opacity-80">Code: <c:out value="${message.errorCode}"/> | <c:out value="${message.errorDetails}"/></p>
        </div>
    </c:if>
</main>

<jsp:include page="/jsp/include/footer.jsp" />
<c:import url="/jsp/include/back-to-top.jsp" />
<c:import url="/jsp/include/foot.jsp"/>
<script>
    /**
     * Handles section switching in the sidebar.
     * @param sectionId The ID of the section to show.
     */
    function showSection(sectionId) {
        // Hide all sections
        document.querySelectorAll('.wise-profile-section-content').forEach(section => {
            section.classList.add('hidden');
        });

        // Show target section
        document.getElementById('section-' + sectionId).classList.remove('hidden');

        // Update active state in sidebar
        document.querySelectorAll('.wise-profile-sidebar-btn').forEach(btn => {
            btn.classList.remove('active');
        });
        document.getElementById('btn-' + sectionId).classList.add('active');
    }

    /**
     * Enables profile editing by removing the 'readonly' attribute
     * from designated inputs and swapping the action buttons.
     */
    function enableProfileEditMode() {
        document.querySelectorAll('.wise-profile-editable-field').forEach(input => {
            input.removeAttribute('readonly');
            input.classList.add('focus:border-[var(--accent)]');
        });
        document.getElementById('view-profile-button').style.display = 'none';
        document.getElementById('edit-profile-buttons').style.display = 'flex';
    }

    /**
     * Cancels profile editing, restores the 'readonly' state,
     * and resets the input values back to their original state using JSTL.
     */
    function cancelProfileEditMode() {
        document.querySelectorAll('.wise-profile-editable-field').forEach(input => {
            input.setAttribute('readonly', 'true');
            input.classList.remove('focus:border-[var(--accent)]');
        });
        document.getElementById('name').value = "<c:out value='${AppUser.firstName}'/>";
        document.getElementById('surname').value = "<c:out value='${AppUser.lastName}'/>";

        document.getElementById('view-profile-button').style.display = 'block';
        document.getElementById('edit-profile-buttons').style.display = 'none';
    }

    /**
     * Enables password editing mode.
     */
    function enablePasswordEditMode() {
        document.querySelectorAll('.wise-profile-editable-password').forEach(input => {
            input.removeAttribute('readonly');
            input.classList.add('focus:border-[var(--accent)]');
        });
        document.getElementById('view-password-button').style.display = 'none';
        document.getElementById('edit-password-buttons').style.display = 'flex';
    }

    /**
     * Cancels password editing, restores 'readonly', and clears the typed passwords.
     */
    function cancelPasswordEditMode() {
        document.querySelectorAll('.wise-profile-editable-password').forEach(input => {
            input.setAttribute('readonly', 'true');
            input.classList.remove('focus:border-[var(--accent)]');
            input.value = ""; // Clear out any typed text for security
        });

        document.getElementById('view-password-button').style.display = 'block';
        document.getElementById('edit-password-buttons').style.display = 'none';
    }

    /**
     * Opens the Refund Modal and populates the hidden fields and max limits.
     * @param rentId The ID of the rental being refunded.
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

        document.getElementById('refundOverlay').classList.remove('hidden');
    }

</script>

<script src="<c:url value='/js/back_to_top.js'/>"></script>

</body>
</html>