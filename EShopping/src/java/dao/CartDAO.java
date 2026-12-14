package dao;

import model.CartItem;
import util.DB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CartDAO {
    
    public boolean addToCart(int userId, int productId, int quantity) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            
            // First check if item already exists in cart
            if (isProductInCart(userId, productId)) {
                // Update quantity if product already in cart
                return updateCartItemQuantity(userId, productId, quantity);
            } else {
                // Add new item to cart
                String sql = "INSERT INTO CART (CART_ID, USER_ID, PRODUCT_ID, QUANTITY) " +
                            "VALUES (CART_SEQ.NEXTVAL, ?, ?, ?)";
                stmt = conn.prepareStatement(sql);
                stmt.setInt(1, userId);
                stmt.setInt(2, productId);
                stmt.setInt(3, quantity);
                
                int result = stmt.executeUpdate();
                return result > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error adding to cart: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public List<CartItem> getCartItems(int userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<CartItem> cartItems = new ArrayList<>();
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT c.CART_ID, c.USER_ID, c.PRODUCT_ID, c.QUANTITY, c.ADDED_DATE, " +
                        "p.PRODUCT_NAME, p.PRICE, p.BRAND, p.IMAGE_PATH " +
                        "FROM CART c JOIN PRODUCTS p ON c.PRODUCT_ID = p.PRODUCT_ID " +
                        "WHERE c.USER_ID = ? AND p.STATUS = 'ACTIVE' ORDER BY c.ADDED_DATE DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                CartItem item = new CartItem();
                item.setCartId(rs.getInt("CART_ID"));
                item.setUserId(rs.getInt("USER_ID"));
                item.setProductId(rs.getInt("PRODUCT_ID"));
                item.setQuantity(rs.getInt("QUANTITY"));
                item.setAddedDate(rs.getDate("ADDED_DATE"));
                item.setProductName(rs.getString("PRODUCT_NAME"));
                item.setPrice(rs.getDouble("PRICE"));
                item.setBrand(rs.getString("BRAND"));
                item.setImagePath(rs.getString("IMAGE_PATH"));
                cartItems.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting cart items: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return cartItems;
    }
    
    public boolean updateCartItemQuantity(int userId, int productId, int newQuantity) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            
            if (newQuantity <= 0) {
                // If quantity is 0 or negative, remove item from cart
                return removeFromCart(userId, productId);
            }
            
            String sql = "UPDATE CART SET QUANTITY = ? WHERE USER_ID = ? AND PRODUCT_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, newQuantity);
            stmt.setInt(2, userId);
            stmt.setInt(3, productId);
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating cart item quantity: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public boolean removeFromCart(int userId, int productId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "DELETE FROM CART WHERE USER_ID = ? AND PRODUCT_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, productId);
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error removing from cart: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public boolean clearCart(int userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "DELETE FROM CART WHERE USER_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            
            int result = stmt.executeUpdate();
            return result >= 0; // Return true even if no items were deleted
            
        } catch (SQLException e) {
            System.err.println("Error clearing cart: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public double getCartTotal(int userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT SUM(c.QUANTITY * p.PRICE) as TOTAL " +
                        "FROM CART c JOIN PRODUCTS p ON c.PRODUCT_ID = p.PRODUCT_ID " +
                        "WHERE c.USER_ID = ? AND p.STATUS = 'ACTIVE'";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getDouble("TOTAL");
            }
            
        } catch (SQLException e) {
            System.err.println("Error calculating cart total: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return 0.0;
    }
    
    public int getCartItemCount(int userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT SUM(QUANTITY) as ITEM_COUNT FROM CART WHERE USER_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("ITEM_COUNT");
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting cart item count: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return 0;
    }
    
    private boolean isProductInCart(int userId, int productId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT COUNT(*) FROM CART WHERE USER_ID = ? AND PRODUCT_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            stmt.setInt(2, productId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking if product in cart: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return false;
    }
}