<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevHub - Your Smart Home Starts Here</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/header.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/footer.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/home.css">
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <main>
        <section id="hero" class="hero-section">
            <div class="hero-content">
                <h1>Manage Your Devices, Simplify Your Life.</h1>
                <p>Explore cutting-edge IoT solutions for a smarter, connected home.</p>
                <a href="<%= request.getContextPath() %>/about" class="btn btn-primary">About Us</a>
            </div>
        </section>

        <section id="about" class="about-section">
            <div class="container about-content">
                <div class="about-image">
                    <img src="<%= request.getContextPath() %>/images/about_iot.jpg" alt="About IoT Devices">
                </div>
                <div class="about-text">
                    <h2>About DevHub</h2>
                    <p>DevHub is your premier destination for all things IoT. We offer a curated selection of smart home devices, from intelligent lighting and security systems to energy-efficient sensors, all designed to make your life easier and more connected. Our mission is to empower you with the technology to create a truly smart and responsive environment.</p>
                    <p>We pride ourselves on providing high-quality products, excellent customer service, and valuable insights into the world of smart technology. Join the future of home automation with DeviceHub.</p>
                </div>
            </div>
        </section>

        <section id="products" class="product-section">
            <div class="container">
                <h2>Our Latest Products</h2>
                <div class="product-grid">
                    <c:forEach var="product" items="${products}">
                        <div class="product-card">
                            <img src="${product.imageUrl}" alt="${product.name}">
                            <h3>${product.name}</h3>
                            <p class="product-description">${product.description}</p>
                            <div class="product-rating">
                                <c:forEach begin="1" end="${product.rating}">
                                    <i class="fas fa-star filled"></i>
                                </c:forEach>
                                <c:forEach begin="${product.rating + 1}" end="5">
                                    <i class="far fa-star"></i>
                                </c:forEach>
                            </div>
                            <p class="product-price">$<c:out value="${product.price}" /></p>
                            <button class="btn btn-secondary add-to-cart-btn" data-product-id="${product.id}">Add to Cart</button>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </section>

        <section id="blog" class="blog-section">
            <div class="container">
                <h2>Latest from Our Blog</h2>
                <div class="blog-entry">
                    <div class="video-wrapper">
                        <iframe src="https://www.youtube.com/embed/dQw4w9WgXcQ" frameborder="0" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture" allowfullscreen></iframe>
                    </div>
                    <div class="blog-description">
                        <h3>Getting Started with Smart Home Automation</h3>
                        <p>Discover the simplicity of setting up your first smart home devices. This video guide walks you through the initial steps, from unboxing to connecting your devices to your network. Learn how to create routines and scenes for a truly automated experience.</p>
                        <a href="#" class="read-more">Read More <i class="fas fa-arrow-right"></i></a>
                    </div>
                </div>
            </div>
        </section>
    </main>

    <jsp:include page="footer.jsp" />

    <script src="<%= request.getContextPath() %>/js/cart.js"></script>
    <script>
        // Smooth scrolling for navigation links
        document.querySelectorAll('nav ul li a').forEach(anchor => {
            anchor.addEventListener('click', function (e) {
                const href = this.getAttribute('href');
                if (href && href.startsWith('#')) {
                    e.preventDefault();
                    document.querySelector(href).scrollIntoView({
                        behavior: 'smooth'
                    });
                }
            });
        });

        // Cookie Consent Popup (Basic implementation)
        window.onload = function() {
            if (!localStorage.getItem('cookieConsent')) {
                const consentPopup = document.createElement('div');
                consentPopup.id = 'cookie-consent-popup';
                consentPopup.innerHTML = `
                    <p>This website uses cookies to ensure you get the best experience. By continuing to use this site, you agree to our <a href="#">privacy policy</a>.</p>
                    <button id="accept-cookies-btn">Accept</button>
                `;
                document.body.appendChild(consentPopup);

                document.getElementById('accept-cookies-btn').addEventListener('click', function() {
                    localStorage.setItem('cookieConsent', 'true');
                    consentPopup.style.display = 'none';
                });
            }
        };
    </script>
</body>
</html>