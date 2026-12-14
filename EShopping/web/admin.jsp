<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="dao.*" %>
<%@ page import="model.*" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.DecimalFormat" %>
<%@ page import="java.text.SimpleDateFormat" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Admin Dashboard - ShopSphere</title>
    <link rel="stylesheet" href="assets/style.css">
</head>
<body>
    <%@ include file="includes/header.jspf" %>
    
    <%
        User user = (User) session.getAttribute("user");
        if (user == null || !"ADMIN".equals(user.getUserType())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        // Get data for dashboard
        UserDAO userDAO = new UserDAO();
        ProductDAO productDAO = new ProductDAO();
        OrderDAO orderDAO = new OrderDAO();
        
        List<User> allUsers = userDAO.getAllUsers();
        List<Product> allProducts = productDAO.getAllProducts();
        List<Order> allOrders = orderDAO.getAllOrders();
        
        DecimalFormat df = new DecimalFormat("#,##0.00");
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy");
        
        String activeTab = (String) request.getAttribute("activeTab");
        if (activeTab == null) activeTab = "dashboard";
    %>
    
    <div class="container" style="min-height: 80vh; padding: 2rem 0;">
        <h1 style="text-align: center; margin-bottom: 2rem; color: #2d3748;">Admin Dashboard</h1>
        
        <!-- Navigation Tabs -->
        <div style="display: flex; gap: 1rem; margin-bottom: 2rem; flex-wrap: wrap; justify-content: center;">
            <a href="admin.jsp" class="btn <%= "dashboard".equals(activeTab) ? "btn-primary" : "btn-secondary" %>">Dashboard</a>
            <a href="admin?action=users" class="btn <%= "users".equals(activeTab) ? "btn-primary" : "btn-secondary" %>">Users</a>
            <a href="admin?action=products" class="btn <%= "products".equals(activeTab) ? "btn-primary" : "btn-secondary" %>">Products</a>
            <a href="admin?action=orders" class="btn <%= "orders".equals(activeTab) ? "btn-primary" : "btn-secondary" %>">Orders</a>
        </div>
        
        <% if ("dashboard".equals(activeTab)) { %>
            <!-- Dashboard Overview -->
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 2rem; margin-bottom: 3rem;">
                <!-- Users Stats -->
                <div class="card" style="text-align: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;">
                    <div style="font-size: 2.5rem; margin-bottom: 0.5rem;">👥</div>
                    <h3 style="margin-bottom: 0.5rem;">Total Users</h3>
                    <p style="font-size: 2rem; font-weight: bold; margin: 0;">
                        <%= allUsers.stream().mapToInt(u -> "USER".equals(u.getUserType()) ? 1 : 0).sum() %>
                    </p>
                </div>
                
                <!-- Sellers Stats -->
                <div class="card" style="text-align: center; background: linear-gradient(135deg, #48bb78 0%, #38a169 100%); color: white;">
                    <div style="font-size: 2.5rem; margin-bottom: 0.5rem;">🏪</div>
                    <h3 style="margin-bottom: 0.5rem;">Total Sellers</h3>
                    <p style="font-size: 2rem; font-weight: bold; margin: 0;">
                        <%= allUsers.stream().mapToInt(u -> "SELLER".equals(u.getUserType()) ? 1 : 0).sum() %>
                    </p>
                </div>
                
                <!-- Products Stats -->
                <div class="card" style="text-align: center; background: linear-gradient(135deg, #ed8936 0%, #dd6b20 100%); color: white;">
                    <div style="font-size: 2.5rem; margin-bottom: 0.5rem;">📦</div>
                    <h3 style="margin-bottom: 0.5rem;">Total Products</h3>
                    <p style="font-size: 2rem; font-weight: bold; margin: 0;"><%= allProducts.size() %></p>
                </div>
                
                <!-- Orders Stats -->
                <div class="card" style="text-align: center; background: linear-gradient(135deg, #e53e3e 0%, #c53030 100%); color: white;">
                    <div style="font-size: 2.5rem; margin-bottom: 0.5rem;">🛒</div>
                    <h3 style="margin-bottom: 0.5rem;">Total Orders</h3>
                    <p style="font-size: 2rem; font-weight: bold; margin: 0;"><%= allOrders.size() %></p>
                </div>
            </div>
            
            <!-- Recent Orders -->
            <div class="card">
                <h3 style="margin-bottom: 1.5rem; color: #2d3748;">Recent Orders</h3>
                <% if (allOrders.isEmpty()) { %>
                    <p style="text-align: center; color: #666; padding: 2rem;">No orders found</p>
                <% } else { %>
                    <div style="overflow-x: auto;">
                        <table style="width: 100%; border-collapse: collapse;">
                            <thead>
                                <tr style="background: #f7fafc; border-bottom: 2px solid #e2e8f0;">
                                    <th style="padding: 12px; text-align: left; color: #4a5568;">Order ID</th>
                                    <th style="padding: 12px; text-align: left; color: #4a5568;">Date</th>
                                    <th style="padding: 12px; text-align: left; color: #4a5568;">Amount</th>
                                    <th style="padding: 12px; text-align: left; color: #4a5568;">Status</th>
                                    <th style="padding: 12px; text-align: left; color: #4a5568;">Action</th>
                                </tr>
                            </thead>
                            <tbody>
                                <% 
                                    int maxOrders = Math.min(5, allOrders.size());
                                    for (int i = 0; i < maxOrders; i++) {
                                        Order order = allOrders.get(i);
                                %>
                                    <tr style="border-bottom: 1px solid #e2e8f0;">
                                        <td style="padding: 12px; font-weight: 600;">#<%= order.getOrderId() %></td>
                                        <td style="padding: 12px; color: #666;"><%= sdf.format(order.getOrderDate()) %></td>
                                        <td style="padding: 12px; font-weight: 600; color: #e53e3e;">₹<%= df.format(order.getTotalAmount()) %></td>
                                        <td style="padding: 12px;">
                                            <span class="status-badge status-<%= order.getOrderStatus().toLowerCase() %>">
                                                <%= order.getOrderStatus() %>
                                            </span>
                                        </td>
                                        <td style="padding: 12px;">
                                            <select onchange="updateOrderStatus(<%= order.getOrderId() %>, this.value)" style="padding: 5px; border: 1px solid #ddd; border-radius: 4px;">
                                                <option value="PLACED" <%= "PLACED".equals(order.getOrderStatus()) ? "selected" : "" %>>Placed</option>
                                                <option value="PROCESSING" <%= "PROCESSING".equals(order.getOrderStatus()) ? "selected" : "" %>>Processing</option>
                                                <option value="SHIPPED" <%= "SHIPPED".equals(order.getOrderStatus()) ? "selected" : "" %>>Shipped</option>
                                                <option value="DELIVERED" <%= "DELIVERED".equals(order.getOrderStatus()) ? "selected" : "" %>>Delivered</option>
                                                <option value="CANCELLED" <%= "CANCELLED".equals(order.getOrderStatus()) ? "selected" : "" %>>Cancelled</option>
                                            </select>
                                        </td>
                                    </tr>
                                <% } %>
                            </tbody>
                        </table>
                    </div>
                <% } %>
            </div>
            
        <% } else if ("users".equals(activeTab)) { %>
            <!-- Users Management -->
            <div class="card">
                <h3 style="margin-bottom: 1.5rem; color: #2d3748;">Users Management</h3>
                <div style="overflow-x: auto;">
                    <table style="width: 100%; border-collapse: collapse;">
                        <thead>
                            <tr style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;">
                                <th style="padding: 15px; text-align: left;">User ID</th>
                                <th style="padding: 15px; text-align: left;">Name</th>
                                <th style="padding: 15px; text-align: left;">Email</th>
                                <th style="padding: 15px; text-align: left;">Type</th>
                                <th style="padding: 15px; text-align: left;">Status</th>
                                <th style="padding: 15px; text-align: left;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (User u : allUsers) { %>
                                <tr style="border-bottom: 1px solid #e2e8f0;">
                                    <td style="padding: 15px;"><%= u.getUserId() %></td>
                                    <td style="padding: 15px; font-weight: 600;"><%= u.getFullName() %></td>
                                    <td style="padding: 15px;"><%= u.getEmail() %></td>
                                    <td style="padding: 15px;">
                                        <span class="status-badge <%= u.getUserType().toLowerCase().equals("admin") ? "status-delivered" : u.getUserType().toLowerCase().equals("seller") ? "status-processing" : "status-placed" %>">
                                            <%= u.getUserType() %>
                                        </span>
                                    </td>
                                    <td style="padding: 15px;">
                                        <span class="status-badge <%= u.getStatus().toLowerCase().equals("active") ? "status-active" : "status-inactive" %>">
                                            <%= u.getStatus() %>
                                        </span>
                                    </td>
                                    <td style="padding: 15px;">
                                        <% if (!"ADMIN".equals(u.getUserType()) && u.getUserId() != user.getUserId()) { %>
                                            <% if ("ACTIVE".equals(u.getStatus())) { %>
                                                <form action="admin" method="POST" style="display: inline;">
                                                    <input type="hidden" name="action" value="updateUserStatus">
                                                    <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                                    <input type="hidden" name="status" value="INACTIVE">
                                                    <button type="submit" class="btn btn-warning btn-sm" onclick="return confirm('Deactivate this user?')">Deactivate</button>
                                                </form>
                                            <% } else { %>
                                                <form action="admin" method="POST" style="display: inline;">
                                                    <input type="hidden" name="action" value="updateUserStatus">
                                                    <input type="hidden" name="userId" value="<%= u.getUserId() %>">
                                                    <input type="hidden" name="status" value="ACTIVE">
                                                    <button type="submit" class="btn btn-success btn-sm">Activate</button>
                                                </form>
                                            <% } %>
                                        <% } else { %>
                                            <span style="color: #666; font-size: 0.9rem;">N/A</span>
                                        <% } %>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
            
        <% } else if ("products".equals(activeTab)) { %>
            <!-- Products Management -->
            <div class="card">
                <h3 style="margin-bottom: 1.5rem; color: #2d3748;">Products Management</h3>
                <div style="overflow-x: auto;">
                    <table style="width: 100%; border-collapse: collapse;">
                        <thead>
                            <tr style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;">
                                <th style="padding: 15px; text-align: left;">Product ID</th>
                                <th style="padding: 15px; text-align: left;">Name</th>
                                <th style="padding: 15px; text-align: left;">Brand</th>
                                <th style="padding: 15px; text-align: left;">Price</th>
                                <th style="padding: 15px; text-align: left;">Stock</th>
                                <th style="padding: 15px; text-align: left;">Status</th>
                                <th style="padding: 15px; text-align: left;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Product p : allProducts) { %>
                                <tr style="border-bottom: 1px solid #e2e8f0;">
                                    <td style="padding: 15px;"><%= p.getProductId() %></td>
                                    <td style="padding: 15px; font-weight: 600;"><%= p.getProductName() %></td>
                                    <td style="padding: 15px;"><%= p.getBrand() %></td>
                                    <td style="padding: 15px; font-weight: 600; color: #e53e3e;">₹<%= df.format(p.getPrice()) %></td>
                                    <td style="padding: 15px;"><%= p.getQuantity() %></td>
                                    <td style="padding: 15px;">
                                        <span class="status-badge <%= p.getStatus().toLowerCase().equals("active") ? "status-active" : "status-inactive" %>">
                                            <%= p.getStatus() %>
                                        </span>
                                    </td>
                                    <td style="padding: 15px;">
                                        <% if ("ACTIVE".equals(p.getStatus())) { %>
                                            <form action="admin" method="POST" style="display: inline;">
                                                <input type="hidden" name="action" value="updateProductStatus">
                                                <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                                <input type="hidden" name="status" value="INACTIVE">
                                                <button type="submit" class="btn btn-warning btn-sm" onclick="return confirm('Deactivate this product?')">Deactivate</button>
                                            </form>
                                        <% } else { %>
                                            <form action="admin" method="POST" style="display: inline;">
                                                <input type="hidden" name="action" value="updateProductStatus">
                                                <input type="hidden" name="productId" value="<%= p.getProductId() %>">
                                                <input type="hidden" name="status" value="ACTIVE">
                                                <button type="submit" class="btn btn-success btn-sm">Activate</button>
                                            </form>
                                        <% } %>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
            
        <% } else if ("orders".equals(activeTab)) { %>
            <!-- Orders Management -->
            <div class="card">
                <h3 style="margin-bottom: 1.5rem; color: #2d3748;">Orders Management</h3>
                <div style="overflow-x: auto;">
                    <table style="width: 100%; border-collapse: collapse;">
                        <thead>
                            <tr style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;">
                                <th style="padding: 15px; text-align: left;">Order ID</th>
                                <th style="padding: 15px; text-align: left;">Date</th>
                                <th style="padding: 15px; text-align: left;">Amount</th>
                                <th style="padding: 15px; text-align: left;">Status</th>
                                <th style="padding: 15px; text-align: left;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Order o : allOrders) { %>
                                <tr style="border-bottom: 1px solid #e2e8f0;">
                                    <td style="padding: 15px; font-weight: 600;">#<%= o.getOrderId() %></td>
                                    <td style="padding: 15px;"><%= sdf.format(o.getOrderDate()) %></td>
                                    <td style="padding: 15px; font-weight: 600; color: #e53e3e;">₹<%= df.format(o.getTotalAmount()) %></td>
                                    <td style="padding: 15px;">
                                        <span class="status-badge status-<%= o.getOrderStatus().toLowerCase() %>">
                                            <%= o.getOrderStatus() %>
                                        </span>
                                    </td>
                                    <td style="padding: 15px;">
                                        <select onchange="updateOrderStatus(<%= o.getOrderId() %>, this.value)" style="padding: 8px; border: 1px solid #ddd; border-radius: 4px; background: white;">
                                            <option value="PLACED" <%= "PLACED".equals(o.getOrderStatus()) ? "selected" : "" %>>Placed</option>
                                            <option value="PROCESSING" <%= "PROCESSING".equals(o.getOrderStatus()) ? "selected" : "" %>>Processing</option>
                                            <option value="SHIPPED" <%= "SHIPPED".equals(o.getOrderStatus()) ? "selected" : "" %>>Shipped</option>
                                            <option value="DELIVERED" <%= "DELIVERED".equals(o.getOrderStatus()) ? "selected" : "" %>>Delivered</option>
                                            <option value="CANCELLED" <%= "CANCELLED".equals(o.getOrderStatus()) ? "selected" : "" %>>Cancelled</option>
                                        </select>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        <% } %>
    </div>
    
    <%@ include file="includes/footer.jspf" %>
    
    <script>
        function updateOrderStatus(orderId, status) {
            if (confirm('Update order status to ' + status + '?')) {
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = 'admin';
                
                const actionInput = document.createElement('input');
                actionInput.type = 'hidden';
                actionInput.name = 'action';
                actionInput.value = 'updateOrderStatus';
                
                const orderIdInput = document.createElement('input');
                orderIdInput.type = 'hidden';
                orderIdInput.name = 'orderId';
                orderIdInput.value = orderId;
                
                const statusInput = document.createElement('input');
                statusInput.type = 'hidden';
                statusInput.name = 'status';
                statusInput.value = status;
                
                form.appendChild(actionInput);
                form.appendChild(orderIdInput);
                form.appendChild(statusInput);
                
                document.body.appendChild(form);
                form.submit();
            }
        }
    </script>
</body>
</html>