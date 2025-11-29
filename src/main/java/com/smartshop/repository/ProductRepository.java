package com.smartshop.repository;

import com.smartshop.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    
    // Search by name or description
    @Query("SELECT p FROM Product p WHERE " +
           "LOWER(p.name) LIKE LOWER(CONCAT('%', :query, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :query, '%'))")
    List<Product> searchProducts(@Param("query") String query);
    
    // Find by category
    List<Product> findByCategoryId(Long categoryId);
    
    // Find by category name
    @Query("SELECT p FROM Product p WHERE p.category.name = :categoryName")
    List<Product> findByCategoryName(@Param("categoryName") String categoryName);
    
    // Find products by price range
    @Query("SELECT p FROM Product p WHERE p.price BETWEEN :minPrice AND :maxPrice")
    List<Product> findByPriceRange(@Param("minPrice") Double minPrice, 
                                   @Param("maxPrice") Double maxPrice);
    
    // Find products by category and price range
    @Query("SELECT p FROM Product p WHERE p.category.id = :categoryId AND p.price BETWEEN :minPrice AND :maxPrice")
    List<Product> findByCategoryAndPriceRange(@Param("categoryId") Long categoryId,
                                              @Param("minPrice") Double minPrice,
                                              @Param("maxPrice") Double maxPrice);
    
    // ===== INVENTORY RELATED METHODS =====
    List<Product> findByStockQuantityLessThanEqual(Integer threshold);
    
    List<Product> findByStockQuantity(Integer stockQuantity);
    
    List<Product> findByEnabledTrue();
    
    List<Product> findByIsFeaturedTrueAndEnabledTrue();
    
    @Query("SELECT p FROM Product p WHERE p.stockQuantity <= :threshold AND p.enabled = true")
    List<Product> findLowStockProducts(@Param("threshold") Integer threshold);
    
    @Query("SELECT p FROM Product p WHERE p.stockQuantity = 0 AND p.enabled = true")
    List<Product> findOutOfStockProducts();
    
    @Query("SELECT p FROM Product p WHERE p.enabled = true ORDER BY p.averageRating DESC")
    List<Product> findTopRatedProducts();
}