package model;

import java.util.Date;

public class User {
    private int userId;
    private String fullName;
    private String email;
    private String contact;
    private String password;
    private String userType;
    private Date createdDate;
    private String status;
    
    // Default constructor
    public User() {}
    
    // Constructor with all fields
    public User(int userId, String fullName, String email, String contact, 
                String password, String userType, Date createdDate, String status) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.contact = contact;
        this.password = password;
        this.userType = userType;
        this.createdDate = createdDate;
        this.status = status;
    }
    
    // Constructor for registration
    public User(String fullName, String email, String contact, String password) {
        this.fullName = fullName;
        this.email = email;
        this.contact = contact;
        this.password = password;
        this.userType = "USER";
        this.status = "ACTIVE";
    }
    
    // Getters and Setters
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getFullName() {
        return fullName;
    }
    
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getContact() {
        return contact;
    }
    
    public void setContact(String contact) {
        this.contact = contact;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getUserType() {
        return userType;
    }
    
    public void setUserType(String userType) {
        this.userType = userType;
    }
    
    public Date getCreatedDate() {
        return createdDate;
    }
    
    public void setCreatedDate(Date createdDate) {
        this.createdDate = createdDate;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", contact='" + contact + '\'' +
                ", userType='" + userType + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}