package com.shoppingcart.service;

import com.shoppingcart.dto.request.AdminOrderStatusRequest;
import com.shoppingcart.dto.response.OrderResponse;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminOrderServiceTest {

    @Mock OrderRepository orderRepository;
    @InjectMocks AdminOrderService service;

    private final UUID orderId = UUID.randomUUID();

    private OrderResponse stubOrder() {
        return new OrderResponse(orderId, 1, LocalDate.now(), "PENDING", List.of(), 50.0);
    }

    @Test
    void getAll_returnsAllOrders() {
        when(orderRepository.findAllOrders()).thenReturn(List.of(stubOrder()));
        assertThat(service.getAll()).hasSize(1);
    }

    @Test
    void getById_whenFound_returnsOrder() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(stubOrder()));
        assertThat(service.getById(orderId).id()).isEqualTo(orderId);
    }

    @Test
    void getById_whenNotFound_throws() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(orderId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateStatus_whenFound_callsUpdateStatus() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.of(stubOrder()));
        var req = new AdminOrderStatusRequest("SHIPPED");
        service.updateStatus(orderId, req);
        verify(orderRepository).updateStatus(orderId, "SHIPPED");
    }

    @Test
    void updateStatus_whenNotFound_throws() {
        when(orderRepository.findById(orderId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.updateStatus(orderId, new AdminOrderStatusRequest("SHIPPED")))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(orderRepository, never()).updateStatus(any(), any());
    }
}
