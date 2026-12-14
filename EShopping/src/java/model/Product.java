package model;

import java.util.Date;

public class Product {
    private int productId;
    private String productName;
    private double price;
    private String brand;
    private int quantity;
    private String description;
    private String imagePath;
    private int sellerId;
    private Date createdDate;
    private String status;
    
    // Default constructor
    public Product() {}
    
    // Constructor with all fields
    public Product(int productId, String productName, double price, String brand,
                   int quantity, String description, String imagePath, int sellerId,
                   Date createdDate, String status) {
        this.productId = productId;
        this.productName = productName;
        this.price = price;
        this.brand = brand;
        this.quantity = quantity;
        this.description = description;
        this.imagePath = imagePath;
        this.sellerId = sellerId;
        this.createdDate = createdDate;
        this.status = status;
    }
    
    // Constructor for adding new product
    public Product(String productName, double price, String brand, int quantity,
                   String description, String imagePath, int sellerId) {
        this.productName = productName;
        this.price = price;
        this.brand = brand;
        this.quantity = quantity;
        this.description = description;
        this.imagePath = imagePath;
        this.sellerId = sellerId;
        this.status = "ACTIVE";
    }
    
    // Getters and Setters
    public int getProductId() {
        return productId;
    }
    
    public void setProductId(int productId) {
        this.productId = productId;
    }
    
    public String getProductName() {
        return productName;
    }
    
    public void setProductName(String productName) {
        this.productName = productName;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public String getBrand() {
        return brand;
    }
    
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getImagePath() {
        return imagePath;
    }
    
    public void setImagePath(String imagePath) {
        this.imagePath = imagePath;
    }
    
    public int getSellerId() {
        return sellerId;
    }
    
    public void setSellerId(int sellerId) {
        this.sellerId = sellerId;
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
        return "Product{" +
                "productId=" + productId +
                ", productName='" + productName + '\'' +
                ", price=" + price +
                ", brand='" + brand + '\'' +
                ", quantity=" + quantity +
                ", sellerId=" + sellerId +
                ", status='" + status + '\'' +
                '}';
    }
}