package com.smartshop.controller;

import com.smartshop.entity.Cart;
import com.smartshop.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/cart")
public class CartController {
    
    @Autowired
    private CartService cartService;
    
    @GetMapping
    public String viewCart(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            Cart cart = cartService.getCart(authentication.getName());
            model.addAttribute("cart", cart);
            model.addAttribute("totalItems", cart.getTotalItems());
            model.addAttribute("totalPrice", cart.getTotalPrice());
            return "cart";
        } catch (Exception e) {
            model.addAttribute("error", "Error loading cart: " + e.getMessage());
            // Return empty cart on error
            model.addAttribute("cart", new Cart());
            model.addAttribute("totalItems", 0);
            model.addAttribute("totalPrice", 0.0);
            return "cart";
        }
    }
    
    @PostMapping("/add/{productId}")
    public String addToCart(@PathVariable Long productId,
                           @RequestParam(defaultValue = "1") int quantity,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            cartService.addToCart(authentication.getName(), productId, quantity);
            redirectAttributes.addFlashAttribute("success", "Product added to cart successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to add product to cart: " + e.getMessage());
        }
        
        return "redirect:/";
    }
    
    @PostMapping("/update/{itemId}")
    public String updateQuantity(@PathVariable Long itemId,
                                @RequestParam int quantity,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            cartService.updateQuantity(authentication.getName(), itemId, quantity);
            redirectAttributes.addFlashAttribute("success", "Cart updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to update cart: " + e.getMessage());
        }
        
        return "redirect:/cart";
    }
    
    @PostMapping("/remove/{itemId}")
    public String removeFromCart(@PathVariable Long itemId,
                                Authentication authentication,
                                RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            cartService.removeFromCart(authentication.getName(), itemId);
            redirectAttributes.addFlashAttribute("success", "Item removed from cart!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to remove item: " + e.getMessage());
        }
        
        return "redirect:/cart";
    }
    
    @PostMapping("/clear")
    public String clearCart(Authentication authentication, RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            cartService.clearCart(authentication.getName());
            redirectAttributes.addFlashAttribute("success", "Cart cleared successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Failed to clear cart: " + e.getMessage());
        }
        
        return "redirect:/cart";
    }
    
    // Debug endpoint
    @GetMapping("/debug")
    @ResponseBody
    public String debugCart(Authentication authentication) {
        if (authentication == null) {
            return "No user authenticated";
        }
        
        try {
            Cart cart = cartService.getCart(authentication.getName());
            return String.format(
                "Cart Debug - ID: %d, User: %s, Items: %d, Total: $%.2f",
                cart.getId(),
                cart.getUser().getEmail(),
                cart.getItems().size(),
                cart.getTotalPrice()
            );
        } catch (Exception e) {
            return "Error: " + e.getMessage();
        }
    }
}