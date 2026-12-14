package web;

import dao.ProductDAO;
import model.Product;
import model.User;
import java.io.File;
import java.io.IOException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.MultipartConfig;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import javax.servlet.http.Part;

@WebServlet("/products")
@MultipartConfig(fileSizeThreshold = 1024 * 1024 * 2, // 2MB
                maxFileSize = 1024 * 1024 * 10,      // 10MB
                maxRequestSize = 1024 * 1024 * 50)   // 50MB
public class ProductServlet extends HttpServlet {
    private ProductDAO productDAO = new ProductDAO();
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("search".equals(action)) {
            handleSearch(request, response);
        } else if ("view".equals(action)) {
            handleViewProduct(request, response);
        } else if ("seller".equals(action)) {
            handleSellerProducts(request, response);
        } else {
            handleListProducts(request, response);
        }
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String action = request.getParameter("action");
        
        if ("add".equals(action)) {
            handleAddProduct(request, response);
        } else if ("update".equals(action)) {
            handleUpdateProduct(request, response);
        } else if ("updateStatus".equals(action)) {
            handleUpdateProductStatus(request, response);
        } else {
            response.sendRedirect("products.jsp");
        }
    }
    
    private void handleListProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        List<Product> products = productDAO.getAllProducts();
        request.setAttribute("products", products);
        request.getRequestDispatcher("products.jsp").forward(request, response);
    }
    
    private void handleSearch(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String query = request.getParameter("q");
        List<Product> products;
        
        if (query != null && !query.trim().isEmpty()) {
            products = productDAO.searchProducts(query.trim());
            request.setAttribute("searchQuery", query.trim());
        } else {
            products = productDAO.getAllProducts();
        }
        
        request.setAttribute("products", products);
        request.getRequestDispatcher("products.jsp").forward(request, response);
    }
    
    private void handleViewProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String productIdParam = request.getParameter("id");
        if (productIdParam != null) {
            try {
                int productId = Integer.parseInt(productIdParam);
                Product product = productDAO.getProductById(productId);
                if (product != null) {
                    request.setAttribute("product", product);
                    request.getRequestDispatcher("product-detail.jsp").forward(request, response);
                    return;
                }
            } catch (NumberFormatException e) {
                // Invalid product ID
            }
        }
        response.sendRedirect("products.jsp");
    }
    
    private void handleSellerProducts(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !"SELLER".equals(user.getUserType())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        List<Product> products = productDAO.getProductsBySeller(user.getUserId());
        request.setAttribute("products", products);
        request.setAttribute("isSellerView", true);
        request.getRequestDispatcher("products.jsp").forward(request, response);
    }
    
    private void handleAddProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !"SELLER".equals(user.getUserType())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        try {
            String productName = request.getParameter("productName");
            String priceStr = request.getParameter("price");
            String brand = request.getParameter("brand");
            String quantityStr = request.getParameter("quantity");
            String description = request.getParameter("description");
            
            // Validation
            if (productName == null || productName.trim().isEmpty() ||
                priceStr == null || brand == null || brand.trim().isEmpty() ||
                quantityStr == null || description == null) {
                throw new Exception("All fields are required");
            }
            
            double price = Double.parseDouble(priceStr);
            int quantity = Integer.parseInt(quantityStr);
            
            if (price <= 0 || quantity < 0) {
                throw new Exception("Price must be positive and quantity cannot be negative");
            }
            
            // Handle file upload
            String imagePath = null;
            Part filePart = request.getPart("productImage");
            if (filePart != null && filePart.getSize() > 0) {
                String fileName = getFileName(filePart);
                if (fileName != null && !fileName.isEmpty()) {
                    imagePath = uploadFile(filePart, request);
                }
            }
            
            Product product = new Product(productName.trim(), price, brand.trim(), 
                                        quantity, description.trim(), imagePath, user.getUserId());
            
            boolean added = productDAO.addProduct(product);
            
            if (added) {
                request.setAttribute("success", "Product added successfully!");
            } else {
                request.setAttribute("error", "Failed to add product. Please try again.");
            }
            
        } catch (Exception e) {
            request.setAttribute("error", "Error adding product: " + e.getMessage());
        }
        
        // Redirect back to seller products
        response.sendRedirect("products?action=seller");
    }
    
    private void handleUpdateProduct(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || !"SELLER".equals(user.getUserType())) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            String productName = request.getParameter("productName");
            String priceStr = request.getParameter("price");
            String brand = request.getParameter("brand");
            String quantityStr = request.getParameter("quantity");
            String description = request.getParameter("description");
            
            // Get existing product to verify ownership
            Product existingProduct = productDAO.getProductById(productId);
            if (existingProduct == null || existingProduct.getSellerId() != user.getUserId()) {
                throw new Exception("Product not found or access denied");
            }
            
            double price = Double.parseDouble(priceStr);
            int quantity = Integer.parseInt(quantityStr);
            
            if (price <= 0 || quantity < 0) {
                throw new Exception("Price must be positive and quantity cannot be negative");
            }
            
            // Handle file upload
            String imagePath = existingProduct.getImagePath(); // Keep existing image by default
            Part filePart = request.getPart("productImage");
            if (filePart != null && filePart.getSize() > 0) {
                String fileName = getFileName(filePart);
                if (fileName != null && !fileName.isEmpty()) {
                    imagePath = uploadFile(filePart, request);
                }
            }
            
            Product product = new Product();
            product.setProductId(productId);
            product.setProductName(productName.trim());
            product.setPrice(price);
            product.setBrand(brand.trim());
            product.setQuantity(quantity);
            product.setDescription(description.trim());
            product.setImagePath(imagePath);
            
            boolean updated = productDAO.updateProduct(product);
            
            if (updated) {
                request.setAttribute("success", "Product updated successfully!");
            } else {
                request.setAttribute("error", "Failed to update product. Please try again.");
            }
            
        } catch (Exception e) {
            request.setAttribute("error", "Error updating product: " + e.getMessage());
        }
        
        response.sendRedirect("products?action=seller");
    }
    
    private void handleUpdateProductStatus(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession();
        User user = (User) session.getAttribute("user");
        
        if (user == null || (!"SELLER".equals(user.getUserType()) && !"ADMIN".equals(user.getUserType()))) {
            response.sendRedirect("login.jsp");
            return;
        }
        
        try {
            int productId = Integer.parseInt(request.getParameter("productId"));
            String status = request.getParameter("status");
            
            if (!"ADMIN".equals(user.getUserType())) {
                // Sellers can only update their own products
                Product product = productDAO.getProductById(productId);
                if (product == null || product.getSellerId() != user.getUserId()) {
                    throw new Exception("Access denied");
                }
            }
            
            boolean updated = productDAO.updateProductStatus(productId, status);
            
            if (updated) {
                request.setAttribute("success", "Product status updated successfully!");
            } else {
                request.setAttribute("error", "Failed to update product status.");
            }
            
        } catch (Exception e) {
            request.setAttribute("error", "Error updating product status: " + e.getMessage());
        }
        
        String redirectUrl = "ADMIN".equals(user.getUserType()) ? "admin.jsp" : "products?action=seller";
        response.sendRedirect(redirectUrl);
    }
    
    private String uploadFile(Part filePart, HttpServletRequest request) throws IOException {
        String fileName = getFileName(filePart);
        if (fileName == null || fileName.isEmpty()) {
            return null;
        }
        
        // Create unique filename
        String timestamp = String.valueOf(System.currentTimeMillis());
        String fileExtension = "";
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            fileExtension = fileName.substring(dotIndex);
        }
        String uniqueFileName = timestamp + fileExtension;
        
        // Get upload directory
        String uploadPath = request.getServletContext().getRealPath("") + File.separator + "uploads";
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdir();
        }
        
        // Save file
        String filePath = uploadPath + File.separator + uniqueFileName;
        filePart.write(filePath);
        
        return "uploads/" + uniqueFileName;
    }
    
    private String getFileName(Part part) {
        String contentDisp = part.getHeader("content-disposition");
        String[] tokens = contentDisp.split(";");
        for (String token : tokens) {
            if (token.trim().startsWith("filename")) {
                return token.substring(token.indexOf("=") + 2, token.length() - 1);
            }
        }
        return null;
    }
}