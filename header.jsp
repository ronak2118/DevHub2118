<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<header class="sticky-header">
    <div class="container header-content">
        <div class="logo">
            <a href="<%= request.getContextPath() %>/home">
                <img src="<%= request.getContextPath() %>/images/devicehub_logo.png" alt="DeviceHub Logo">
                <span>DevHub</span>
            </a>
        </div>
        <nav>
            <ul>
                <li><a href="<%= request.getContextPath() %>/home">Home</a></li>
                <li><a href="<%= request.getContextPath() %>/about">About</a></li>
                <li><a href="<%= request.getContextPath() %>/products">Products</a></li>
                <li><a href="#blog">Blog</a></li>
                <li><a href="#">Services</a></li>
            </ul>
        </nav>
        <div class="header-icons">
            <i class="fas fa-search"></i>
            <%-- User Profile/Login/Register --%>
            <c:if test="${empty sessionScope.user}">
                <a href="<%= request.getContextPath() %>/login" class="header-btn">Login</a>
                <a href="<%= request.getContextPath() %>/register" class="header-btn">Register</a>
            </c:if>
            <c:if test="${not empty sessionScope.user}">
                <a href="<%= request.getContextPath() %>/user/dashboard" class="user-profile-icon">
                    <i class="fas fa-user-circle"></i>
                </a>
                <a href="<%= request.getContextPath() %>/logout" class="header-btn">Logout</a>
            </c:if>

            <%-- Admin Dashboard Button (visible only if user is admin) --%>
            <c:if test="${not empty sessionScope.user && sessionScope.user.role eq 'admin'}">
                <a href="<%= request.getContextPath() %>/admin/dashboard" class="header-btn admin-btn">Admin Dashboard</a>
            </c:if>

            <a href="<%= request.getContextPath() %>/cart" class="cart-icon">
                <i class="fas fa-shopping-cart"></i>
                <span id="cart-item-count" class="cart-item-count">0</span>
            </a>
        </div>
    </div>
</header>