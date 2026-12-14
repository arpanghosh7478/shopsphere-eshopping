package dao;

import model.Order;
import model.OrderItem;
import model.CartItem;
import util.DB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrderDAO {
    
    public int placeOrder(Order order, List<CartItem> cartItems) {
        Connection conn = null;
        PreparedStatement orderStmt = null;
        PreparedStatement itemStmt = null;
        PreparedStatement updateProductStmt = null;
        ResultSet rs = null;
        
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false); // Start transaction
            
            // Insert order
            String orderSql = "INSERT INTO ORDERS (ORDER_ID, USER_ID, TOTAL_AMOUNT, SHIPPING_ADDRESS, CONTACT) " +
                             "VALUES (ORDER_SEQ.NEXTVAL, ?, ?, ?, ?) RETURNING ORDER_ID INTO ?";
            
            // For Oracle, we need to handle the returning clause differently
            orderSql = "INSERT INTO ORDERS (ORDER_ID, USER_ID, TOTAL_AMOUNT, SHIPPING_ADDRESS, CONTACT) " +
                      "VALUES (ORDER_SEQ.NEXTVAL, ?, ?, ?, ?)";
            orderStmt = conn.prepareStatement(orderSql, Statement.RETURN_GENERATED_KEYS);
            orderStmt.setInt(1, order.getUserId());
            orderStmt.setDouble(2, order.getTotalAmount());
            orderStmt.setString(3, order.getShippingAddress());
            orderStmt.setString(4, order.getContact());
            
            int orderResult = orderStmt.executeUpdate();
            if (orderResult == 0) {
                throw new SQLException("Failed to create order");
            }
            
            // Get the generated order ID
            rs = orderStmt.getGeneratedKeys();
            int orderId = 0;
            if (rs.next()) {
                orderId = rs.getInt(1);
            } else {
                // Alternative method for Oracle
                Statement stmt = conn.createStatement();
                ResultSet seqRs = stmt.executeQuery("SELECT ORDER_SEQ.CURRVAL FROM DUAL");
                if (seqRs.next()) {
                    orderId = seqRs.getInt(1);
                }
                seqRs.close();
                stmt.close();
            }
            
            if (orderId == 0) {
                throw new SQLException("Failed to get order ID");
            }
            
            // Insert order items
            String itemSql = "INSERT INTO ORDER_ITEMS (ORDER_ITEM_ID, ORDER_ID, PRODUCT_ID, QUANTITY, UNIT_PRICE, TOTAL_PRICE) " +
                           "VALUES (ORDER_ITEM_SEQ.NEXTVAL, ?, ?, ?, ?, ?)";
            itemStmt = conn.prepareStatement(itemSql);
            
            // Update product quantities
            String updateProductSql = "UPDATE PRODUCTS SET QUANTITY = QUANTITY - ? WHERE PRODUCT_ID = ?";
            updateProductStmt = conn.prepareStatement(updateProductSql);
            
            for (CartItem cartItem : cartItems) {
                // Insert order item
                itemStmt.setInt(1, orderId);
                itemStmt.setInt(2, cartItem.getProductId());
                itemStmt.setInt(3, cartItem.getQuantity());
                itemStmt.setDouble(4, cartItem.getPrice());
                itemStmt.setDouble(5, cartItem.getTotalPrice());
                itemStmt.addBatch();
                
                // Update product quantity
                updateProductStmt.setInt(1, cartItem.getQuantity());
                updateProductStmt.setInt(2, cartItem.getProductId());
                updateProductStmt.addBatch();
            }
            
            itemStmt.executeBatch();
            updateProductStmt.executeBatch();
            
            conn.commit(); // Commit transaction
            return orderId;
            
        } catch (SQLException e) {
            System.err.println("Error placing order: " + e.getMessage());
            try {
                if (conn != null) {
                    conn.rollback(); // Rollback on error
                }
            } catch (SQLException rollbackEx) {
                System.err.println("Error rolling back transaction: " + rollbackEx.getMessage());
            }
            return -1;
        } finally {
            try {
                if (conn != null) {
                    conn.setAutoCommit(true); // Reset auto commit
                }
            } catch (SQLException e) {
                System.err.println("Error resetting auto commit: " + e.getMessage());
            }
            DB.closeResultSet(rs);
            DB.closeStatement(updateProductStmt);
            DB.closeStatement(itemStmt);
            DB.closeStatement(orderStmt);
            DB.closeConnection(conn);
        }
    }
    
    public List<Order> getOrdersByUser(int userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM ORDERS WHERE USER_ID = ? ORDER BY ORDER_DATE DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                orders.add(order);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting orders by user: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return orders;
    }
    
    public Order getOrderById(int orderId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM ORDERS WHERE ORDER_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, orderId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                order.setOrderItems(getOrderItems(orderId));
                return order;
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting order by ID: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return null;
    }
    
    public List<OrderItem> getOrderItems(int orderId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<OrderItem> orderItems = new ArrayList<>();
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT oi.*, p.PRODUCT_NAME, p.BRAND, p.IMAGE_PATH " +
                        "FROM ORDER_ITEMS oi JOIN PRODUCTS p ON oi.PRODUCT_ID = p.PRODUCT_ID " +
                        "WHERE oi.ORDER_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, orderId);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                OrderItem item = new OrderItem();
                item.setOrderItemId(rs.getInt("ORDER_ITEM_ID"));
                item.setOrderId(rs.getInt("ORDER_ID"));
                item.setProductId(rs.getInt("PRODUCT_ID"));
                item.setQuantity(rs.getInt("QUANTITY"));
                item.setUnitPrice(rs.getDouble("UNIT_PRICE"));
                item.setTotalPrice(rs.getDouble("TOTAL_PRICE"));
                item.setProductName(rs.getString("PRODUCT_NAME"));
                item.setBrand(rs.getString("BRAND"));
                item.setImagePath(rs.getString("IMAGE_PATH"));
                orderItems.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting order items: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return orderItems;
    }
    
    public boolean updateOrderStatus(int orderId, String status) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "UPDATE ORDERS SET ORDER_STATUS = ? WHERE ORDER_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setInt(2, orderId);
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating order status: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public List<Order> getAllOrders() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Order> orders = new ArrayList<>();
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT o.*, u.FULL_NAME as USER_NAME " +
                        "FROM ORDERS o JOIN USERS u ON o.USER_ID = u.USER_ID " +
                        "ORDER BY o.ORDER_DATE DESC";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Order order = mapResultSetToOrder(rs);
                orders.add(order);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all orders: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return orders;
    }
    
    public boolean cancelOrder(int orderId, int userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            
            // Only allow cancellation if order status is PLACED or PROCESSING
            String sql = "UPDATE ORDERS SET ORDER_STATUS = 'CANCELLED' " +
                        "WHERE ORDER_ID = ? AND USER_ID = ? AND ORDER_STATUS IN ('PLACED', 'PROCESSING')";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, orderId);
            stmt.setInt(2, userId);
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error cancelling order: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    private Order mapResultSetToOrder(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setOrderId(rs.getInt("ORDER_ID"));
        order.setUserId(rs.getInt("USER_ID"));
        order.setTotalAmount(rs.getDouble("TOTAL_AMOUNT"));
        order.setShippingAddress(rs.getString("SHIPPING_ADDRESS"));
        order.setContact(rs.getString("CONTACT"));
        order.setOrderStatus(rs.getString("ORDER_STATUS"));
        order.setOrderDate(rs.getDate("ORDER_DATE"));
        return order;
    }
}