<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%@ taglib uri="jakarta.tags.core" prefix="c" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>DevHub - Admin Dashboard</title>
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/header.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/footer.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/form.css">
    <link rel="stylesheet" href="<%= request.getContextPath() %>/css/dashboard.css"> <%-- Reusing dashboard styles --%>
    <link href="https://fonts.googleapis.com/css2?family=Poppins:wght@300;400;600;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.0.0-beta3/css/all.min.css">
</head>
<body>
  
    <main class="dashboard-page-main">
        <div class="container dashboard-container">
            <h2>Admin Dashboard</h2>

            <c:if test="${not empty errorMessage}">
                <p class="error-message">${errorMessage}</p>
            </c:if>
            <c:if test="${not empty successMessage}">
                <p class="success-message">${successMessage}</p>
            </c:if>

            <div class="dashboard-section">
                <h3>Manage Products</h3>
                <button class="btn btn-primary toggle-form-btn" data-form="add-product-form">Add New Product</button>
                <button class="btn btn-secondary toggle-form-btn" data-form="update-product-form">Update Existing Product</button>
                <button class="btn btn-danger toggle-form-btn" data-form="delete-product-form">Delete Product</button>

                <div id="add-product-form" class="admin-form-section" style="display: none;">
                    <h4>Add Product</h4>
                    <form action="<%= request.getContextPath() %>/admin/product" method="post">
                        <input type="hidden" name="action" value="add">
                        <div class="form-group">
                            <label for="addName">Product Name:</label>
                            <input type="text" id="addName" name="name" required>
                        </div>
                        <div class="form-group">
                            <label for="addDescription">Description:</label>
                            <textarea id="addDescription" name="description" rows="3"></textarea>
                        </div>
                        <div class="form-group">
                            <label for="addPrice">Price:</label>
                            <input type="number" id="addPrice" name="price" step="0.01" required>
                        </div>
                        <div class="form-group">
                            <label for="addRating">Rating (1-5):</label>
                            <input type="number" id="addRating" name="rating" min="1" max="5" required>
                        </div>
                        <div class="form-group">
                            <label for="addImageUrl">Image URL:</label>
                            <input type="text" id="addImageUrl" name="imageUrl" placeholder="/deviceHub/images/productX.jpg" required>
                        </div>
                        <div class="form-group">
                            <label for="addCategory">Category:</label>
                            <input type="text" id="addCategory" name="category" required>
                        </div>
                        <div class="form-group">
                            <label for="addBrand">Brand:</label>
                            <input type="text" id="addBrand" name="brand" required>
                        </div>
                        <button type="submit" class="btn btn-primary">Add Product</button>
                    </form>
                </div>

                <div id="update-product-form" class="admin-form-section" style="display: none;">
                    <h4>Update Product</h4>
                    <form action="<%= request.getContextPath() %>/admin/product" method="post">
                        <input type="hidden" name="action" value="update">
                        <div class="form-group">
                            <label for="updateId">Product ID:</label>
                            <input type="number" id="updateId" name="id" required>
                        </div>
                        <div class="form-group">
                            <label for="updateName">Product Name:</label>
                            <input type="text" id="updateName" name="name">
                        </div>
                        <div class="form-group">
                            <label for="updateDescription">Description:</label>
                            <textarea id="updateDescription" name="description" rows="3"></textarea>
                        </div>
                        <div class="form-group">
                            <label for="updatePrice">Price:</label>
                            <input type="number" id="updatePrice" name="price" step="0.01">
                        </div>
                        <div class="form-group">
                            <label for="updateRating">Rating (1-5):</label>
                            <input type="number" id="updateRating" name="rating" min="1" max="5">
                        </div>
                        <div class="form-group">
                            <label for="updateImageUrl">Image URL:</label>
                            <input type="text" id="updateImageUrl" name="imageUrl" placeholder="/deviceHub/images/productX.jpg">
                        </div>
                        <div class="form-group">
                            <label for="updateCategory">Category:</label>
                            <input type="text" id="updateCategory" name="category">
                        </div>
                        <div class="form-group">
                            <label for="updateBrand">Brand:</label>
                            <input type="text" id="updateBrand" name="brand">
                        </div>
                        <button type="submit" class="btn btn-primary">Update Product</button>
                    </form>
                </div>

                <div id="delete-product-form" class="admin-form-section" style="display: none;">
                    <h4>Delete Product</h4>
                    <form action="<%= request.getContextPath() %>/admin/product" method="post">
                        <input type="hidden" name="action" value="delete">
                        <div class="form-group">
                            <label for="deleteId">Product ID:</label>
                            <input type="number" id="deleteId" name="id" required>
                        </div>
                        <button type="submit" class="btn btn-danger">Delete Product</button>
                    </form>
                </div>
            </div>

            <div class="dashboard-section">
                <h3>All Products</h3>
                <table class="product-admin-table">
                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Name</th>
                            <th>Price</th>
                            <th>Rating</th>
                            <th>Category</th>
                            <th>Brand</th>
                            <th>Image</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="product" items="${allProducts}">
                            <tr>
                                <td><c:out value="${product.id}" /></td>
                                <td><c:out value="${product.name}" /></td>
                                <td>$<c:out value="${product.price}" /></td>
                                <td><c:out value="${product.rating}" /></td>
                                <td><c:out value="${product.category}" /></td>
                                <td><c:out value="${product.brand}" /></td>
                                <td><img src="<c:out value="${product.imageUrl}" />" alt="Product Image" width="50"></td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty allProducts}">
                            <tr><td colspan="7">No products found.</td></tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </main>

    <jsp:include page="footer.jsp" />
    <script src="<%= request.getContextPath() %>/js/cart.js"></script>
    <script>
        document.querySelectorAll('.toggle-form-btn').forEach(button => {
            button.addEventListener('click', function() {
                const targetFormId = this.dataset.form;
                document.querySelectorAll('.admin-form-section').forEach(formSection => {
                    if (formSection.id === targetFormId) {
                        formSection.style.display = formSection.style.display === 'block' ? 'none' : 'block';
                    } else {
                        formSection.style.display = 'none';
                    }
                });
            });
        });
    </script>
</body>
</html>