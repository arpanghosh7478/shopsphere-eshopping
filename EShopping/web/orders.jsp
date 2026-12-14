<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="dao.OrderDAO" %>
<%@ page import="model.Order" %>
<%@ page import="model.User" %>
<%@ page import="java.util.List" %>
<%@ page import="java.text.DecimalFormat" %>
<%@ page import="java.text.SimpleDateFormat" %>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>My Orders - ShopSphere</title>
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
        
        OrderDAO orderDAO = new OrderDAO();
        List<Order> orders = orderDAO.getOrdersByUser(user.getUserId());
        DecimalFormat df = new DecimalFormat("#,##0.00");
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a");
    %>
    
    <div class="container" style="min-height: 70vh; padding: 2rem 0;">
        <h1 style="text-align: center; margin-bottom: 2rem; color: #2d3748;">My Orders</h1>
        
        <% if (orders.isEmpty()) { %>
            <div class="card" style="text-align: center; padding: 4rem;">
                <div style="font-size: 4rem; margin-bottom: 1rem;">📦</div>
                <h3 style="color: #666; margin-bottom: 1rem;">No orders found</h3>
                <p style="color: #888; margin-bottom: 2rem;">You haven't placed any orders yet.</p>
                <a href="products.jsp" class="btn btn-primary btn-lg">Start Shopping</a>
            </div>
        <% } else { %>
            <div class="card">
                <div class="table" style="box-shadow: none;">
                    <table style="width: 100%; border-collapse: collapse;">
                        <thead>
                            <tr style="background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;">
                                <th style="padding: 15px; text-align: left;">Order ID</th>
                                <th style="padding: 15px; text-align: left;">Date</th>
                                <th style="padding: 15px; text-align: left;">Total Amount</th>
                                <th style="padding: 15px; text-align: left;">Status</th>
                                <th style="padding: 15px; text-align: left;">Actions</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (Order order : orders) { %>
                                <tr style="border-bottom: 1px solid #e2e8f0;">
                                    <td style="padding: 15px; font-weight: 600; color: #2d3748;">
                                        #<%= order.getOrderId() %>
                                    </td>
                                    <td style="padding: 15px; color: #666;">
                                        <%= sdf.format(order.getOrderDate()) %>
                                    </td>
                                    <td style="padding: 15px; font-weight: 600; color: #e53e3e;">
                                        ₹<%= df.format(order.getTotalAmount()) %>
                                    </td>
                                    <td style="padding: 15px;">
                                        <span class="status-badge status-<%= order.getOrderStatus().toLowerCase() %>">
                                            <%= order.getOrderStatus() %>
                                        </span>
                                    </td>
                                    <td style="padding: 15px;">
                                        <div style="display: flex; gap: 0.5rem; flex-wrap: wrap;">
                                            <button onclick="viewOrderDetails(<%= order.getOrderId() %>)" class="btn btn-primary btn-sm">
                                                View Details
                                            </button>
                                            <% if ("PLACED".equals(order.getOrderStatus()) || "PROCESSING".equals(order.getOrderStatus())) { %>
                                                <a href="orders?action=cancel&id=<%= order.getOrderId() %>" 
                                                   class="btn btn-danger btn-sm" 
                                                   onclick="return confirm('Are you sure you want to cancel this order?')">
                                                    Cancel Order
                                                </a>
                                            <% } %>
                                        </div>
                                    </td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        <% } %>
    </div>
    
    <!-- Order Details Modal -->
    <div id="orderModal" style="display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); z-index: 1000;">
        <div style="position: absolute; top: 50%; left: 50%; transform: translate(-50%, -50%); background: white; padding: 2rem; border-radius: 15px; width: 90%; max-width: 600px; max-height: 90vh; overflow-y: auto;">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem;">
                <h3 style="color: #2d3748; margin: 0;">Order Details</h3>
                <button onclick="closeOrderModal()" style="background: none; border: none; font-size: 1.5rem; cursor: pointer; color: #666;">×</button>
            </div>
            <div id="orderDetailsContent">
                <div class="loading" style="margin: 2rem auto;"></div>
            </div>
        </div>
    </div>
    
    <%@ include file="includes/footer.jspf" %>
    
    <script>
        function viewOrderDetails(orderId) {
            document.getElementById('orderModal').style.display = 'block';
            document.getElementById('orderDetailsContent').innerHTML = '<div class="loading" style="margin: 2rem auto;"></div>';
            
            // In a real application, you would fetch order details via AJAX
            // For this demo, we'll show a placeholder
            setTimeout(function() {
                document.getElementById('orderDetailsContent').innerHTML = `
                    <div style="background: #f8f9fa; padding: 1rem; border-radius: 8px; margin-bottom: 1rem;">
                        <h4 style="color: #2d3748; margin-bottom: 0.5rem;">Order #${orderId}</h4>
                        <p style="color: #666; margin: 0;">Order details would be loaded here via AJAX call to get order items, shipping address, etc.</p>
                    </div>
                    
                    <div style="margin-bottom: 1rem;">
                        <h5 style="color: #2d3748; margin-bottom: 0.5rem;">Shipping Address:</h5>
                        <p style="color: #666; margin: 0;">Address details would be shown here</p>
                    </div>
                    
                    <div style="margin-bottom: 1rem;">
                        <h5 style="color: #2d3748; margin-bottom: 0.5rem;">Order Items:</h5>
                        <p style="color: #666; margin: 0;">List of ordered items would be displayed here</p>
                    </div>
                    
                    <div style="text-align: right;">
                        <button onclick="closeOrderModal()" class="btn btn-primary">Close</button>
                    </div>
                `;
            }, 1000);
        }
        
        function closeOrderModal() {
            document.getElementById('orderModal').style.display = 'none';
        }
        
        // Close modal when clicking outside
        document.getElementById('orderModal').addEventListener('click', function(e) {
            if (e.target === this) {
                closeOrderModal();
            }
        });
    </script>
</body>
</html>