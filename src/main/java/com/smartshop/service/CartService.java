
package com.smartshop.service;

import com.smartshop.entity.Cart;
import com.smartshop.entity.CartItem;
import com.smartshop.entity.Product;
import com.smartshop.entity.User;
import com.smartshop.repository.CartRepository;
import com.smartshop.repository.ProductRepository;
import com.smartshop.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private ProductRepository productRepository;

    public Cart getCart(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new RuntimeException("User not found: " + userEmail));
        
        return cartRepository.findByUser(user)
                .orElseGet(() -> createNewCart(user));
    }

    private Cart createNewCart(User user) {
        Cart cart = new Cart(user);
        return cartRepository.save(cart);
    }

    public void addToCart(String userEmail, Long productId, int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be positive");
        }

        Cart cart = getCart(userEmail);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Product not found: " + productId));

        // Check if product already in cart
        Optional<CartItem> existingItem = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst();

        if (existingItem.isPresent()) {
            // Update quantity
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            // Add new item
            CartItem newItem = new CartItem(cart, product, quantity);
            cart.addItem(newItem);
        }

        cartRepository.save(cart);
    }

    public void updateQuantity(String userEmail, Long itemId, int quantity) {
        if (quantity <= 0) {
            removeFromCart(userEmail, itemId);
            return;
        }

        Cart cart = getCart(userEmail);
        CartItem item = cart.getItems().stream()
                .filter(cartItem -> cartItem.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found: " + itemId));

        item.setQuantity(quantity);
        cartRepository.save(cart);
    }

    public void removeFromCart(String userEmail, Long itemId) {
        Cart cart = getCart(userEmail);
        CartItem item = cart.getItems().stream()
                .filter(cartItem -> cartItem.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Cart item not found: " + itemId));

        cart.removeItem(item);
        cartRepository.save(cart);
    }

    public void clearCart(String userEmail) {
        Cart cart = getCart(userEmail);
        cart.getItems().clear();
        cartRepository.save(cart);
    }
}
