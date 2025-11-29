package com.smartshop.controller;

import com.smartshop.entity.Order;
import com.smartshop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/order")
public class OrderController {
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping("/confirmation")
    public String orderConfirmation(@RequestParam String orderNumber,
                                   Model model,
                                   Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            Optional<Order> orderOptional = orderService.getOrderByNumber(orderNumber);
            
            if (orderOptional.isEmpty()) {
                model.addAttribute("error", "Order not found");
                return "redirect:/";
            }
            
            Order order = orderOptional.get();
            
            // Verify order belongs to user
            if (!order.getUser().getEmail().equals(authentication.getName())) {
                model.addAttribute("error", "Access denied");
                return "redirect:/";
            }
            
            model.addAttribute("order", order);
            model.addAttribute("totalItems", order.getTotalItems());
            
            return "order-confirmation";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error loading order confirmation: " + e.getMessage());
            return "redirect:/";
        }
    }
    
    @GetMapping("/history")
    public String orderHistory(Model model, Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            List<Order> orders = orderService.getUserOrders(authentication.getName());
            long orderCount = orderService.getUserOrderCount(authentication.getName());
            
            model.addAttribute("orders", orders);
            model.addAttribute("orderCount", orderCount);
            model.addAttribute("totalItems", 0); // Cart is empty after checkout
            
            return "order-history";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error loading order history: " + e.getMessage());
            model.addAttribute("orders", List.of());
            model.addAttribute("orderCount", 0L);
            return "order-history";
        }
    }
    
    @GetMapping("/details/{orderNumber}")
    public String orderDetails(@PathVariable String orderNumber,
                              Model model,
                              Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            Optional<Order> orderOptional = orderService.getOrderByNumber(orderNumber);
            
            if (orderOptional.isEmpty()) {
                model.addAttribute("error", "Order not found");
                return "redirect:/order/history";
            }
            
            Order order = orderOptional.get();
            
            // Verify order belongs to user
            if (!order.getUser().getEmail().equals(authentication.getName())) {
                model.addAttribute("error", "Access denied");
                return "redirect:/order/history";
            }
            
            model.addAttribute("order", order);
            model.addAttribute("totalItems", 0);
            
            return "order-details";
            
        } catch (Exception e) {
            model.addAttribute("error", "Error loading order details: " + e.getMessage());
            return "redirect:/order/history";
        }
    }
    
    @PostMapping("/cancel/{orderId}")
    public String cancelOrder(@PathVariable Long orderId,
                            Authentication authentication,
                            RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            orderService.cancelOrder(authentication.getName(), orderId);
            redirectAttributes.addFlashAttribute("success", "Order cancelled successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error cancelling order: " + e.getMessage());
        }
        
        return "redirect:/order/history";
    }
}