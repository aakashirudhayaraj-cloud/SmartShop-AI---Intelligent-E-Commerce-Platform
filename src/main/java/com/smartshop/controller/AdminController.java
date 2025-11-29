package com.smartshop.controller;

import com.smartshop.entity.Product;
import com.smartshop.entity.User;
import com.smartshop.entity.Order;
import com.smartshop.service.ProductService;
import com.smartshop.service.UserService;
import com.smartshop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
@RequestMapping("/admin")
public class AdminController {
    
    @Autowired
    private ProductService productService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private OrderService orderService;
    
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {
        // Add admin dashboard statistics
        long totalUsers = userService.getTotalUsers();
        long totalProducts = productService.getTotalProducts();
        long totalOrders = orderService.getTotalOrders();
        long pendingOrders = orderService.getPendingOrdersCount();
        long confirmedOrders = orderService.getConfirmedOrdersCount();
        
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("confirmedOrders", confirmedOrders);
        
        return "admin/dashboard";
    }
    
    @GetMapping("/users")
    public String userManagement(Model model) {
        List<User> users = userService.getAllUsers();
        model.addAttribute("users", users);
        return "admin/users";
    }
    
    @GetMapping("/products")
    public String productManagement(Model model) {
        List<Product> products = productService.getAllProducts();
        model.addAttribute("products", products);
        return "admin/products";
    }
    
    @GetMapping("/orders")
    public String orderManagement(Model model) {
        List<Order> orders = orderService.getAllOrders();
        model.addAttribute("orders", orders);
        return "admin/orders";
    }
    
    @GetMapping("/analytics")
    public String analyticsDashboard(Model model) {
        // Add more detailed analytics
        long totalUsers = userService.getTotalUsers();
        long totalProducts = productService.getTotalProducts();
        long totalOrders = orderService.getTotalOrders();
        long pendingOrders = orderService.getPendingOrdersCount();
        long confirmedOrders = orderService.getConfirmedOrdersCount();
        
        model.addAttribute("totalUsers", totalUsers);
        model.addAttribute("totalProducts", totalProducts);
        model.addAttribute("totalOrders", totalOrders);
        model.addAttribute("pendingOrders", pendingOrders);
        model.addAttribute("confirmedOrders", confirmedOrders);
        
        return "admin/analytics";
    }
    
    @GetMapping("/users/search")
    public String searchUsers(@RequestParam String query, Model model) {
        List<User> users = userService.searchUsers(query);
        model.addAttribute("users", users);
        model.addAttribute("searchQuery", query);
        return "admin/users";
    }
    
    @GetMapping("/products/search")
    public String searchProducts(@RequestParam String query, Model model) {
        List<Product> products = productService.searchProducts(query);
        model.addAttribute("products", products);
        model.addAttribute("searchQuery", query);
        return "admin/products";
    }
}