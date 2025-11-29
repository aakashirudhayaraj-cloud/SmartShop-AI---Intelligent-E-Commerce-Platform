package com.smartshop.controller;

import com.smartshop.entity.Product;
import com.smartshop.service.WishlistService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/wishlist")
public class WishlistController {
    
    @Autowired
    private WishlistService wishlistService;
    
    @GetMapping
    public String viewWishlist(Authentication authentication, Model model) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        List<Product> wishlistProducts = wishlistService.getWishlistProducts(authentication.getName());
        int wishlistCount = wishlistService.getWishlistCount(authentication.getName());
        
        model.addAttribute("wishlistProducts", wishlistProducts);
        model.addAttribute("wishlistCount", wishlistCount);
        
        return "wishlist";
    }
    
    @PostMapping("/add/{productId}")
    public String addToWishlist(@PathVariable Long productId,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            wishlistService.addToWishlist(authentication.getName(), productId);
            redirectAttributes.addFlashAttribute("success", "Product added to wishlist!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding to wishlist: " + e.getMessage());
        }
        
        return "redirect:/products";
    }
    
    @PostMapping("/remove/{productId}")
    public String removeFromWishlist(@PathVariable Long productId,
                                    Authentication authentication,
                                    RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            wishlistService.removeFromWishlist(authentication.getName(), productId);
            redirectAttributes.addFlashAttribute("success", "Product removed from wishlist!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error removing from wishlist: " + e.getMessage());
        }
        
        return "redirect:/wishlist";
    }
    
    @PostMapping("/clear")
    public String clearWishlist(Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            wishlistService.clearWishlist(authentication.getName());
            redirectAttributes.addFlashAttribute("success", "Wishlist cleared!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error clearing wishlist: " + e.getMessage());
        }
        
        return "redirect:/wishlist";
    }
    
    @PostMapping("/toggle/{productId}")
    public String toggleWishlist(@PathVariable Long productId,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            String userEmail = authentication.getName();
            if (wishlistService.isProductInWishlist(userEmail, productId)) {
                wishlistService.removeFromWishlist(userEmail, productId);
                redirectAttributes.addFlashAttribute("success", "Product removed from wishlist!");
            } else {
                wishlistService.addToWishlist(userEmail, productId);
                redirectAttributes.addFlashAttribute("success", "Product added to wishlist!");
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error updating wishlist: " + e.getMessage());
        }
        
        return "redirect:/products";
    }
}