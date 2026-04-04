package com.shoppingcart.service;

import com.shoppingcart.dto.response.OrderResponse;
import com.shoppingcart.exception.BadRequestException;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.repository.CartRepository;
import com.shoppingcart.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;

    public OrderService(OrderRepository orderRepository, CartRepository cartRepository) {
        this.orderRepository = orderRepository;
        this.cartRepository = cartRepository;
    }

    public List<OrderResponse> getOrdersForUser(UUID userId) {
        return orderRepository.findByUserId(userId);
    }

    public OrderResponse getOrder(UUID orderId, UUID userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + orderId));
    }

    public OrderResponse checkout(UUID userId, UUID userTypeId) {
        var cartItems = cartRepository.findByUserId(userId, userTypeId);
        if (cartItems.isEmpty()) throw new BadRequestException("Cart is empty");
        return orderRepository.createFromCart(userId, cartItems);
    }
}
