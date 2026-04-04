package com.shoppingcart.controller;

import com.shoppingcart.dto.response.OrderResponse;
import com.shoppingcart.service.CurrentUserResolver;
import com.shoppingcart.service.OrderService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;
    private final CurrentUserResolver currentUser;

    public OrderController(OrderService orderService, CurrentUserResolver currentUser) {
        this.orderService = orderService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<OrderResponse> list() {
        return orderService.getOrdersForUser(currentUser.userId());
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable UUID id) {
        return orderService.getOrder(id, currentUser.userId());
    }

    @PostMapping("/checkout")
    public OrderResponse checkout() {
        return orderService.checkout(currentUser.userId(), currentUser.userTypeId(), currentUser.username());
    }
}
