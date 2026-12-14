<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="dao.CartDAO" %>
<%@ page import="model.CartItem" %>
<%@ page import="model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.DecimalFormat" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shopping Cart - ShopSphere</title>
    <link rel="stylesheet" href="assets/style.css">
</head>
<body>
    <%@ include file="includes/header.jspf" %>
    
    <%
        User user = (User) session.getAttribute("user");
        if (user == null || !"USER".equals(user.getUserType())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        CartDAO cartDAO = new CartDAO();
        List<CartItem> cartItems = cartDAO.getCartItems(user.getUserId());
        double cartTotal = cartDAO.getCartTotal(user.getUserId());
        DecimalFormat df = new DecimalFormat("#,##0.00");
    %>
    
    <div class="container" style="min-height: 70vh; padding: 2rem 0;">
        <h1 style="text-align: center; margin-bottom: 2rem; color: #2d3748;">Shopping Cart</h1>
        
        <% if (cartItems.isEmpty()) { %>
            <div class="card" style="text-align: center; padding: 4rem;">
                <div style="font-size: 4rem; margin-bottom: 1rem;">🛒</div>
                <h3 style="color: #666; margin-bottom: 1rem;">Your cart is empty</h3>
                <p style="color: #888; margin-bottom: 2rem;">Looks like you haven't added any items to your cart yet.</p>
                <a href="products.jsp" class="btn btn-primary btn-lg">Continue Shopping</a>
            </div>
        <% } else { %>
            <div style="display: grid; grid-template-columns: 1fr 300px; gap: 2rem; align-items: start;">
                <!-- Cart Items -->
                <div class="card">
                    <h3 style="margin-bottom: 1.5rem; color: #2d3748;">Cart Items (<%= cartItems.size() %>)</h3>
                    
                    <% for (CartItem item : cartItems) { %>
                        <div class="cart-item">
                            <div class="cart-item-image">
                                <% if (item.getImagePath() != null && !item.getImagePath().isEmpty()) { %>
                                    <img src="<%= item.getImagePath() %>" alt="<%= item.getProductName() %>">
                                <% } else { %>
                                    <span style="font-size: 0.8rem; color: #999;">No Image</span>
                                <% } %>
                            </div>
                            
                            <div class="cart-item-details">
                                <h4 class="cart-item-name"><%= item.getProductName() %></h4>
                                <p style="color: #667eea; font-weight: 500; margin-bottom: 0.5rem;"><%= item.getBrand() %></p>
                                <p class="cart-item-price">₹<%= df.format(item.getPrice()) %> each</p>
                                
                                <div class="quantity-controls">
                                    <button class="quantity-btn" onclick="updateQuantity(<%= item.getProductId() %>, <%= item.getQuantity() - 1 %>)">-</button>
                                    <input type="number" id="cart_quantity_<%= item.getProductId() %>" class="quantity-input" 
                                           value="<%= item.getQuantity() %>" min="0" max="99" 
                                           onchange="updateCartQuantity(<%= item.getProductId() %>)">
                                    <button class="quantity-btn" onclick="updateQuantity(<%= item.getProductId() %>, <%= item.getQuantity() + 1 %>)">+</button>
                                    
                                    <span style="font-weight: 600; margin-left: 1rem; color: #2d3748;">
                                        Total: ₹<%= df.format(item.getTotalPrice()) %>
                                    </span>
                                </div>
                            </div>
                            
                            <div style="margin-left: 1rem;">
                                <a href="cart?action=remove&productId=<%= item.getProductId() %>" 
                                   class="btn btn-danger btn-sm" 
                                   onclick="return confirmAction('Remove this item from cart?')">Remove</a>
                            </div>
                        </div>
                    <% } %>
                    
                    <div style="border-top: 2px solid #e2e8f0; padding-top: 1.5rem; margin-top: 1.5rem;">
                        <form action="cart" method="POST" style="display: inline;">
                            <input type="hidden" name="action" value="clear">
                            <button type="submit" class="btn btn-secondary" onclick="return confirmAction('Clear all items from cart?')">
                                Clear Cart
                            </button>
                        </form>
                        
                        <a href="products.jsp" class="btn btn-primary" style="margin-left: 1rem;">Continue Shopping</a>
                    </div>
                </div>
                
                <!-- Order Summary -->
                <div class="card" style="position: sticky; top: 2rem;">
                    <h3 style="margin-bottom: 1.5rem; color: #2d3748;">Order Summary</h3>
                    
                    <div style="space-y: 0.5rem;">
                        <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                            <span>Subtotal:</span>
                            <span>₹<%= df.format(cartTotal) %></span>
                        </div>
                        
                        <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                            <span>Shipping:</span>
                            <span style="color: #48bb78; font-weight: 600;">FREE</span>
                        </div>
                        
                        <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                            <span>Tax:</span>
                            <span>₹0.00</span>
                        </div>
                        
                        <hr style="margin: 1rem 0; border: 1px solid #e2e8f0;">
                        
                        <div style="display: flex; justify-content: space-between; font-size: 1.2rem; font-weight: bold; color: #2d3748;">
                            <span>Total:</span>
                            <span style="color: #e53e3e;">₹<%= df.format(cartTotal) %></span>
                        </div>
                    </div>
                    
                    <a href="checkout" class="btn btn-success w-100 btn-lg" style="margin-top: 1.5rem;">
                        Proceed to Checkout
                    </a>
                    
                    <div style="text-align: center; margin-top: 1rem;">
                        <p style="font-size: 0.9rem; color: #666;">
                            🔒 Secure Checkout<br>
                            <span style="font-size: 0.8rem;">Your payment information is protected</span>
                        </p>
                    </div>
                </div>
            </div>
        <% } %>
    </div>
    
    <%@ include file="includes/footer.jspf" %>
    
    <script>
        function updateQuantity(productId, newQuantity) {
            if (newQuantity < 0) return;
            
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = 'cart';
            
            const actionInput = document.createElement('input');
            actionInput.type = 'hidden';
            actionInput.name = 'action';
            actionInput.value = 'update';
            
            const productIdInput = document.createElement('input');
            productIdInput.type = 'hidden';
            productIdInput.name = 'productId';
            productIdInput.value = productId;
            
            const quantityInput = document.createElement('input');
            quantityInput.type = 'hidden';
            quantityInput.name = 'quantity';
            quantityInput.value = newQuantity;
            
            form.appendChild(actionInput);
            form.appendChild(productIdInput);
            form.appendChild(quantityInput);
            
            document.body.appendChild(form);
            form.submit();
        }
        
        // Auto-save when quantity input changes
        let quantityTimeouts = {};
        
        function updateCartQuantity(productId) {
            const input = document.getElementById('cart_quantity_' + productId);
            const quantity = parseInt(input.value);
            
            if (isNaN(quantity) || quantity < 0) {
                input.value = 1;
                return;
            }
            
            // Clear existing timeout for this product
            if (quantityTimeouts[productId]) {
                clearTimeout(quantityTimeouts[productId]);
            }
            
            // Set new timeout to auto-update after 1 second of no changes
            quantityTimeouts[productId] = setTimeout(function() {
                updateQuantity(productId, quantity);
            }, 1000);
        }
        
        // Prevent form submission on Enter key in quantity inputs
        document.addEventListener('DOMContentLoaded', function() {
            const quantityInputs = document.querySelectorAll('.quantity-input');
            quantityInputs.forEach(function(input) {
                input.addEventListener('keypress', function(e) {
                    if (e.key === 'Enter') {
                        e.preventDefault();
                        this.blur(); // Trigger change event
                    }
                });
            });
        });
    </script>
</body>
</html>