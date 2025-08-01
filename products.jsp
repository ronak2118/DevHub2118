<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevHub - All Products</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/header.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/footer.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/home.css"> <%-- Reusing general styles for sections --%>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/products.css"> <%-- Specific product page styles --%>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
</head>
<body>
    <jsp:include page="header.jsp" />

    <main>
        <section id="hero" class="hero-section">
            <div class="hero-content">
                <h1>Explore Our Full Range of Smart Devices.</h1>
                <p>Find the perfect IoT solution for every need.</p>
                <a href="<%= request.getContextPath() %>/about" class="btn btn-primary">About Us</a>
            </div>
        </section>

        <section id="product-listing" class="product-listing-section">
            <div class="container product-page-content">
                <aside class="filter-sidebar">
                    <h3>Filter Products</h3>
                    <form action="<%= request.getContextPath() %>/products" method="get">
                        <div class="filter-group">
                            <label for="search">Search:</label>
                            <input type="text" id="search" name="search" placeholder="Search by name or description" value="<c:out value="${selectedSearch}" />">
                        </div>

                        <div class="filter-group">
                            <label for="category">Category:</label>
                            <select id="category" name="category">
                                <option value="All">All Categories</option>
                                <c:forEach var="cat" items="${categories}">
                                    <option value="${cat}" <c:if test="${cat eq selectedCategory}">selected</c:if>>${cat}</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="filter-group">
                            <label for="brand">Brand:</label>
                            <select id="brand" name="brand">
                                <option value="All">All Brands</option>
                                <c:forEach var="br" items="${brands}">
                                    <option value="${br}" <c:if test="${br eq selectedBrand}">selected</c:if>>${br}</option>
                                </c:forEach>
                            </select>
                        </div>

                        <div class="filter-group">
                            <label>Price Range:</label>
                            <input type="number" id="minPrice" name="minPrice" placeholder="Min Price" step="0.01" value="<c:out value="${selectedMinPrice}" />">
                            <input type="number" id="maxPrice" name="maxPrice" placeholder="Max Price" step="0.01" value="<c:out value="${selectedMaxPrice}" />">
                        </div>

                        <div class="filter-group">
                            <label for="minRating">Minimum Rating:</label>
                            <select id="minRating" name="minRating">
                                <option value="0" <c:if test="${selectedMinRating eq '0'}">selected</c:if>>Any Rating</option>
                                <option value="5" <c:if test="${selectedMinRating eq '5'}">selected</c:if>>5 Stars</option>
                                <option value="4" <c:if test="${selectedMinRating eq '4'}">selected</c:if>>4 Stars & Up</option>
                                <option value="3" <c:if test="${selectedMinRating eq '3'}">selected</c:if>>3 Stars & Up</option>
                                <option value="2" <c:if test="${selectedMinRating eq '2'}">selected</c:if>>2 Stars & Up</option>
                                <option value="1" <c:if test="${selectedMinRating eq '1'}">selected</c:if>>1 Star & Up</option>
                            </select>
                        </div>

                        <button type="submit" class="btn btn-primary filter-btn">Apply Filters</button>
                        <button type="button" class="btn btn-secondary clear-filters-btn" onclick="window.location.href='<%= request.getContextPath() %>/products'">Clear Filters</button>
                    </form>
                </aside>

                <div class="product-grid-full">
                    <c:choose>
                        <c:when test="${not empty products}">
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
                        </c:when>
                        <c:otherwise>
                            <p class="no-products-message">No products found matching your criteria.</p>
                        </c:otherwise>
                    </c:choose>
                </div>
            </div>
        </section>
    </main>

    <jsp:include page="footer.jsp" />
    <script src="<%= request.getContextPath() %>/js/cart.js"></script>
</body>
</html>