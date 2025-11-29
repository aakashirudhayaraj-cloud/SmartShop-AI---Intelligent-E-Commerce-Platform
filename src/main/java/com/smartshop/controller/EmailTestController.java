
//package com.smartshop.controller;
//
//import com.smartshop.service.EmailService;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.web.bind.annotation.GetMapping;
//import org.springframework.web.bind.annotation.RequestMapping;
//import org.springframework.web.bind.annotation.RequestParam;
//import org.springframework.web.bind.annotation.RestController;
//
//@RestController
//@RequestMapping("/api/email-test")
//public class EmailTestController {
//    
//    @Autowired
//    private EmailService emailService;
//    
//    @GetMapping("/send")
//    public String sendTestEmail(@RequestParam String email) {
//        try {
//            emailService.sendOrderConfirmation(email, "TEST-123", 
//                "<p>This is a test order confirmation email.</p>");
//            return "Test email queued successfully!";
//        } catch (Exception e) {
//            return "Error: " + e.getMessage();
//        }
//    }
//    
//    @GetMapping("/process")
//    public String processQueue() {
//        try {
//            emailService.processEmailQueue();
//            return "Email queue processing triggered!";
//        } catch (Exception e) {
//            return "Error: " + e.getMessage();
//        }
//    }
//}
