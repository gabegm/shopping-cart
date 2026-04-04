package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminOrderStatusRequest;
import com.shoppingcart.dto.response.OrderResponse;
import com.shoppingcart.service.AdminOrderService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import com.shoppingcart.dto.response.PageResponse;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/orders")
@PreAuthorize("hasRole('ADM')")
public class AdminOrderController {
    private final AdminOrderService service;

    public AdminOrderController(AdminOrderService service) {
        this.service = service;
    }

    @GetMapping
    public PageResponse<OrderResponse> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "25") int size) {
        return PageResponse.of(service.getAll(), page, size);
    }

    @GetMapping("/{id}")
    public OrderResponse getById(@PathVariable UUID id) { return service.getById(id); }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable UUID id, @Valid @RequestBody AdminOrderStatusRequest req) {
        service.updateStatus(id, req);
        return ResponseEntity.noContent().build();
    }
}
