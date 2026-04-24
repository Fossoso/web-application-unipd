<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>WISE - Payment</title>
    <style>
        .payment-form {
            margin-top: 20px;
        }

        .form-group {
            margin-bottom: 15px;
        }

        label {
            display: block;
            margin-bottom: 5px;
            font-weight: bold;
        }

        input[type="text"] {
            padding: 8px;
            width: 100%;
            max-width: 350px;
        }

        .inline-group {
            display: flex;
            gap: 10px;
            max-width: 350px;
        }

        .inline-group div {
            flex: 1;
        }
    </style>
</head>
<body>

<main>
    <c:import url="/jsp/include/header.jsp"/>
    <h1>Rent Extension</h1>
    <hr/>

    <c:if test="${not empty message}">
        <p role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/>
        </p>
    </c:if>

    <c:if test="${not empty movie}">
        <p>Movie: <c:out value="${movie.title}"/></p>

        <form action="<c:url value="/auth/extend"/>" method="post" class="payment-form">
            <div style="display: flex; width: 100%; gap: 20px;">
                <div style="max-width: 60%">
                    <input type="hidden" name="movieId" value="${movie.id}"/>
                    <div class="form-group">
                        <label for="days">Number of Days</label>
                        <input type="number" id="days" name="days" min="1" max="30" value="1" required>
                    </div>
                    <div class="form-group">
                        <label for="cardNumber">Card Number</label>
                        <input type="text" id="cardNumber" name="cardNumber" required>
                    </div>

                    <div class="inline-group">
                        <div class="form-group">
                            <label for="expiryDate">Expiration Date</label>
                            <input type="text" id="expiryDate" name="expiryDate" placeholder="MM/YY" required>
                        </div>
                        <div class="form-group">
                            <label for="cvv">CVV</label>
                            <input type="text" id="cvv" name="cvv" required>
                        </div>
                    </div>
                </div>
                <div style="max-width: 35%">
                    <p>Base Price: &euro;<b><c:out value="${basePrice}"/></b></p>
                    <p>Number of Days: <b id="tot_days">0</b></p>
                    <p>Total Price: &euro;<b id="tot_price">0</b></p>
                </div>
            </div>
            <br/>
            <button type="submit">Confirm Payment</button>
        </form>
    </c:if>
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

<c:import url="/jsp/include/foot.jsp"/>
</body>
</html>