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
    <title>ShopSphere - Your Online Marketplace</title>
    <link rel="stylesheet" href="assets/style.css">
</head>
<body>
    <%@ include file="includes/header.jspf" %>
    
    <!-- Hero Section -->
    <section style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 4rem 0; text-align: center;">
        <div class="container">
            <h1 style="font-size: 3rem; margin-bottom: 1rem; font-weight: bold;">Welcome to ShopSphere</h1>
            <p style="font-size: 1.2rem; margin-bottom: 2rem; opacity: 0.9;">Discover amazing products at unbeatable prices</p>
            <a href="products.jsp" class="btn btn-lg" style="background: white; color: #667eea; font-weight: bold;">Shop Now</a>
        </div>
    </section>
    
    <!-- Search Section -->
    <div class="container">
        <div class="search-container">
            <form action="products.jsp" method="GET">
                <input type="hidden" name="action" value="search">
                <div style="display: flex; width: 100%;">
                    <input type="text" name="q" class="search-input" placeholder="Search for products..." value="<%= request.getParameter("q") != null ? request.getParameter("q") : "" %>">
                    <button type="submit" class="search-btn">Search</button>
                </div>
            </form>
        </div>
    </div>
    
    <!-- Featured Products Section -->
    <section class="container">
        <h2 style="text-align: center; margin: 3rem 0 2rem 0; font-size: 2.5rem; color: #2d3748;">Featured Products</h2>
        
        <%
            ProductDAO productDAO = new ProductDAO();
            List<Product> featuredProducts = productDAO.getAllProducts();
            DecimalFormat df = new DecimalFormat("#,##0.00");
            
            // Limit to first 6 products for featured section
            int maxProducts = Math.min(featuredProducts.size(), 6);
        %>
        
        <div class="products-grid">
            <% for (int i = 0; i < maxProducts; i++) { 
                Product product = featuredProducts.get(i);
            %>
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
                        <p class="product-description"><%= product.getDescription().length() > 100 ? product.getDescription().substring(0, 100) + "..." : product.getDescription() %></p>
                        
                        <% if (currentUser != null && "USER".equals(currentUser.getUserType())) { %>
                            <% if (product.getQuantity() > 0) { %>
                                <form action="cart" method="POST" style="margin-top: 1rem;">
                                    <input type="hidden" name="action" value="add">
                                    <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                    <div style="display: flex; gap: 0.5rem; margin-bottom: 1rem; align-items: center;">
                                        <label style="font-size: 0.9rem;">Qty:</label>
                                        <input type="number" name="quantity" id="quantity_<%= product.getProductId() %>" value="1" min="1" max="<%= product.getQuantity() %>" style="width: 60px; padding: 5px; border: 1px solid #ddd; border-radius: 4px;">
                                        <span style="font-size: 0.8rem; color: #666;">(<%= product.getQuantity() %> available)</span>
                                    </div>
                                    <button type="submit" class="btn btn-primary w-100" onclick="return addToCart(<%= product.getProductId() %>, <%= product.getQuantity() %>)">Add to Cart</button>
                                </form>
                            <% } else { %>
                                <p style="color: #e53e3e; font-weight: bold; text-align: center; margin-top: 1rem;">Out of Stock</p>
                            <% } %>
                        <% } else { %>
                            <div style="text-align: center; margin-top: 1rem;">
                                <a href="login.jsp" class="btn btn-primary">Login to Purchase</a>
                            </div>
                        <% } %>
                    </div>
                </div>
            <% } %>
        </div>
        
        <div style="text-align: center; margin-top: 2rem;">
            <a href="products.jsp" class="btn btn-primary btn-lg">View All Products</a>
        </div>
    </section>
    
    <!-- Features Section -->
    <section style="background: #f8f9fa; padding: 4rem 0; margin-top: 4rem;">
        <div class="container">
            <h2 style="text-align: center; margin-bottom: 3rem; font-size: 2.5rem; color: #2d3748;">Why Choose ShopSphere?</h2>
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(300px, 1fr)); gap: 2rem;">
                <div class="card" style="text-align: center;">
                    <div style="font-size: 3rem; color: #667eea; margin-bottom: 1rem;">🚚</div>
                    <h3 style="color: #2d3748; margin-bottom: 1rem;">Free Delivery</h3>
                    <p style="color: #666;">Fast and reliable delivery to your doorstep</p>
                </div>
                <div class="card" style="text-align: center;">
                    <div style="font-size: 3rem; color: #48bb78; margin-bottom: 1rem;">💯</div>
                    <h3 style="color: #2d3748; margin-bottom: 1rem;">Quality Products</h3>
                    <p style="color: #666;">Authentic products from trusted sellers</p>
                </div>
                <div class="card" style="text-align: center;">
                    <div style="font-size: 3rem; color: #ed8936; margin-bottom: 1rem;">🔒</div>
                    <h3 style="color: #2d3748; margin-bottom: 1rem;">Secure Payment</h3>
                    <p style="color: #666;">Your transactions are safe and secure</p>
                </div>
                <div class="card" style="text-align: center;">
                    <div style="font-size: 3rem; color: #e53e3e; margin-bottom: 1rem;">📞</div>
                    <h3 style="color: #2d3748; margin-bottom: 1rem;">24/7 Support</h3>
                    <p style="color: #666;">Round-the-clock customer support</p>
                </div>
            </div>
        </div>
    </section>
    
    <%@ include file="includes/footer.jspf" %>
</body>
</html> 