package com.smartshop.controller;

import com.smartshop.entity.Product;
import com.smartshop.service.CartService;
import com.smartshop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
public class HomeController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private CartService cartService;

    @GetMapping("/")
    public String home(Model model, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            // Get all products
            List<Product> products = productService.getAllProducts();
            model.addAttribute("products", products);
            
            // Add cart item count for badge
            if (authentication != null && authentication.isAuthenticated()) {
                try {
                    var cart = cartService.getCart(authentication.getName());
                    model.addAttribute("totalItems", cart.getTotalItems());
                } catch (Exception e) {
                    model.addAttribute("totalItems", 0);
                    System.err.println("Error getting cart: " + e.getMessage());
                }
            } else {
                model.addAttribute("totalItems", 0);
            }
            
            // Check for success messages from redirects
            if (redirectAttributes.containsAttribute("success")) {
                model.addAttribute("success", redirectAttributes.getAttribute("success"));
            }
            if (redirectAttributes.containsAttribute("error")) {
                model.addAttribute("error", redirectAttributes.getAttribute("error"));
            }
            
        } catch (Exception e) {
            model.addAttribute("error", "Error loading products: " + e.getMessage());
            model.addAttribute("products", List.of());
            model.addAttribute("totalItems", 0);
        }
        
        return "index";
    }
    
    @GetMapping("/products/{id}")
    public String productDetail(@PathVariable Long id, Model model, Authentication authentication) {
        try {
            Product product = productService.getProductById(id);
            if (product == null) {
                return "redirect:/";
            }
            
            model.addAttribute("product", product);
            
            // Add cart item count for badge
            if (authentication != null && authentication.isAuthenticated()) {
                try {
                    var cart = cartService.getCart(authentication.getName());
                    model.addAttribute("totalItems", cart.getTotalItems());
                } catch (Exception e) {
                    model.addAttribute("totalItems", 0);
                }
            } else {
                model.addAttribute("totalItems", 0);
            }
            
            return "product-detail";
            
        } catch (Exception e) {
            return "redirect:/";
        }
    }
}