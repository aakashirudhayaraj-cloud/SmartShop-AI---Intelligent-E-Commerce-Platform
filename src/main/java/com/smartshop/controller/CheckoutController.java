package com.smartshop.controller;

import com.smartshop.entity.Cart;
import com.smartshop.entity.Order;
import com.smartshop.service.CartService;
import com.smartshop.service.OrderService;
import com.smartshop.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {
    
    @Autowired
    private CartService cartService;
    
    @Autowired
    private OrderService orderService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping
    public String showCheckout(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            Cart cart = cartService.getCart(authentication.getName());
            
            if (cart.getItems().isEmpty()) {
                return "redirect:/cart";
            }
            
            // Pre-fill user information
            var userOptional = userService.findByEmail(authentication.getName());
            if (userOptional.isPresent()) {
                var user = userOptional.get();
                model.addAttribute("userEmail", user.getEmail());
                model.addAttribute("userFirstName", user.getFirstName());
                model.addAttribute("userLastName", user.getLastName());
            }
            
            model.addAttribute("cart", cart);
            model.addAttribute("order", new Order());
            model.addAttribute("totalItems", cart.getTotalItems());
            model.addAttribute("totalPrice", cart.getTotalPrice());
            
            return "checkout";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error loading checkout: " + e.getMessage());
            return "redirect:/cart";
        }
    }
    
    @PostMapping("/process")
    public String processCheckout(@ModelAttribute Order order,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            // Validate required fields
            if (order.getShippingFullName() == null || order.getShippingFullName().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Full name is required");
                return "redirect:/checkout";
            }
            
            if (order.getShippingAddress() == null || order.getShippingAddress().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Shipping address is required");
                return "redirect:/checkout";
            }
            
            if (order.getEmail() == null || order.getEmail().trim().isEmpty()) {
                redirectAttributes.addFlashAttribute("error", "Email is required");
                return "redirect:/checkout";
            }
            
            // Create order from cart
            Order createdOrder = orderService.createOrderFromCart(authentication.getName(), order);
            
            redirectAttributes.addFlashAttribute("success", "Order placed successfully!");
            redirectAttributes.addAttribute("orderNumber", createdOrder.getOrderNumber());
            
            return "redirect:/order/confirmation";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error processing order: " + e.getMessage());
            return "redirect:/checkout";
        }
    }
}