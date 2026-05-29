<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <c:import url="/jsp/include/head.jsp"/>
    <title>WISE - Rent Extension</title>
    <meta name="description" content="Wise movie rental app - Extend payment page">
    <link rel="stylesheet" href="<c:url value="/css/payment_page.css"/> ">
</head>
<body class="payment-page">

<c:import url="/jsp/include/header.jsp"/>

<main class="wise-container">
    <div class="payment-wrapper">
        <div class="payment-card">

            <c:if test="${not empty message}">
                <p role="alert">
                    <c:out value="${message.message}"/><br/>
                    Code: <c:out value="${message.errorCode}"/>
                </p>
            </c:if>

            <c:if test="${not empty movie}">

                <div class="payment-summary">
                    <h1 class="payment-summary__movie">
                        <c:out value="${movie.title}"/>
                    </h1>

                    <p class="payment-summary__total">
                        €<span id="tot_price">0.00</span> total
                    </p>
                </div>

                <form action="<c:url value='/auth/extend'/>"
                      method="post"
                      class="wise-form">

                    <input type="hidden" name="movieId" value="${movie.id}"/>

                    <div class="wise-field">
                        <label class="wise-field-label" for="days">
                            <span>Number of Days</span>
                        </label>

                        <input class="wise-input"
                               type="number"
                               id="days"
                               name="days"
                               min="1"
                               max="30"
                               value="1"
                               required>
                    </div>

                    <div class="payment-info-box">
                        <div class="payment-info-row">
                            <span>Base Price</span>
                            <strong>€<c:out value="${basePrice}"/></strong>
                        </div>

                        <div class="payment-info-row">
                            <span>Total Days</span>
                            <strong id="tot_days">1</strong>
                        </div>
                    </div>

                    <div class="wise-field">
                        <label class="wise-field-label" for="cardNumber">
                            <span>Card Number</span>
                        </label>

                        <input class="wise-input"
                               type="text"
                               id="cardNumber"
                               name="cardNumber"
                               placeholder="1234 5678 9012 3456"
                               required>
                    </div>

                    <div class="wise-field-row">

                        <div class="wise-field">
                            <label class="wise-field-label" for="expiryDate">
                                <span>Expiration Date</span>
                            </label>

                            <input class="wise-input"
                                   type="text"
                                   id="expiryDate"
                                   name="expiryDate"
                                   placeholder="MM/YY"
                                   required>
                        </div>

                        <div class="wise-field">
                            <label class="wise-field-label" for="cvv">
                                <span>CVV</span>
                            </label>

                            <input class="wise-input"
                                   type="text"
                                   id="cvv"
                                   name="cvv"
                                   placeholder="•••"
                                   required>
                        </div>

                    </div>

                    <div class="payment-actions">

                        <button type="submit"
                                class="wise-btn wise-btn--primary wise-btn--lg">
                            Confirm Extension
                            <i class="fa-solid fa-arrow-right"></i>
                        </button>

                        <a href="<c:url value='/auth/movie'>
                                    <c:param name='id' value='${movie.id}'/>
                                 </c:url>"
                           class="wise-btn wise-btn--ghost wise-btn--lg">
                            Cancel
                        </a>

                    </div>

                </form>
            </c:if>

        </div>
    </div>
</main>

<script>
    document.addEventListener('DOMContentLoaded', () => {
        const daysInput = document.getElementById('days');
        const totDaysElement = document.getElementById('tot_days');
        const totPriceElement = document.getElementById('tot_price');
        const basePrice = parseFloat("${basePrice}");

        const days = parseInt(daysInput.value) || 0;
        totDaysElement.textContent = days;
        totPriceElement.textContent = (basePrice * days).toFixed(2);


        daysInput.addEventListener('input', () => {
            const days = parseInt(daysInput.value) || 0;
            totDaysElement.textContent = days;
            totPriceElement.textContent = (basePrice * days).toFixed(2);
        });
    });

</script>

<jsp:include page="/jsp/include/footer.jsp" />
<c:import url="/jsp/include/back-to-top.jsp" />
<c:import url="/jsp/include/foot.jsp"/>

<script src="<c:url value='/js/back_to_top.js'/>"></script>


</body>
</html>