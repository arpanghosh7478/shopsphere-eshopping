package util;

import java.sql.*;
import java.io.InputStream;
import java.util.Properties;

public class DB {
    private static String URL;
    private static String USERNAME;
    private static String PASSWORD;
    
    static {
        loadDatabaseProperties();
    }
    
    private static void loadDatabaseProperties() {
        try {
            Properties props = new Properties();
            InputStream input = DB.class.getClassLoader().getResourceAsStream("/db.properties");
            if (input != null) {
                props.load(input);
                URL = props.getProperty("db.url");
                USERNAME = props.getProperty("db.username");
                PASSWORD = props.getProperty("db.password");
            } else {
                // Default values if properties file not found
                URL = "jdbc:oracle:thin:@localhost:1521:xe";
                USERNAME = "eshop";
                PASSWORD = "password";
            }
        } catch (Exception e) {
            System.err.println("Error loading database properties: " + e.getMessage());
            // Set default values
            URL = "jdbc:oracle:thin:@localhost:1521:xe";
            USERNAME = "eshop";
            PASSWORD = "password";
        }
    }
    
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Oracle JDBC Driver not found", e);
        }
    }
    
    public static void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                conn.close();
            } catch (SQLException e) {
                System.err.println("Error closing connection: " + e.getMessage());
            }
        }
    }
    
    public static void closeStatement(Statement stmt) {
        if (stmt != null) {
            try {
                stmt.close();
            } catch (SQLException e) {
                System.err.println("Error closing statement: " + e.getMessage());
            }
        }
    }
    
    public static void closeResultSet(ResultSet rs) {
        if (rs != null) {
            try {
                rs.close();
            } catch (SQLException e) {
                System.err.println("Error closing result set: " + e.getMessage());
            }
        }
    }
    
    public static void closeAll(Connection conn, Statement stmt, ResultSet rs) {
        closeResultSet(rs);
        closeStatement(stmt);
        closeConnection(conn);
    }
}