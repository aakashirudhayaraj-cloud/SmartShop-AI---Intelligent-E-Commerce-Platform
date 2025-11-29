package com.smartshop.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.smartshop.service.ReviewService;

@Controller
@RequestMapping("/reviews")
public class ReviewController {
    
    @Autowired
    private ReviewService reviewService;
    
    @PostMapping("/add/{productId}")
    public String addReview(@PathVariable Long productId,
                           @RequestParam int rating,
                           @RequestParam String comment,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            reviewService.addReview(authentication.getName(), productId, rating, comment);
            redirectAttributes.addFlashAttribute("success", "Review added successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error adding review: " + e.getMessage());
        }
        
        return "redirect:/products/" + productId;
    }
    
    @PostMapping("/delete/{reviewId}")
    public String deleteReview(@PathVariable Long reviewId,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return "redirect:/login";
        }
        
        try {
            reviewService.deleteReview(authentication.getName(), reviewId);
            redirectAttributes.addFlashAttribute("success", "Review deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Error deleting review: " + e.getMessage());
        }
        
        return "redirect:/user/profile";
    }
}