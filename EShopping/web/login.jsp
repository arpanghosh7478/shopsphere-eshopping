<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login - ShopSphere</title>
    <link rel="stylesheet" href="assets/style.css">
</head>
<body>
    <%@ include file="includes/header.jspf" %>
    
    <div class="container" style="min-height: 70vh; display: flex; align-items: center; justify-content: center;">
        <div class="form-container">
            <h2 style="text-align: center; margin-bottom: 2rem; color: #2d3748; font-size: 2rem;">Login to Your Account</h2>
            
            <!-- Display success message from registration -->
            <% 
                String success = (String) request.getAttribute("success");
                if (success != null) {
            %>
                <div class="alert alert-success"><%= success %></div>
            <% } %>
            
            <!-- Display error message -->
            <% 
                String error = (String) request.getAttribute("error");
                if (error != null) {
            %>
                <div class="alert alert-error"><%= error %></div>
            <% } %>
            
            <form action="auth" method="POST">
                <input type="hidden" name="action" value="login">
                
                <div class="form-group">
                    <label for="email">Email Address</label>
                    <input type="email" id="email" name="email" class="form-control" required 
                           placeholder="Enter your email" value="<%= request.getParameter("email") != null ? request.getParameter("email") : "" %>">
                </div>
                
                <div class="form-group">
                    <label for="password">Password</label>
                    <input type="password" id="password" name="password" class="form-control" required 
                           placeholder="Enter your password">
                </div>
                
                <button type="submit" class="btn btn-primary w-100 btn-lg">Login</button>
            </form>
            
            <div style="text-align: center; margin-top: 2rem;">
                <p style="color: #666;">Don't have an account? <a href="register.jsp" style="color: #667eea; text-decoration: none; font-weight: 600;">Register here</a></p>
                <p style="margin-top: 1rem;"><a href="#" onclick="alert('Please contact administrator for password recovery')" style="color: #667eea; text-decoration: none; font-size: 0.9rem;">Forgot Password?</a></p>
            </div>
            
            <!-- Demo Credentials -->
<!--            <div style="background: #f8f9fa; padding: 1.5rem; border-radius: 8px; margin-top: 2rem;">
                <h4 style="color: #2d3748; margin-bottom: 1rem; text-align: center;">Demo Credentials</h4>
                <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 1rem;">
                    <div>
                        <p style="font-weight: 600; color: #667eea; margin-bottom: 0.5rem;">Admin:</p>
                        <p style="font-size: 0.9rem; margin: 0;">Email: admin@eshop.com</p>
                        <p style="font-size: 0.9rem; margin: 0;">Password: admin123</p>
                    </div>
                    <div>
                        <p style="font-weight: 600; color: #48bb78; margin-bottom: 0.5rem;">Seller:</p>
                        <p style="font-size: 0.9rem; margin: 0;">Email: seller@eshop.com</p>
                        <p style="font-size: 0.9rem; margin: 0;">Password: admin123</p>
                    </div>
                    <div>
                        <p style="font-weight: 600; color: #ed8936; margin-bottom: 0.5rem;">Customer:</p>
                        <p style="font-size: 0.9rem; margin: 0;">Email: user@eshop.com</p>
                        <p style="font-size: 0.9rem; margin: 0;">Password: admin123</p>
                    </div>
                </div>
            </div>-->
        </div>
    </div>
    
    <%@ include file="includes/footer.jspf" %>
    
    <script>
        // Auto-fill demo credentials
        function fillDemoCredentials(email, password) {
            document.getElementById('email').value = email;
            document.getElementById('password').value = password;
        }
        
        // Add click handlers for demo credentials
        document.addEventListener('DOMContentLoaded', function() {
            const demoSections = document.querySelectorAll('[style*="grid-template-columns"] > div');
            demoSections[0].style.cursor = 'pointer';
            demoSections[1].style.cursor = 'pointer';
            demoSections[2].style.cursor = 'pointer';
            
            demoSections[0].onclick = () => fillDemoCredentials('admin@eshop.com', 'admin123');
            demoSections[1].onclick = () => fillDemoCredentials('seller@eshop.com', 'admin123');
            demoSections[2].onclick = () => fillDemoCredentials('user@eshop.com', 'admin123');
        });
    </script>
</body>
</html>