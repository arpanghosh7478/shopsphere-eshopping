package web;

import dao.CartDAO;
import dao.OrderDAO;
import model.CartItem;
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

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    private CartDAO cartDAO = new CartDAO();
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
        
        // Get cart items for checkout
        List<CartItem> cartItems = cartDAO.getCartItems(user.getUserId());
        
        if (cartItems.isEmpty()) {
            session.setAttribute("error", "Your cart is empty. Please add some items before checkout.");
            response.sendRedirect("cart.jsp");
            return;
        }
        
        double cartTotal = cartDAO.getCartTotal(user.getUserId());
        
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("cartTotal", cartTotal);
        request.getRequestDispatcher("checkout.jsp").forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        try {
            String customerName = request.getParameter("customerName");
            String shippingAddress = request.getParameter("shippingAddress");
            String contact = request.getParameter("contact");
            
            // Validation
            if (customerName == null || customerName.trim().isEmpty() ||
                shippingAddress == null || shippingAddress.trim().isEmpty() ||
                contact == null || contact.trim().isEmpty()) {
                throw new Exception("All fields are required");
            }
            
            customerName = customerName.trim();
            shippingAddress = shippingAddress.trim();
            contact = contact.trim();
            
            if (contact.length() < 10 || !contact.matches("\\d+")) {
                throw new Exception("Please enter a valid 10-digit contact number");
            }
            
            // Get cart items
            List<CartItem> cartItems = cartDAO.getCartItems(user.getUserId());
            
            if (cartItems.isEmpty()) {
                throw new Exception("Your cart is empty. Please add some items before checkout.");
            }
            
            // Validate stock availability before placing order
            for (CartItem item : cartItems) {
                // This validation would be handled by the OrderDAO when placing the order
                // as it needs to be done atomically within a transaction
            }
            
            double totalAmount = cartDAO.getCartTotal(user.getUserId());
            
            // Create order
            Order order = new Order(user.getUserId(), totalAmount, shippingAddress, contact);
            
            // Place order (this will handle stock validation and updates atomically)
            int orderId = orderDAO.placeOrder(order, cartItems);
            
            if (orderId > 0) {
                // Clear cart after successful order placement
                cartDAO.clearCart(user.getUserId());
                
                session.setAttribute("orderSuccess", "Order placed successfully! Your order ID is: " + orderId);
                response.sendRedirect("orders.jsp");
            } else {
                throw new Exception("Failed to place order. Please check product availability and try again.");
            }
            
        } catch (Exception e) {
            request.setAttribute("error", e.getMessage());
            
            // Reload checkout page with error
            List<CartItem> cartItems = cartDAO.getCartItems(user.getUserId());
            double cartTotal = cartDAO.getCartTotal(user.getUserId());
            
            request.setAttribute("cartItems", cartItems);
            request.setAttribute("cartTotal", cartTotal);
            request.getRequestDispatcher("checkout.jsp").forward(request, response);
        }
    }
}