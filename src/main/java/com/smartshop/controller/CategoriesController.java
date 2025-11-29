package com.smartshop.controller;

import com.smartshop.entity.Category;
import com.smartshop.entity.Product;
import com.smartshop.service.CategoryService;
import com.smartshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

@Controller
public class CategoriesController {
    
    @Autowired
    private CategoryService categoryService;
    
    @Autowired
    private ProductService productService;
    
    @GetMapping("/categories")
    public String getAllCategories(Model model) {
        List<Category> categories = categoryService.getAllCategories();
        model.addAttribute("categories", categories);
        return "categories";
    }
    
    @GetMapping("/category/{categoryName}")
    public String getProductsByCategory(@PathVariable String categoryName, Model model) {
        List<Product> products = productService.getProductsByCategory(categoryName);
        Category category = categoryService.getCategoryByName(categoryName).orElse(null);
        
        model.addAttribute("products", products);
        model.addAttribute("category", category);
        model.addAttribute("categories", categoryService.getAllCategories());
        
        return "category-products";
    }
    
    // STEP 4: DEBUG ENDPOINT - Add this method
    @GetMapping("/debug/categories")
    @ResponseBody
    public String debugCategories() {
        List<Category> categories = categoryService.getAllCategories();
        StringBuilder result = new StringBuilder();
        result.append("=== CATEGORIES DEBUG ===\n\n");
        result.append("Total Categories: ").append(categories.size()).append("\n\n");
        
        if (categories.isEmpty()) {
            result.append("❌ NO CATEGORIES FOUND!\n");
            result.append("Please run the SQL commands to create categories.\n");
        } else {
            for (Category category : categories) {
                result.append("📁 Category: ").append(category.getName())
                      .append(" (ID: ").append(category.getId()).append(")\n");
                result.append("   Description: ").append(category.getDescription()).append("\n");
                
                List<Product> products = productService.getProductsByCategory(category.getName());
                result.append("   Products in this category: ").append(products.size()).append("\n");
                
                if (products.isEmpty()) {
                    result.append("   ⚠️  No products in this category\n");
                } else {
                    for (Product product : products) {
                        result.append("   ✅ ").append(product.getName())
                              .append(" - $").append(product.getPrice())
                              .append(" (ID: ").append(product.getId()).append(")\n");
                    }
                }
                result.append("\n");
            }
        }
        
        // Also show all products for reference
        List<Product> allProducts = productService.getAllProducts();
        result.append("=== ALL PRODUCTS ===\n");
        result.append("Total Products: ").append(allProducts.size()).append("\n");
        for (Product product : allProducts) {
            String categoryInfo = (product.getCategory() != null) ? 
                product.getCategory().getName() : "❌ NO CATEGORY";
            result.append(" - ").append(product.getName())
                  .append(" | Category: ").append(categoryInfo)
                  .append(" | Price: $").append(product.getPrice()).append("\n");
        }
        
        return result.toString();
    }
}
