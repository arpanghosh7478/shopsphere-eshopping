package web;

import dao.UserDAO;
import dao.ProductDAO;
import dao.OrderDAO;
import model.User;
import model.Product;
import model.Order;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/admin")
public class AdminServlet extends HttpServlet {
    private UserDAO userDAO = new UserDAO();
    private ProductDAO productDAO = new ProductDAO();
    private OrderDAO orderDAO = new OrderDAO();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !"ADMIN".equals(user.getUserType())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("users".equals(action)) {
            handleViewUsers(request, response);
        } else if ("products".equals(action)) {
            handleViewProducts(request, response);
        } else if ("orders".equals(action)) {
            handleViewOrders(request, response);
        } else {
            handleDashboard(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !"ADMIN".equals(user.getUserType())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("updateUserStatus".equals(action)) {
            handleUpdateUserStatus(request, response);
        } else if ("updateProductStatus".equals(action)) {
            handleUpdateProductStatus(request, response);
        } else if ("updateOrderStatus".equals(action)) {
            handleUpdateOrderStatus(request, response);
        } else {
            response.sendRedirect("admin.jsp");
        }
    }
    
    private void handleDashboard(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Get summary statistics
        List<User> allUsers = userDAO.getAllUsers();
        List<Product> allProducts = productDAO.getAllProducts();
        List<Order> allOrders = orderDAO.getAllOrders();
        
        // Count statistics
        int totalUsers = 0;
        int totalSellers = 0;
        int activeUsers = 0;
        
        for (User u : allUsers) {
            if ("USER".equals(u.getUserType())) {
                totalUsers++;
                if ("ACTIVE".equals(u.getStatus())) {
                    activeUsers++;
                }
            } else if ("SELLER".equals(u.getUserType())) {
                totalSellers++;
            }
        }
        
        int totalProducts = allProducts.size();
        int activeProducts = 0;
        for (Product p : allProducts) {
            if ("ACTIVE".equals(p.getStatus())) {
                activeProducts++;
            }
        }
        
        int totalOrders = allOrders.size();
        int pendingOrders = 0;
        int completedOrders = 0;
        double totalRevenue = 0;
        
        for (Order o : allOrders) {
            if ("PLACED".equals(o.getOrderStatus()) || "PROCESSING".equals(o.getOrderStatus())) {
                pendingOrders++;
            } else if ("DELIVERED".equals(o.getOrderStatus())) {
                completedOrders++;
                totalRevenue += o.getTotalAmount();
            }
        }
        
        // Set attributes for dashboard
        request.setAttribute("totalUsers", totalUsers);
        request.setAttribute("totalSellers", totalSellers);
        request.setAttribute("activeUsers", activeUsers);
        request.setAttribute("totalProducts", totalProducts);
        request.setAttribute("activeProducts", activeProducts);
        request.setAttribute("totalOrders", totalOrders);
        request.setAttribute("pendingOrders", pendingOrders);
        request.setAttribute("completedOrders", completedOrders);
        request.setAttribute("totalRevenue", totalRevenue);
        
        // Get recent data for display
        request.setAttribute("recentOrders", allOrders.subList(0, Math.min(5, allOrders.size())));
        request.setAttribute("recentUsers", allUsers.subList(0, Math.min(5, allUsers.size())));
        
        request.getRequestDispatcher("admin.jsp").forward(request, response);
    }
    
    private void handleViewUsers(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<User> users = userDAO.getAllUsers();
        request.setAttribute("users", users);
        request.setAttribute("activeTab", "users");
        request.getRequestDispatcher("admin.jsp").forward(request, response);
    }
    
    private void handleViewProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Product> products = productDAO.getAllProducts();
        request.setAttribute("products", products);
        request.setAttribute("activeTab", "products");
        request.getRequestDispatcher("admin.jsp").forward(request, response);
    }
    
    private void handleViewOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Order> orders = orderDAO.getAllOrders();
        request.setAttribute("orders", orders);
        request.setAttribute("activeTab", "orders");
        request.getRequestDispatcher("admin.jsp").forward(request, response);
    }
    
    private void handleUpdateUserStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        
        try {
            int userId = Integer.parseInt(request.getParameter("userId"));
            String status = request.getParameter("status");
            
            if (status == null || (!status.equals("ACTIVE") && !status.equals("INACTIVE"))) {
                throw new Exception("Invalid status");
            }
            
            boolean updated = userDAO.updateUserStatus(userId, status);
            
            if (updated) {
                session.setAttribute("success", "User status updated successfully!");
            } else {
                session.setAttribute("error", "Failed to update user status.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid user ID.");
        } catch (Exception e) {
            session.setAttribute("error", "Error updating user status: " + e.getMessage());
        }
        
        response.sendRedirect("admin?action=users");
    }
    
    private void handleUpdateProductStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            String status = request.getParameter("status");
            
            if (status == null || (!status.equals("ACTIVE") && !status.equals("INACTIVE"))) {
                throw new Exception("Invalid status");
            }
            
            boolean updated = productDAO.updateProductStatus(productId, status);
            
            if (updated) {
                session.setAttribute("success", "Product status updated successfully!");
            } else {
                session.setAttribute("error", "Failed to update product status.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid product ID.");
        } catch (Exception e) {
            session.setAttribute("error", "Error updating product status: " + e.getMessage());
        }
        
        response.sendRedirect("admin?action=products");
    }
    
    private void handleUpdateOrderStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        
        try {
            int orderId = Integer.parseInt(request.getParameter("orderId"));
            String status = request.getParameter("status");
            
            if (status == null || status.trim().isEmpty()) {
                throw new Exception("Status is required");
            }
            
            // Validate status
            String[] validStatuses = {"PLACED", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED"};
            boolean validStatus = false;
            for (String validStat : validStatuses) {
                if (validStat.equals(status)) {
                    validStatus = true;
                    break;
                }
            }
            
            if (!validStatus) {
                throw new Exception("Invalid status");
            }
            
            boolean updated = orderDAO.updateOrderStatus(orderId, status);
            
            if (updated) {
                session.setAttribute("success", "Order status updated successfully!");
            } else {
                session.setAttribute("error", "Failed to update order status.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid order ID.");
        } catch (Exception e) {
            session.setAttribute("error", "Error updating order status: " + e.getMessage());
        }
        
        response.sendRedirect("admin?action=orders");
    }
}