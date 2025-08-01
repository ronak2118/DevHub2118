<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevHub - User Dashboard</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/header.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/footer.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/form.css"> <%-- Reusing form styles --%>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/dashboard.css"> <%-- Specific dashboard styles --%>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <main class="dashboard-page-main">
        <div class="container dashboard-container">
            <h2>Welcome, <c:out value="${sessionScope.user.username}" />!</h2>

            <c:if test="${not empty errorMessage}">
                <p class="error-message">${errorMessage}</p>
            </c:if>
            <c:if test="${not empty successMessage}">
                <p class="success-message">${successMessage}</p>
            </c:if>

            <div class="dashboard-section">
                <h3>Your Profile Information</h3>
                <form action="<%= request.getContextPath() %>/user/update" method="post">
                    <div class="form-group">
                        <label for="username">Username:</label>
                        <input type="text" id="username" name="username" value="<c:out value="${sessionScope.user.username}" />" required>
                    </div>
                    <div class="form-group">
                        <label for="email">Email:</label>
                        <input type="email" id="email" name="email" value="<c:out value="${sessionScope.user.email}" />" required>
                    </div>
                    <%-- Password is not displayed, but can be updated --%>
                    <div class="form-group">
                        <label for="newPassword">New Password (optional):</label>
                        <input type="password" id="newPassword" name="newPassword">
                    </div>
                    <div class="form-group">
                        <label for="confirmNewPassword">Confirm New Password:</label>
                        <input type="password" id="confirmNewPassword" name="confirmNewPassword">
                    </div>
                    <button type="submit" class="btn btn-primary">Update Profile</button>
                </form>
            </div>

            <div class="dashboard-section">
                <h3>Your Orders</h3>
                <c:choose>
                    <c:when test="${not empty userOrders}">
                        <div class="order-list">
                            <c:forEach var="order" items="${userOrders}">
                                <div class="order-item">
                                    <h4>Order ID: <c:out value="${order.id}" /></h4>
                                    <p>Order Date: <c:out value="${order.orderDate}" /></p>
                                    <p>Total Amount: $<c:out value="${order.totalAmount}" /></p>
                                    <p>Status: <c:out value="${order.status}" /></p>
                                    <div class="order-products">
                                        <h5>Products:</h5>
                                        <ul>
                                            <c:forEach var="orderItem" items="${order.orderItems}">
                                                <li><c:out value="${orderItem.productName}" /> x <c:out value="${orderItem.quantity}" /> ($<c:out value="${orderItem.priceAtPurchase}" /> each)</li>
                                            </c:forEach>
                                        </ul>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <p>You have no past orders.</p>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </main>

    <jsp:include page="footer.jsp" />
    <script src="<%= request.getContextPath() %>/js/cart.js"></script>
</body>
</html>