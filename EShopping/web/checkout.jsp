<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="model.CartItem" %>
<%@ page import="model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.DecimalFormat" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Checkout - ShopSphere</title>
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
        
        List<CartItem> cartItems = (List<CartItem>) request.getAttribute("cartItems");
        Double cartTotal = (Double) request.getAttribute("cartTotal");
        DecimalFormat df = new DecimalFormat("#,##0.00");
        
        if (cartItems == null || cartItems.isEmpty()) {
            response.sendRedirect("cart.jsp");
            return;
        }
    %>
    
    <div class="container" style="min-height: 70vh; padding: 2rem 0;">
        <h1 style="text-align: center; margin-bottom: 2rem; color: #2d3748;">Checkout</h1>
        
        <!-- Display error message -->
        <% 
            String error = (String) request.getAttribute("error");
            if (error != null) {
        %>
            <div class="alert alert-error"><%= error %></div>
        <% } %>
        
        <div style="display: grid; grid-template-columns: 1fr 400px; gap: 2rem; align-items: start;">
            <!-- Checkout Form -->
            <div class="card">
                <h3 style="margin-bottom: 1.5rem; color: #2d3748;">Delivery Information</h3>
                
                <form action="checkout" method="POST" onsubmit="return validateCheckoutForm()">
                    <div class="form-group">
                        <label for="customerName">Full Name</label>
                        <input type="text" id="customerName" name="customerName" class="form-control" 
                               value="<%= user.getFullName() %>" required>
                    </div>
                    
                    <div class="form-group">
                        <label for="contact">Contact Number</label>
                        <input type="tel" id="contact" name="contact" class="form-control" 
                               value="<%= user.getContact() %>" pattern="[0-9]{10}" required>
                    </div>
                    
                    <div class="form-group">
                        <label for="shippingAddress">Shipping Address</label>
                        <textarea id="shippingAddress" name="shippingAddress" class="form-control" 
                                  rows="4" required placeholder="Enter your complete delivery address including street, city, state, and PIN code"></textarea>
                    </div>
                    
                    <div class="form-group">
                        <h4 style="color: #2d3748; margin-bottom: 1rem;">Payment Method</h4>
                        <div style="padding: 1rem; border: 2px solid #e2e8f0; border-radius: 8px; background: #f8f9fa;">
                            <label style="display: flex; align-items: center; gap: 0.5rem; cursor: pointer;">
                                <input type="radio" name="paymentMethod" value="COD" checked style="width: auto;">
                                <span style="font-weight: 600;">💰 Cash on Delivery (COD)</span>
                            </label>
                            <p style="font-size: 0.9rem; color: #666; margin: 0.5rem 0 0 1.5rem;">
                                Pay when your order is delivered to your doorstep
                            </p>
                        </div>
                    </div>
                    
                    <div class="form-group" style="margin-bottom: 2rem;">
                        <label style="display: flex; align-items: center; gap: 0.5rem; cursor: pointer;">
                            <input type="checkbox" id="agreeTerms" required style="width: auto;">
                            <span style="font-size: 0.9rem;">I agree to the <a href="#" style="color: #667eea;">Terms and Conditions</a> and confirm the order details</span>
                        </label>
                    </div>
                    
                    <div style="display: flex; gap: 1rem;">
                        <a href="cart.jsp" class="btn btn-secondary" style="flex: 1;">Back to Cart</a>
                        <button type="submit" class="btn btn-success" style="flex: 2;">Confirm Order</button>
                    </div>
                </form>
            </div>
            
            <!-- Order Summary -->
            <div class="card" style="position: sticky; top: 2rem;">
                <h3 style="margin-bottom: 1.5rem; color: #2d3748;">Order Summary</h3>
                
                <!-- Order Items -->
                <div style="max-height: 300px; overflow-y: auto; margin-bottom: 1rem;">
                    <% for (CartItem item : cartItems) { %>
                        <div style="display: flex; align-items: center; gap: 1rem; padding: 0.75rem 0; border-bottom: 1px solid #e2e8f0;">
                            <div style="width: 50px; height: 50px; background: #f7fafc; border-radius: 6px; display: flex; align-items: center; justify-content: center; flex-shrink: 0;">
                                <% if (item.getImagePath() != null && !item.getImagePath().isEmpty()) { %>
                                    <img src="<%= item.getImagePath() %>" alt="<%= item.getProductName() %>" style="width: 100%; height: 100%; object-fit: cover; border-radius: 6px;">
                                <% } else { %>
                                    <span style="font-size: 0.7rem; color: #999;">No Image</span>
                                <% } %>
                            </div>
                            <div style="flex: 1; min-width: 0;">
                                <h5 style="font-size: 0.9rem; margin: 0; color: #2d3748; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;">
                                    <%= item.getProductName() %>
                                </h5>
                                <p style="font-size: 0.8rem; color: #666; margin: 0.25rem 0;">
                                    Qty: <%= item.getQuantity() %> × ₹<%= df.format(item.getPrice()) %>
                                </p>
                                <p style="font-size: 0.9rem; font-weight: 600; color: #2d3748; margin: 0;">
                                    ₹<%= df.format(item.getTotalPrice()) %>
                                </p>
                            </div>
                        </div>
                    <% } %>
                </div>
                
                <!-- Pricing Summary -->
                <div style="space-y: 0.5rem;">
                    <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                        <span>Subtotal (<%= cartItems.size() %> items):</span>
                        <span>₹<%= df.format(cartTotal) %></span>
                    </div>
                    
                    <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                        <span>Delivery Charges:</span>
                        <span style="color: #48bb78; font-weight: 600;">FREE</span>
                    </div>
                    
                    <div style="display: flex; justify-content: space-between; margin-bottom: 0.5rem;">
                        <span>Tax & Fees:</span>
                        <span>₹0.00</span>
                    </div>
                    
                    <hr style="margin: 1rem 0; border: 1px solid #e2e8f0;">
                    
                    <div style="display: flex; justify-content: space-between; font-size: 1.3rem; font-weight: bold; color: #2d3748;">
                        <span>Total Amount:</span>
                        <span style="color: #e53e3e;">₹<%= df.format(cartTotal) %></span>
                    </div>
                </div>
                
                <div style="background: linear-gradient(135deg, #c6f6d5 0%, #9ae6b4 100%); padding: 1rem; border-radius: 8px; margin-top: 1.5rem; text-align: center;">
                    <p style="font-size: 0.9rem; color: #22543d; margin: 0; font-weight: 600;">
                        🎉 You're saving ₹0.00 on delivery!
                    </p>
                </div>
            </div>
        </div>
    </div>
    
    <%@ include file="includes/footer.jspf" %>
    
    <script>
        function validateCheckoutForm() {
            const customerName = document.getElementById('customerName').value.trim();
            const contact = document.getElementById('contact').value.trim();
            const shippingAddress = document.getElementById('shippingAddress').value.trim();
            const agreeTerms = document.getElementById('agreeTerms').checked;
            
            // Name validation
            if (customerName.length < 2) {
                alert('Please enter a valid full name');
                document.getElementById('customerName').focus();
                return false;
            }
            
            // Contact validation
            if (!/^\d{10}$/.test(contact)) {
                alert('Please enter a valid 10-digit contact number');
                document.getElementById('contact').focus();
                return false;
            }
            
            // Address validation
            if (shippingAddress.length < 10) {
                alert('Please enter a complete shipping address');
                document.getElementById('shippingAddress').focus();
                return false;
            }
            
            // Terms agreement validation
            if (!agreeTerms) {
                alert('Please agree to the Terms and Conditions');
                return false;
            }
            
            // Confirm order
            if (!confirm('Are you sure you want to place this order?')) {
                return false;
            }
            
            return true;
        }
        
        // Contact number input formatting
        document.getElementById('contact').addEventListener('input', function() {
            // Remove any non-digit characters
            this.value = this.value.replace(/\D/g, '');
            
            // Limit to 10 digits
            if (this.value.length > 10) {
                this.value = this.value.slice(0, 10);
            }
        });
    </script>
</body>
</html>