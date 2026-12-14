package web;

import dao.CartDAO;
import dao.ProductDAO;
import model.CartItem;
import model.Product;
import model.User;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    private CartDAO cartDAO = new CartDAO();
    private ProductDAO productDAO = new ProductDAO();
    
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
        
        if ("remove".equals(action)) {
            handleRemoveFromCart(request, response);
        } else {
            handleViewCart(request, response);
        }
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
        
        String action = request.getParameter("action");
        
        if ("add".equals(action)) {
            handleAddToCart(request, response);
        } else if ("update".equals(action)) {
            handleUpdateCart(request, response);
        } else if ("clear".equals(action)) {
            handleClearCart(request, response);
        } else {
            response.sendRedirect("cart.jsp");
        }
    }
    
    private void handleViewCart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        List<CartItem> cartItems = cartDAO.getCartItems(user.getUserId());
        double cartTotal = cartDAO.getCartTotal(user.getUserId());
        
        request.setAttribute("cartItems", cartItems);
        request.setAttribute("cartTotal", cartTotal);
        request.getRequestDispatcher("cart.jsp").forward(request, response);
    }
    
    private void handleAddToCart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            
            if (quantity <= 0) {
                throw new Exception("Quantity must be positive");
            }
            
            // Check if product exists and is available
            Product product = productDAO.getProductById(productId);
            if (product == null || !"ACTIVE".equals(product.getStatus())) {
                throw new Exception("Product not available");
            }
            
            if (product.getQuantity() < quantity) {
                throw new Exception("Insufficient stock. Only " + product.getQuantity() + " items available.");
            }
            
            boolean added = cartDAO.addToCart(user.getUserId(), productId, quantity);
            
            if (added) {
                session.setAttribute("cartMessage", "Item added to cart successfully!");
            } else {
                session.setAttribute("cartError", "Failed to add item to cart. Please try again.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("cartError", "Invalid product or quantity");
        } catch (Exception e) {
            session.setAttribute("cartError", e.getMessage());
        }
        
        // Redirect back to products page or wherever they came from
        String referer = request.getHeader("Referer");
        if (referer != null && !referer.isEmpty()) {
            response.sendRedirect(referer);
        } else {
            response.sendRedirect("products.jsp");
        }
    }
    
    private void handleUpdateCart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            int quantity = Integer.parseInt(request.getParameter("quantity"));
            
            if (quantity < 0) {
                throw new Exception("Quantity cannot be negative");
            }
            
            if (quantity == 0) {
                // Remove item from cart if quantity is 0
                cartDAO.removeFromCart(user.getUserId(), productId);
                session.setAttribute("cartMessage", "Item removed from cart");
            } else {
                // Check if enough stock is available
                Product product = productDAO.getProductById(productId);
                if (product == null || !"ACTIVE".equals(product.getStatus())) {
                    throw new Exception("Product not available");
                }
                
                if (product.getQuantity() < quantity) {
                    throw new Exception("Insufficient stock. Only " + product.getQuantity() + " items available.");
                }
                
                boolean updated = cartDAO.updateCartItemQuantity(user.getUserId(), productId, quantity);
                if (updated) {
                    session.setAttribute("cartMessage", "Cart updated successfully!");
                } else {
                    session.setAttribute("cartError", "Failed to update cart. Please try again.");
                }
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("cartError", "Invalid product or quantity");
        } catch (Exception e) {
            session.setAttribute("cartError", e.getMessage());
        }
        
        response.sendRedirect("cart.jsp");
    }
    
    private void handleRemoveFromCart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            
            boolean removed = cartDAO.removeFromCart(user.getUserId(), productId);
            
            if (removed) {
                session.setAttribute("cartMessage", "Item removed from cart successfully!");
            } else {
                session.setAttribute("cartError", "Failed to remove item from cart.");
            }
            
        } catch (NumberFormatException e) {
            session.setAttribute("cartError", "Invalid product ID");
        }
        
        response.sendRedirect("cart.jsp");
    }
    
    private void handleClearCart(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        boolean cleared = cartDAO.clearCart(user.getUserId());
        
        if (cleared) {
            session.setAttribute("cartMessage", "Cart cleared successfully!");
        } else {
            session.setAttribute("cartError", "Failed to clear cart.");
        }
        
        response.sendRedirect("cart.jsp");
    }
}