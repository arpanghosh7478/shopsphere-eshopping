package dao;

import model.User;
import util.DB;
import util.PasswordUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    
    public boolean registerUser(User user) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "INSERT INTO USERS (USER_ID, FULL_NAME, EMAIL, CONTACT, PASSWORD, USER_TYPE) " +
                        "VALUES (USER_SEQ.NEXTVAL, ?, ?, ?, ?, ?)";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getContact());
            stmt.setString(4, PasswordUtil.hashPassword(user.getPassword()));
            stmt.setString(5, user.getUserType());
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public User authenticateUser(String email, String password) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM USERS WHERE EMAIL = ? AND STATUS = 'ACTIVE'";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("PASSWORD");
                if (PasswordUtil.verifyPassword(password, storedPassword)) {
                    User user = new User();
                    user.setUserId(rs.getInt("USER_ID"));
                    user.setFullName(rs.getString("FULL_NAME"));
                    user.setEmail(rs.getString("EMAIL"));
                    user.setContact(rs.getString("CONTACT"));
                    user.setUserType(rs.getString("USER_TYPE"));
                    user.setCreatedDate(rs.getDate("CREATED_DATE"));
                    user.setStatus(rs.getString("STATUS"));
                    return user;
                }
            }
            return null;
            
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
            return null;
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
    }
    
    public User getUserById(int userId) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM USERS WHERE USER_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, userId);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("USER_ID"));
                user.setFullName(rs.getString("FULL_NAME"));
                user.setEmail(rs.getString("EMAIL"));
                user.setContact(rs.getString("CONTACT"));
                user.setUserType(rs.getString("USER_TYPE"));
                user.setCreatedDate(rs.getDate("CREATED_DATE"));
                user.setStatus(rs.getString("STATUS"));
                return user;
            }
            return null;
            
        } catch (SQLException e) {
            System.err.println("Error getting user by ID: " + e.getMessage());
            return null;
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
    }
    
    public boolean isEmailExists(String email) {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        try {
            conn = DB.getConnection();
            String sql = "SELECT COUNT(*) FROM USERS WHERE EMAIL = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
            
        } catch (SQLException e) {
            System.err.println("Error checking email existence: " + e.getMessage());
            return false;
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
    }
    
    public List<User> getAllUsers() {
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;
        List<User> users = new ArrayList<>();
        
        try {
            conn = DB.getConnection();
            String sql = "SELECT * FROM USERS ORDER BY CREATED_DATE DESC";
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();
            
            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("USER_ID"));
                user.setFullName(rs.getString("FULL_NAME"));
                user.setEmail(rs.getString("EMAIL"));
                user.setContact(rs.getString("CONTACT"));
                user.setUserType(rs.getString("USER_TYPE"));
                user.setCreatedDate(rs.getDate("CREATED_DATE"));
                user.setStatus(rs.getString("STATUS"));
                users.add(user);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all users: " + e.getMessage());
        } finally {
            DB.closeAll(conn, stmt, rs);
        }
        
        return users;
    }
    
    public boolean updateUserStatus(int userId, String status) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "UPDATE USERS SET STATUS = ? WHERE USER_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, status);
            stmt.setInt(2, userId);
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user status: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
    
    public boolean updateUser(User user) {
        Connection conn = null;
        PreparedStatement stmt = null;
        try {
            conn = DB.getConnection();
            String sql = "UPDATE USERS SET FULL_NAME = ?, EMAIL = ?, CONTACT = ? WHERE USER_ID = ?";
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getContact());
            stmt.setInt(4, user.getUserId());
            
            int result = stmt.executeUpdate();
            return result > 0;
            
        } catch (SQLException e) {
            System.err.println("Error updating user: " + e.getMessage());
            return false;
        } finally {
            DB.closeStatement(stmt);
            DB.closeConnection(conn);
        }
    }
}