<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="dao.ProductDAO" %>
<%@ page import="model.Product" %>
<%@ page import="model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.DecimalFormat" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Products - ShopSphere</title>
    <link rel="stylesheet" href="assets/style.css">
</head>
<body>
    <%@ include file="includes/header.jspf" %>
    
    <%
        User user = (User) session.getAttribute("user");
        ProductDAO productDAO = new ProductDAO();
        List<Product> products;
        String searchQuery = request.getParameter("q");
        String action = request.getParameter("action");
        boolean isSellerView = "seller".equals(action) || request.getAttribute("isSellerView") != null;
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        if (isSellerView && user != null && "SELLER".equals(user.getUserType())) {
            products = productDAO.getProductsBySeller(user.getUserId());
        } else if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            products = productDAO.searchProducts(searchQuery.trim());
        } else {
            products = productDAO.getAllProducts();
        }
    %>
    
    <div class="container">
        <% if (isSellerView && user != null && "SELLER".equals(user.getUserType())) { %>
            <!-- Seller View Header -->
            <div style="display: flex; justify-content: space-between; align-items: center; margin: 2rem 0;">
                <h1 style="color: #2d3748;">My Products</h1>
                <button onclick="showAddProductModal()" class="btn btn-primary">Add New Product</button>
            </div>
        <% } else { %>
            <!-- Search Section -->
            <div class="search-container">
                <form action="products.jsp" method="GET">
                    <input type="hidden" name="action" value="search">
                    <div style="display: flex; width: 100%;">
                        <input type="text" name="q" class="search-input" placeholder="Search for products..." value="<%= searchQuery != null ? searchQuery : "" %>">
                        <button type="submit" class="search-btn">Search</button>
                    </div>
                </form>
            </div>
            
            <h1 style="text-align: center; margin: 2rem 0; color: #2d3748;">
                <% if (searchQuery != null && !searchQuery.trim().isEmpty()) { %>
                    Search Results for "<%= searchQuery %>"
                <% } else { %>
                    All Products
                <% } %>
            </h1>
        <% } %>
        
        <% if (products.isEmpty()) { %>
            <div class="card" style="text-align: center; padding: 4rem;">
                <h3 style="color: #666; margin-bottom: 1rem;">
                    <% if (isSellerView) { %>
                        No products found. Add your first product!
                    <% } else if (searchQuery != null) { %>
                        No products found for your search.
                    <% } else { %>
                        No products available at the moment.
                    <% } %>
                </h3>
                <% if (!isSellerView) { %>
                    <a href="products.jsp" class="btn btn-primary">View All Products</a>
                <% } %>
            </div>
        <% } else { %>
            <!-- Products Grid -->
            <div class="products-grid">
                <% for (Product product : products) { %>
                    <div class="product-card">
               
                            <div class="product-image">
                              <img src="<%= request.getContextPath() + "/" + product.getImagePath() %>" 
                              alt="<%= product.getProductName() %>" 
                             style="width: 100%; height: 200px; object-fit: cover; border-radius: 8px;"
                             onerror="this.src='https://via.placeholder.com/300x200/cccccc/000000?text=No+Image';">
                           </div>

                            
                        <div class="product-info">
                            <h3 class="product-name"><%= product.getProductName() %></h3>
                            <p class="product-brand"><%= product.getBrand() %></p>
                            <p class="product-price">₹<%= df.format(product.getPrice()) %></p>
                            <p class="product-description">
                                <%= product.getDescription().length() > 100 ? 
                                    product.getDescription().substring(0, 100) + "..." : 
                                    product.getDescription() %>
                            </p>
                            
                            <% if (isSellerView) { %>
                                <!-- Seller Actions -->
                                <div style="margin-top: 1rem;">
                                    <p style="margin-bottom: 0.5rem;"><strong>Stock:</strong> <%= product.getQuantity() %></p>
                                    <p style="margin-bottom: 1rem;"><strong>Status:</strong> 
                                        <span class="status-badge <%= product.getStatus().toLowerCase().equals("active") ? "status-active" : "status-inactive" %>">
                                            <%= product.getStatus() %>
                                        </span>
                                    </p>
                                    <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
                                        <button onclick="editProduct(<%= product.getProductId() %>)" class="btn btn-secondary btn-sm">Edit</button>
                                        <% if ("ACTIVE".equals(product.getStatus())) { %>
                                            <form action="products" method="POST" style="display: inline;">
                                                <input type="hidden" name="action" value="updateStatus">
                                                <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                                <input type="hidden" name="status" value="INACTIVE">
                                                <button type="submit" class="btn btn-warning btn-sm" onclick="return confirm('Deactivate this product?')">Deactivate</button>
                                            </form>
                                        <% } else { %>
                                            <form action="products" method="POST" style="display: inline;">
                                                <input type="hidden" name="action" value="updateStatus">
                                                <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                                <input type="hidden" name="status" value="ACTIVE">
                                                <button type="submit" class="btn btn-success btn-sm">Activate</button>
                                            </form>
                                        <% } %>
                                    </div>
                                </div>
                            <% } else if (user != null && "USER".equals(user.getUserType())) { %>
                                <!-- Customer Actions -->
                                <% if ("ACTIVE".equals(product.getStatus()) && product.getQuantity() > 0) { %>
                                    <form action="cart" method="POST" style="margin-top: 1rem;">
                                        <input type="hidden" name="action" value="add">
                                        <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                        <div style="display: flex; gap: 0.5rem; margin-bottom: 1rem; align-items: center;">
                                            <label style="font-size: 0.9rem;">Qty:</label>
                                            <input type="number" name="quantity" id="quantity_<%= product.getProductId() %>" 
                                                   value="1" min="1" max="<%= product.getQuantity() %>" 
                                                   style="width: 60px; padding: 5px; border: 1px solid #ddd; border-radius: 4px;">
                                            <span style="font-size: 0.8rem; color: #666;">(<%= product.getQuantity() %> available)</span>
                                        </div>
                                        <button type="submit" class="btn btn-primary w-100" onclick="return addToCart(<%= product.getProductId() %>, <%= product.getQuantity() %>)">Add to Cart</button>
                                    </form>
                                <% } else if ("ACTIVE".equals(product.getStatus())) { %>
                                    <p style="color: #e53e3e; font-weight: bold; text-align: center; margin-top: 1rem;">Out of Stock</p>
                                <% } else { %>
                                    <p style="color: #666; font-weight: bold; text-align: center; margin-top: 1rem;">Not Available</p>
                                <% } %>
                            <% } else { %>
                                <!-- Not logged in -->
                                <div style="text-align: center; margin-top: 1rem;">
                                    <a href="login.jsp" class="btn btn-primary">Login to Purchase</a>
                                </div>
                            <% } %>
                        </div>
                    </div>
                <% } %>
            </div>
        <% } %>
    </div>
    
    <% if (isSellerView && user != null && "SELLER".equals(user.getUserType())) { %>
        <!-- Add Product Modal -->
        <div id="addProductModal" style="display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); z-index: 1000;">
            <div style="position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); background: white; padding: 2rem; border-radius: 15px; width: 90%; max-width: 500px; max-height: 90vh; overflow-y: auto;">
                <h3 style="margin-bottom: 1.5rem; text-align: center; color: #2d3748;">Add New Product</h3>
                <form action="products" method="POST" enctype="multipart/form-data">
                    <input type="hidden" name="action" value="add">
                    
                    <div class="form-group">
                        <label for="productName">Product Name</label>
                        <input type="text" id="productName" name="productName" class="form-control" required>
                    </div>
                    
                    <div class="form-group">
                        <label for="brand">Brand</label>
                        <input type="text" id="brand" name="brand" class="form-control" required>
                    </div>
                    
                    <div style="display: grid; grid-template-columns: 1fr 1fr; gap: 1rem;">
                        <div class="form-group">
                            <label for="price">Price (₹)</label>
                            <input type="number" id="price" name="price" class="form-control" min="0" step="0.01" required>
                        </div>
                        
                        <div class="form-group">
                            <label for="quantity">Quantity</label>
                            <input type="number" id="quantity" name="quantity" class="form-control" min="0" required>
                        </div>
                    </div>
                    
                    <div class="form-group">
                        <label for="description">Description</label>
                        <textarea id="description" name="description" class="form-control" rows="3" required></textarea>
                    </div>
                    
                    <div class="form-group">
                        <label for="productImage">Product Image</label>
                        <input type="file" id="productImage" name="productImage" class="form-control" accept="image/*">
                    </div>

                    <div style="display: flex; gap: 1rem; justify-content: flex-end;">
                        <button type="button" onclick="hideAddProductModal()" class="btn btn-secondary">Cancel</button>
                        <button type="submit" class="btn btn-primary">Add Product</button>
                    </div>
                </form>
            </div>
        </div>
    <% } %>
    
    <%@ include file="includes/footer.jspf" %>
    
    <script>
        function showAddProductModal() {
            document.getElementById('addProductModal').style.display = 'block';
        }
        
        function hideAddProductModal() {
            document.getElementById('addProductModal').style.display = 'none';
        }
        
        function editProduct(productId) {
            // For simplicity, redirect to a separate edit page or show edit modal
            alert('Edit functionality - Product ID: ' + productId + '\nThis would open an edit form with current product details.');
        }
        
        // Close modal when clicking outside
        document.getElementById('addProductModal')?.addEventListener('click', function(e) {
            if (e.target === this) {
                hideAddProductModal();
            }
        });
    </script>
</body>
</html>
