package com.smartshop.service;

import com.smartshop.entity.Order;
import com.smartshop.entity.Payment;
import com.smartshop.repository.OrderRepository;
import com.smartshop.repository.PaymentRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Charge;
import com.stripe.param.ChargeCreateParams;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Optional;

@Service
@Transactional
public class PaymentService {
    
    @Value("${stripe.secret.key:sk_test_default}")
    private String stripeSecretKey;
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private OrderRepository orderRepository;
    
    public Payment processPayment(Long orderId, String token, String paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        try {
            Stripe.apiKey = stripeSecretKey;
            
            // Create charge params
            ChargeCreateParams params = ChargeCreateParams.builder()
                    .setAmount(convertToCents(order.getTotalAmount()))
                    .setCurrency("usd")
                    .setDescription("Order #" + order.getOrderNumber())
                    .setSource(token)
                    .build();
            
            // Create charge
            Charge charge = Charge.create(params);
            
            // Save payment record
            Payment payment = new Payment();
            payment.setOrder(order);
            payment.setPaymentMethod(paymentMethod);
            payment.setPaymentStatus(charge.getPaid() ? "SUCCESS" : "FAILED");
            payment.setAmount(order.getTotalAmount());
            payment.setTransactionId(charge.getId());
            
            Payment savedPayment = paymentRepository.save(payment);
            
            // Update order status
            if (charge.getPaid()) {
                order.setStatus("PAID");
                orderRepository.save(order);
            }
            
            return savedPayment;
            
        } catch (StripeException e) {
            throw new RuntimeException("Payment processing failed: " + e.getMessage());
        }
    }
    
    private Long convertToCents(BigDecimal amount) {
        if (amount == null) {
            return 0L;
        }
        return amount.multiply(BigDecimal.valueOf(100)).longValue();
    }
    
    public Payment getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
    }
    
    public boolean isOrderPaid(Long orderId) {
        return paymentRepository.findByOrderIdAndPaymentStatus(orderId, "SUCCESS").isPresent();
    }
    
    // Mock payment method for testing (remove when using real Stripe)
    public Payment processMockPayment(Long orderId, String paymentMethod) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        
        Payment payment = new Payment();
        payment.setOrder(order);
        payment.setPaymentMethod(paymentMethod);
        payment.setPaymentStatus("SUCCESS");
        payment.setAmount(order.getTotalAmount());
        payment.setTransactionId("mock_" + System.currentTimeMillis());
        
        Payment savedPayment = paymentRepository.save(payment);
        
        // Update order status
        order.setStatus("PAID");
        orderRepository.save(order);
        
        return savedPayment;
    }
}