package com.smartshop.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.smartshop.entity.EmailQueue;
import com.smartshop.repository.EmailQueueRepository;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
@Transactional
public class EmailService {
    
    @Autowired
    private JavaMailSender mailSender;
    
    @Autowired
    private EmailQueueRepository emailQueueRepository;
    
    @Async
    public void sendEmail(String to, String subject, String body) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true);
            
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(body, true); // true indicates HTML
            
            mailSender.send(message);
            System.out.println("✅ Email sent successfully to: " + to);
            
        } catch (MessagingException e) {
            System.err.println("❌ Failed to send email to " + to + ": " + e.getMessage());
            throw new RuntimeException("Failed to send email: " + e.getMessage());
        }
    }
    
    public void queueEmail(String recipientEmail, String subject, String body, String emailType) {
        EmailQueue email = new EmailQueue();
        email.setRecipientEmail(recipientEmail);
        email.setSubject(subject);
        email.setBody(body);
        email.setEmailType(emailType);
        email.setStatus("PENDING");
        
        emailQueueRepository.save(email);
        System.out.println("📧 Email queued for: " + recipientEmail);
    }
    
    @Async
    public void processEmailQueue() {
        List<EmailQueue> pendingEmails = emailQueueRepository.findByStatusOrderByCreatedAtAsc("PENDING");
        
        if (pendingEmails.isEmpty()) {
            return;
        }
        
        System.out.println("🔄 Processing " + pendingEmails.size() + " pending emails...");
        
        for (EmailQueue email : pendingEmails) {
            try {
                sendEmail(email.getRecipientEmail(), email.getSubject(), email.getBody());
                email.setStatus("SENT");
                email.setSentAt(LocalDateTime.now());
            } catch (Exception e) {
                email.setStatus("FAILED");
                System.err.println("❌ Failed to process email for " + email.getRecipientEmail() + ": " + e.getMessage());
            }
            emailQueueRepository.save(email);
        }
    }
    
    // Add this scheduled method
    @Async
    @Scheduled(fixedRate = 60000) // Process emails every 60 seconds
    public void scheduledEmailProcessing() {
        System.out.println("⏰ Checking for pending emails...");
        processEmailQueue();
    }
    
    // Specific email templates
    public void sendOrderConfirmation(String userEmail, String orderNumber, String orderDetails) {
        String subject = "Order Confirmation - #" + orderNumber;
        String body = "<h1>Thank you for your order!</h1>" +
                     "<p>Your order #" + orderNumber + " has been confirmed.</p>" +
                     "<div>" + orderDetails + "</div>" +
                     "<p>We'll notify you when your order ships.</p>";
        
        queueEmail(userEmail, subject, body, "ORDER_CONFIRMATION");
    }
    
    public void sendShippingNotification(String userEmail, String orderNumber, String trackingNumber) {
        String subject = "Your Order Has Shipped - #" + orderNumber;
        String body = "<h1>Your order is on the way!</h1>" +
                     "<p>Order #" + orderNumber + " has been shipped.</p>" +
                     "<p>Tracking number: " + trackingNumber + "</p>";
        
        queueEmail(userEmail, subject, body, "SHIPPING_NOTIFICATION");
    }
    
    // Additional email methods
    public void sendWelcomeEmail(String userEmail, String userName) {
        String subject = "Welcome to SmartShop!";
        String body = "<h1>Welcome to SmartShop, " + userName + "!</h1>" +
                     "<p>Thank you for joining our community.</p>" +
                     "<p>We're excited to have you as a customer!</p>";
        
        queueEmail(userEmail, subject, body, "WELCOME");
    }
    
    public void sendPasswordResetEmail(String userEmail, String resetToken) {
        String subject = "Password Reset Request";
        String body = "<h1>Password Reset</h1>" +
                     "<p>You requested a password reset. Use the token below:</p>" +
                     "<p><strong>Token: " + resetToken + "</strong></p>" +
                     "<p>This token will expire in 1 hour.</p>";
        
        queueEmail(userEmail, subject, body, "PASSWORD_RESET");
    }
    
    // Utility method to check queue status
    public long getPendingEmailCount() {
        return emailQueueRepository.countByStatus("PENDING");
    }
    
    // Manual trigger method
    public void triggerManualProcessing() {
        System.out.println("🚀 Manual email processing triggered");
        processEmailQueue();
    }
}