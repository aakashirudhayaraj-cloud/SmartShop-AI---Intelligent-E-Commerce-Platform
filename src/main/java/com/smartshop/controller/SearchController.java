package com.smartshop.controller;

import com.smartshop.entity.Product;
import com.smartshop.service.CategoryService;
import com.smartshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import java.util.List;

@Controller
public class SearchController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CategoryService categoryService;
    
    @GetMapping("/search")
    public String searchProducts(@RequestParam(value = "q", required = false) String query,
                                @RequestParam(value = "category", required = false) Long categoryId,
                                @RequestParam(value = "minPrice", required = false) Double minPrice,
                                @RequestParam(value = "maxPrice", required = false) Double maxPrice,
                                Model model) {
        
        List<Product> products;
        String searchType = "all";
        
        if (query != null && !query.trim().isEmpty()) {
            // Search by query
            products = productService.searchProducts(query);
            model.addAttribute("searchQuery", query);
            searchType = "search";
        } else if (categoryId != null) {
            // Filter by category
            products = productService.getProductsByCategoryId(categoryId);
            searchType = "category";
        } else if (minPrice != null && maxPrice != null) {
            // Filter by price range
            products = productService.getProductsByPriceRange(minPrice, maxPrice);
            searchType = "price";
        } else {
            // Show all products if no filters
            products = productService.getAllProducts();
            searchType = "all";
        }
        
        model.addAttribute("products", products);
        model.addAttribute("categories", categoryService.getAllCategories());
        model.addAttribute("totalResults", products.size());
        model.addAttribute("searchType", searchType);
        
        return "search-results";
    }
}