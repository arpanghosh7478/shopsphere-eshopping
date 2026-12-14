<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Register - ShopSphere</title>
    <link rel="stylesheet" href="assets/style.css">
</head>
<body>
    <%@ include file="includes/header.jspf" %>
    
    <div class="container" style="min-height: 70vh; display: flex; align-items: center; justify-content: center; padding: 2rem 0;">
        <div class="form-container">
            <h2 style="text-align: center; margin-bottom: 2rem; color: #2d3748; font-size: 2rem;">Create Your Account</h2>
            
            <!-- Display error message -->
            <% 
                String error = (String) request.getAttribute("error");
                if (error != null) {
            %>
                <div class="alert alert-error"><%= error %></div>
            <% } %>
            
            <form action="auth" method="POST" onsubmit="return validateForm()">
                <input type="hidden" name="action" value="register">
                
                <div class="form-group">
                    <label for="fullName">Full Name</label>
                    <input type="text" id="fullName" name="fullName" class="form-control" required 
                           placeholder="Enter your full name" value="<%= request.getParameter("fullName") != null ? request.getParameter("fullName") : "" %>">
                </div>
                
                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" class="form-control" required 
                           placeholder="Enter your email" value="<%= request.getParameter("email") != null ? request.getParameter("email") : "" %>">
                </div>
                
                <div class="form-group">
                    <label for="contact">Contact Number</label>
                    <input type="tel" id="contact" name="contact" class="form-control" required 
                           placeholder="Enter 10-digit mobile number" pattern="[0-9]{10}" maxlength="10" 
                           value="<%= request.getParameter("contact") != null ? request.getParameter("contact") : "" %>">
                </div>
                
                <div class="form-group">
                    <label for="userType">Account Type</label>
                    <select id="userType" name="userType" class="form-control" required>
                        <option value="USER" <%= "USER".equals(request.getParameter("userType")) ? "selected" : "" %>>Customer</option>
                        <option value="SELLER" <%= "SELLER".equals(request.getParameter("userType")) ? "selected" : "" %>>Seller</option>
                    </select>
                </div>
                
                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" class="form-control" required 
                           placeholder="Enter password (minimum 6 characters)" minlength="6">
                    <small style="color: #666; font-size: 0.8rem;">Password must be at least 6 characters long</small>
                </div>
                
                <div class="form-group">
                    <label for="confirmPassword">Confirm Password</label>
                    <input type="password" id="confirmPassword" name="confirmPassword" class="form-control" required 
                           placeholder="Confirm your password" minlength="6">
                </div>
                
                <div class="form-group" style="margin-bottom: 2rem;">
                    <label style="display: flex; align-items: center; gap: 0.5rem; cursor: pointer;">
                        <input type="checkbox" id="agreeTerms" required style="width: auto;">
                        <span style="font-size: 0.9rem;">I agree to the <a href="#" style="color: #667eea;">Terms and Conditions</a> and <a href="#" style="color: #667eea;">Privacy Policy</a></span>
                    </label>
                </div>
                
                <button type="submit" class="btn btn-primary w-100 btn-lg">Create Account</button>
            </form>
            
            <div style="text-align: center; margin-top: 2rem;">
                <p style="color: #666;">Already have an account? <a href="login.jsp" style="color: #667eea; text-decoration: none; font-weight: 600;">Login here</a></p>
            </div>
        </div>
    </div>
    
    <%@ include file="includes/footer.jspf" %>
    
    <script>
        function validateForm() {
            const fullName = document.getElementById('fullName').value.trim();
            const email = document.getElementById('email').value.trim();
            const contact = document.getElementById('contact').value.trim();
            const password = document.getElementById('password').value;
            const confirmPassword = document.getElementById('confirmPassword').value;
            const agreeTerms = document.getElementById('agreeTerms').checked;
            
            // Full name validation
            if (fullName.length < 2) {
                alert('Please enter a valid full name');
                document.getElementById('fullName').focus();
                return false;
            }
            
            // Email validation
            const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailPattern.test(email)) {
                alert('Please enter a valid email address');
                document.getElementById('email').focus();
                return false;
            }
            
            // Contact validation
            if (!/^\d{10}$/.test(contact)) {
                alert('Please enter a valid 10-digit contact number');
                document.getElementById('contact').focus();
                return false;
            }
            
            // Password validation
            if (password.length < 6) {
                alert('Password must be at least 6 characters long');
                document.getElementById('password').focus();
                return false;
            }
            
            // Confirm password validation
            if (password !== confirmPassword) {
                alert('Passwords do not match');
                document.getElementById('confirmPassword').focus();
                return false;
            }
            
            // Terms agreement validation
            if (!agreeTerms) {
                alert('Please agree to the Terms and Conditions');
                return false;
            }
            
            return true;
        }
        
        // Real-time password match validation
        document.getElementById('confirmPassword').addEventListener('input', function() {
            const password = document.getElementById('password').value;
            const confirmPassword = this.value;
            
            if (confirmPassword && password !== confirmPassword) {
                this.style.borderColor = '#e53e3e';
            } else {
                this.style.borderColor = '#e2e8f0';
            }
        });
        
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