package com.smartshop.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartshop.entity.InventoryLog;
import com.smartshop.entity.Product;
import com.smartshop.entity.User;
import com.smartshop.repository.InventoryLogRepository;
import com.smartshop.repository.ProductRepository;
import com.smartshop.repository.UserRepository;

@Service
@Transactional
public class InventoryService {
    
    @Autowired
    private ProductRepository productRepository;
    
    @Autowired
    private InventoryLogRepository inventoryLogRepository;
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private EmailService emailService;
    
    public Product updateStock(Long productId, Integer newStock, String changeType, 
                             String reason, String changedByEmail) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        User changedBy = userRepository.findByEmail(changedByEmail)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        Integer oldStock = product.getStockQuantity();
        
        // Create inventory log
        InventoryLog log = new InventoryLog();
        log.setProduct(product);
        log.setOldStock(oldStock);
        log.setNewStock(newStock);
        log.setChangeType(changeType);
        log.setReason(reason);
        log.setChangedBy(changedBy);
        
        inventoryLogRepository.save(log);
        
        // Update product stock
        product.setStockQuantity(newStock);
        Product updatedProduct = productRepository.save(product);
        
        // Check for low stock notifications
        checkLowStockNotification(updatedProduct, oldStock);
        
        return updatedProduct;
    }
    
    public void restockProduct(Long productId, Integer quantity, String changedByEmail) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        Integer newStock = product.getStockQuantity() + quantity;
        updateStock(productId, newStock, "RESTOCK", 
                   "Restocked " + quantity + " units", changedByEmail);
    }
    
    public void deductStock(Long productId, Integer quantity, String changedByEmail) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        if (product.getStockQuantity() < quantity) {
            throw new RuntimeException("Insufficient stock for product: " + product.getName());
        }
        
        Integer newStock = product.getStockQuantity() - quantity;
        updateStock(productId, newStock, "SALE", 
                   "Sold " + quantity + " units", changedByEmail);
    }
    
    public List<InventoryLog> getInventoryHistory(Long productId) {
        return inventoryLogRepository.findByProductIdOrderByChangedAtDesc(productId);
    }
    
    public List<Product> getLowStockProducts(Integer threshold) {
        return productRepository.findLowStockProducts(threshold);
    }
    
    public List<Product> getOutOfStockProducts() {
        return productRepository.findOutOfStockProducts();
    }
    
    public List<Product> getFeaturedProducts() {
        return productRepository.findByIsFeaturedTrueAndEnabledTrue();
    }
    
    public void toggleProductStatus(Long productId, String changedByEmail) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        
        product.setEnabled(!product.getEnabled());
        productRepository.save(product);
        
        // Log the status change
        InventoryLog log = new InventoryLog();
        log.setProduct(product);
        log.setOldStock(product.getStockQuantity());
        log.setNewStock(product.getStockQuantity());
        log.setChangeType("STATUS_CHANGE");
        log.setReason("Product " + (product.getEnabled() ? "enabled" : "disabled"));
        log.setChangedBy(userRepository.findByEmail(changedByEmail)
                .orElseThrow(() -> new RuntimeException("User not found")));
        
        inventoryLogRepository.save(log);
    }
    
    private void checkLowStockNotification(Product product, Integer oldStock) {
        // Send notification if stock just went low or out of stock
        if (oldStock > 10 && product.getStockQuantity() <= 10 && product.getStockQuantity() > 0) {
            // Low stock alert
            System.out.println("LOW STOCK ALERT: " + product.getName() + " has low stock: " + product.getStockQuantity());
            // You can integrate with email service here
        } else if (oldStock > 0 && product.getStockQuantity() == 0) {
            // Out of stock alert
            System.out.println("OUT OF STOCK ALERT: " + product.getName() + " is out of stock");
        }
    }
    
    public Integer getTotalInventoryValue() {
        List<Product> products = productRepository.findAll();
        return products.stream()
                .mapToInt(product -> {
                    if (product.getPrice() != null && product.getStockQuantity() != null) {
                        return product.getPrice().multiply(java.math.BigDecimal.valueOf(product.getStockQuantity())).intValue();
                    }
                    return 0;
                })
                .sum();
    }
}