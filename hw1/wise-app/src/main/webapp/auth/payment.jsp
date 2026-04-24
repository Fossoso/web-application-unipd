<%@ page contentType="text/html;charset=UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <c:import url="/jsp/include/head.jsp"/>
    <title>WISE - Payment</title>
    <style>
        .payment-form { margin-top: 20px; }
        .form-group { margin-bottom: 15px; }
        label { display: block; margin-bottom: 5px; font-weight: bold; }
        input[type="text"] { padding: 8px; width: 100%; max-width: 350px; }
        .inline-group { display: flex; gap: 10px; max-width: 350px; }
        .inline-group div { flex: 1; }
    </style>
</head>
<body>

<main>
    <c:import url="/jsp/include/header.jsp"/>
    <h1>Payment</h1>
    <hr/>

    <c:if test="${not empty message}">
        <p role="alert">
            <c:out value="${message.message}"/><br/>
            Code: <c:out value="${message.errorCode}"/>
        </p>
    </c:if>

    <c:if test="${not empty movie}">
        <p>Movie: <c:out value="${movie.title}"/></p>
        <p>Total: <c:out value="${total}"/>€</p>

        <form action="<c:url value="/auth/payment"/>" method="post" class="payment-form">

            <input type="hidden" name="movieId" value="${movie.id}"/>
            <input type="hidden" name="total" value="${total}"/>
            <input type="hidden" name="days" value="${days}"/>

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

            <br/>
            <button type="submit">Confirm Payment</button>
        </form>
    </c:if>
</main>
<c:import url="/jsp/include/foot.jsp"/>
</body>
</html>