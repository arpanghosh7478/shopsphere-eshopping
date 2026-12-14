package web;

import dao.OrderDAO;
import model.Order;
import model.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/orders")
public class OrderServlet extends HttpServlet {
    private OrderDAO orderDAO = new OrderDAO();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        String action = request.getParameter("action");
        
        if ("view".equals(action)) {
            handleViewOrder(request, response);
        } else if ("cancel".equals(action)) {
            handleCancelOrder(request, response);
        } else {
            handleListOrders(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("updateStatus".equals(action)) {
            handleUpdateOrderStatus(request, response);
        } else {
            response.sendRedirect("orders.jsp");
        }
    }
    
    private void handleListOrders(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        List<Order> orders = orderDAO.getOrdersByUser(user.getUserId());
        request.setAttribute("orders", orders);
        request.getRequestDispatcher("orders.jsp").forward(request, response);
    }
    
    private void handleViewOrder(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        try {
            int orderId = Integer.parseInt(request.getParameter("id"));
            Order order = orderDAO.getOrderById(orderId);
            
            if (order != null && order.getUserId() == user.getUserId()) {
                request.setAttribute("order", order);
                request.getRequestDispatcher("order-detail.jsp").forward(request, response);
            } else {
                session.setAttribute("error", "Order not found or access denied.");
                response.sendRedirect("orders.jsp");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid order ID.");
            response.sendRedirect("orders.jsp");
        }
    }
    
    private void handleCancelOrder(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        try {
            int orderId = Integer.parseInt(request.getParameter("id"));
            
            boolean cancelled = orderDAO.cancelOrder(orderId, user.getUserId());
            
            if (cancelled) {
                session.setAttribute("success", "Order cancelled successfully!");
            } else {
                session.setAttribute("error", "Cannot cancel this order. Order may have already been processed or doesn't exist.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("error", "Invalid order ID.");
        } catch (Exception e) {
            session.setAttribute("error", "Error cancelling order: " + e.getMessage());
        }
        
        response.sendRedirect("orders.jsp");
    }
    
    private void handleUpdateOrderStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !"ADMIN".equals(user.getUserType())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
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
        
        response.sendRedirect("admin.jsp");
    }
}