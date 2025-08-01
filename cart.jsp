<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevHub - Your Cart</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/header.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/footer.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/home.css"> <%-- For general button styles etc. --%>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/cart.css"> <%-- Specific cart styles --%>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <main class="cart-page-main">
        <div class="container">
            <h2>Your Shopping Cart</h2>
            <c:choose>
                <c:when test="${empty cartItems}">
                    <p class="empty-cart-message">Your cart is empty. <a href="<%= request.getContextPath() %>/products">Start shopping now!</a></p>
                </c:when>
                <c:otherwise>
                    <div class="cart-items-container">
                        <c:forEach var="item" items="${cartItems}">
                            <div class="cart-item">
                                <img src="${item.product.imageUrl}" alt="${item.product.name}" class="cart-item-image">
                                <div class="cart-item-details">
                                    <h3>${item.product.name}</h3>
                                    <p class="cart-item-price">$<c:out value="${item.product.price}" /></p>
                                </div>
                                <div class="cart-item-quantity-control">
                                    <button class="quantity-btn decrease-quantity" data-product-id="${item.product.id}">-</button>
                                    <span class="quantity-display">${item.quantity}</span>
                                    <button class="quantity-btn increase-quantity" data-product-id="${item.product.id}">+</button>
                                </div>
                                <div class="cart-item-total">
                                    $<c:out value="${item.product.price * item.quantity}" />
                                </div>
                                <button class="delete-item-btn" data-product-id="${item.product.id}"><i class="fas fa-trash"></i></button>
                            </div>
                        </c:forEach>
                    </div>

                    <div class="cart-summary">
                        <div class="total-price">
                            Total: $<span id="cart-total-price"><c:out value="${cartTotal}" /></span>
                        </div>
                        <div class="cart-actions">
                            <button class="btn btn-secondary clear-cart-btn">Clear Cart</button>
                            <a href="<%= request.getContextPath() %>/checkout" class="btn btn-primary checkout-btn">Proceed to Checkout</a>
                        </div>
                    </div>
                </c:otherwise>
            </c:choose>
        </div>
    </main>

    <jsp:include page="footer.jsp" />
    <script src="<%= request.getContextPath() %>/js/cart.js"></script>
</body>
</html>