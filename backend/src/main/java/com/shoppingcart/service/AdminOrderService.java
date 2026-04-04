package com.shoppingcart.service;

import com.shoppingcart.dto.request.AdminOrderStatusRequest;
import com.shoppingcart.dto.response.OrderResponse;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.repository.OrderRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AdminOrderService {
    private final OrderRepository orderRepository;

    public AdminOrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public List<OrderResponse> getAll() {
        return orderRepository.findAllOrders();
    }

    public OrderResponse getById(UUID id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
    }

    public void updateStatus(UUID id, AdminOrderStatusRequest req) {
        orderRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Order not found: " + id));
        orderRepository.updateStatus(id, req.status());
    }
}
