<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>WISE - Payment</title>
    <link rel="stylesheet" href="<c:url value="/css/payment_page.css"/> ">
</head>
<body class="payment-page">

<c:import url="/jsp/include/header.jsp"/>

<header class="catalog-header">
    <h1 class="wd-title">Payment</h1>
</header>
<main class="wise-container" >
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
                    <p class="payment-summary__movie"><c:out value="${movie.title}"/></p>
                    <p class="payment-summary__total"><c:out value="${total}"/>€ total</p>
                </div>

                <form action="<c:url value="/auth/payment"/>" method="post" class="wise-form">

                    <input type="hidden" name="movieId" value="${movie.id}"/>
                    <input type="hidden" name="total" value="${total}"/>
                    <input type="hidden" name="days" value="${days}"/>

                    <div class="wise-field">
                        <label class="wise-field-label" for="cardNumber">
                            <span>Card Number</span>
                        </label>
                        <input class="wise-input" type="text" id="cardNumber"
                               name="cardNumber" placeholder="1234 5678 9012 3456" required>
                    </div>

                    <div class="wise-field-row">
                        <div class="wise-field">
                            <label class="wise-field-label" for="expiryDate">
                                <span>Expiration Date</span>
                            </label>
                            <input class="wise-input" type="text" id="expiryDate"
                                   name="expiryDate" placeholder="MM/YY" required>
                        </div>
                        <div class="wise-field">
                            <label class="wise-field-label" for="cvv">
                                <span>CVV</span>
                            </label>
                            <input class="wise-input" type="text" id="cvv"
                                   name="cvv" placeholder="•••" required>
                        </div>
                    </div>

                    <div class="payment-actions">
                        <button type="submit"
                                class="wise-btn wise-btn--primary wise-btn--lg">
                            Confirm Payment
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

<c:import url="/jsp/include/foot.jsp"/>
<jsp:include page="/jsp/include/footer.jsp" />
</body>
</html>