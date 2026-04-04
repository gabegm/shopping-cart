package com.shoppingcart.service;

import com.shoppingcart.dto.response.OrderResponse;
import com.shoppingcart.exception.BadRequestException;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.repository.CartRepository;
import com.shoppingcart.repository.OrderRepository;
import com.shoppingcart.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final MailService mailService;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository,
                        UserRepository userRepository, MailService mailService) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.mailService = mailService;
    }

    public List<OrderResponse> getOrdersForUser(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    public OrderResponse getOrder(UUID orderId, UUID userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    public OrderResponse checkout(UUID userId, UUID userTypeId, String username) {
        var cartItems = cartRepository.findByUserId(userId, userTypeId);
        if (cartItems.isEmpty()) throw new BadRequestException("Cart is empty");
        OrderResponse order = orderRepository.createFromCart(userId, cartItems);
        userRepository.findProfileByUserId(userId).ifPresent(profile ->
                mailService.sendOrderConfirmation(profile.email(), username, order));
        return order;
    }
}
