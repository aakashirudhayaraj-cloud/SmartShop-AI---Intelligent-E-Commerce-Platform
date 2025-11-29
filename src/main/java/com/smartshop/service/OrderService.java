
package com.smartshop.service;

import com.smartshop.entity.*;
import com.smartshop.repository.OrderRepository;
import com.smartshop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CartService cartService;

    public Order createOrderFromCart(String userEmail, Order orderDetails) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));

        Cart cart = cartService.getCart(userEmail);
        
        if (cart.getItems().isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        // Create order
        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setStatus("CONFIRMED");
        order.setOrderDate(LocalDateTime.now());
        order.setUpdatedDate(LocalDateTime.now());

        // Set shipping info from orderDetails
        order.setShippingFullName(orderDetails.getShippingFullName());
        order.setShippingAddress(orderDetails.getShippingAddress());
        order.setShippingCity(orderDetails.getShippingCity());
        order.setShippingState(orderDetails.getShippingState());
        order.setShippingZipCode(orderDetails.getShippingZipCode());
        order.setShippingCountry(orderDetails.getShippingCountry());
        order.setEmail(orderDetails.getEmail());
        order.setPhone(orderDetails.getPhone());

        // Add cart items to order
        BigDecimal totalAmount = BigDecimal.ZERO;
        for (CartItem cartItem : cart.getItems()) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(cartItem.getProduct());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(cartItem.getProduct().getPrice());
            
            order.addItem(orderItem);
            totalAmount = totalAmount.add(orderItem.getTotalPrice());
        }

        order.setTotalAmount(totalAmount);

        // Save order and clear cart
        Order savedOrder = orderRepository.save(order);
        cartService.clearCart(userEmail);

        return savedOrder;
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    public List<Order> getUserOrders(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));
        return orderRepository.findByUserOrderByOrderDateDesc(user);
    }

    public Optional<Order> getOrderByNumber(String orderNumber) {
        return orderRepository.findByOrderNumber(orderNumber);
    }

    public long getUserOrderCount(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));
        return orderRepository.countByUserId(user.getId());
    }

    public void cancelOrder(String userEmail, Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found: " + orderId));

        // Verify order belongs to user
        if (!order.getUser().getEmail().equals(userEmail)) {
            throw new RuntimeException("Access denied");
        }

        // Only allow cancellation for pending or confirmed orders
        if (!order.getStatus().equals("PENDING") && !order.getStatus().equals("CONFIRMED")) {
            throw new RuntimeException("Cannot cancel order with status: " + order.getStatus());
        }

        order.setStatus("CANCELLED");
        order.setUpdatedDate(LocalDateTime.now());
        orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByOrderDateDesc();
    }

    public long getTotalOrders() {
        return orderRepository.count();
    }

    public long getPendingOrdersCount() {
        return orderRepository.countByStatus("PENDING");
    }

    public long getConfirmedOrdersCount() {
        return orderRepository.countByStatus("CONFIRMED");
    }
}
