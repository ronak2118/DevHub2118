<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevHub - Checkout</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/header.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/footer.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/form.css"> <%-- Reusing form styles --%>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/checkout.css"> <%-- Specific checkout styles --%>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <main class="checkout-page-main">
        <div class="container checkout-container">
            <h2>Checkout</h2>
            <c:if test="${not empty errorMessage}">
                <p class="error-message">${errorMessage}</p>
            </c:if>
            <c:if test="${not empty successMessage}">
                <p class="success-message">${successMessage}</p>
            </c:if>

            <form action="<%= request.getContextPath() %>/checkout" method="post">
                <div class="checkout-section">
                    <h3>1. Shipping Information</h3>
                    <div class="form-group">
                        <label for="fullName">Full Name:</label>
                        <input type="text" id="fullName" name="fullName" required
                               value="<c:out value="${not empty sessionScope.user ? sessionScope.user.username : param.fullName}" />">
                    </div>
                    <div class="form-group">
                        <label for="email">Email:</label>
                        <input type="email" id="email" name="email" required
                               value="<c:out value="${not empty sessionScope.user ? sessionScope.user.email : param.email}" />">
                    </div>
                    <div class="form-group">
                        <label for="address">Address:</label>
                        <input type="text" id="address" name="address" required value="<c:out value="${param.address}" />">
                    </div>
                    <div class="form-group">
                        <label for="city">City:</label>
                        <input type="text" id="city" name="city" required value="<c:out value="${param.city}" />">
                    </div>
                    <div class="form-group">
                        <label for="zipCode">Zip Code:</label>
                        <input type="text" id="zipCode" name="zipCode" required value="<c:out value="${param.zipCode}" />">
                    </div>
                </div>

                <div class="checkout-section">
                    <h3>2. Payment Information</h3>
                    <div class="form-group">
                        <label for="cardNumber">Card Number:</label>
                        <input type="text" id="cardNumber" name="cardNumber" placeholder="XXXX XXXX XXXX XXXX" required>
                    </div>
                    <div class="form-group">
                        <label for="expiryDate">Expiry Date (MM/YY):</label>
                        <input type="text" id="expiryDate" name="expiryDate" placeholder="MM/YY" required>
                    </div>
                    <div class="form-group">
                        <label for="cvv">CVV:</label>
                        <input type="text" id="cvv" name="cvv" placeholder="XXX" required>
                    </div>
                </div>

                <div class="checkout-summary">
                    <h3>Order Summary</h3>
                    <div class="summary-items">
                        <c:forEach var="item" items="${cartItems}">
                            <p>${item.product.name} x ${item.quantity} - $<c:out value="${item.product.price * item.quantity}" /></p>
                        </c:forEach>
                    </div>
                    <p class="summary-total">Total: $<span id="checkout-total-price"><c:out value="${cartTotal}" /></span></p>
                </div>

                <button type="submit" class="btn btn-primary proceed-btn">Proceed to Payment</button>
            </form>
        </div>
    </main>

    <jsp:include page="footer.jsp" />
    <script src="<%= request.getContextPath() %>/js/cart.js"></script>
</body>
</html>