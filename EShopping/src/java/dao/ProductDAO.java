package dao;

import model.Product;
import util.DB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {
    
    public boolean addProduct(Product product) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "INSERT INTO PRODUCTS (PRODUCT_ID, PRODUCT_NAME, PRICE, BRAND, QUANTITY, " +
                        "DESCRIPTION, IMAGE_PATH, SELLER_ID) VALUES (PRODUCT_SEQ.NEXTVAL, ?, ?, ?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, product.getProductName());
            stmt.setDouble(2, product.getPrice());
            stmt.setString(3, product.getBrand());
            stmt.setInt(4, product.getQuantity());
            stmt.setString(5, product.getDescription());
            stmt.setString(6, product.getImagePath());
            stmt.setInt(7, product.getSellerId());
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error adding product: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public List<Product> getAllProducts() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM PRODUCTS WHERE STATUS = 'ACTIVE' ORDER BY CREATED_DATE DESC";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Product product = mapResultSetToProduct(rs);
                products.add(product);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all products: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return products;
    }
    
    public List<Product> getProductsBySeller(int sellerId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM PRODUCTS WHERE SELLER_ID = ? ORDER BY CREATED_DATE DESC";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, sellerId);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Product product = mapResultSetToProduct(rs);
                products.add(product);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting products by seller: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return products;
    }
    
    public Product getProductById(int productId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM PRODUCTS WHERE PRODUCT_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, productId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToProduct(rs);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting product by ID: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return null;
    }
    
    public List<Product> searchProducts(String searchQuery) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<Product> products = new ArrayList<>();
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM PRODUCTS WHERE STATUS = 'ACTIVE' AND " +
                        "(UPPER(PRODUCT_NAME) LIKE UPPER(?) OR UPPER(BRAND) LIKE UPPER(?) OR " +
                        "UPPER(DESCRIPTION) LIKE UPPER(?)) ORDER BY CREATED_DATE DESC";
            stmt = conn.prepareStatement(sql);
            String searchPattern = "%" + searchQuery + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                Product product = mapResultSetToProduct(rs);
                products.add(product);
            }
            
        } catch (SQLException e) {
            System.err.println("Error searching products: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return products;
    }
    
    public boolean updateProduct(Product product) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "UPDATE PRODUCTS SET PRODUCT_NAME = ?, PRICE = ?, BRAND = ?, " +
                        "QUANTITY = ?, DESCRIPTION = ?, IMAGE_PATH = ? WHERE PRODUCT_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, product.getProductName());
            stmt.setDouble(2, product.getPrice());
            stmt.setString(3, product.getBrand());
            stmt.setInt(4, product.getQuantity());
            stmt.setString(5, product.getDescription());
            stmt.setString(6, product.getImagePath());
            stmt.setInt(7, product.getProductId());
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating product: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public boolean updateProductQuantity(int productId, int newQuantity) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "UPDATE PRODUCTS SET QUANTITY = ? WHERE PRODUCT_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, newQuantity);
            stmt.setInt(2, productId);
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating product quantity: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public boolean updateProductStatus(int productId, String status) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "UPDATE PRODUCTS SET STATUS = ? WHERE PRODUCT_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setInt(2, productId);
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating product status: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setProductId(rs.getInt("PRODUCT_ID"));
        product.setProductName(rs.getString("PRODUCT_NAME"));
        product.setPrice(rs.getDouble("PRICE"));
        product.setBrand(rs.getString("BRAND"));
        product.setQuantity(rs.getInt("QUANTITY"));
        product.setDescription(rs.getString("DESCRIPTION"));
        product.setImagePath(rs.getString("IMAGE_PATH"));
        product.setSellerId(rs.getInt("SELLER_ID"));
        product.setCreatedDate(rs.getDate("CREATED_DATE"));
        product.setStatus(rs.getString("STATUS"));
        return product;
    }
}