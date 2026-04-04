package com.shoppingcart.service;

import com.shoppingcart.exception.BadRequestException;
import com.shoppingcart.dto.response.CartItemResponse;
import com.shoppingcart.dto.response.OrderResponse;
import com.shoppingcart.dto.response.UserProfileResponse;
import com.shoppingcart.repository.CartRepository;
import com.shoppingcart.repository.OrderRepository;
import com.shoppingcart.repository.UserRepository;
import com.shoppingcart.service.MailService;
import com.shoppingcart.service.OrderService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock OrderRepository orderRepository;
    @Mock CartRepository  cartRepository;
    @Mock UserRepository  userRepository;
    @Mock MailService     mailService;
    @InjectMocks OrderService orderService;

    private final UUID userId     = UUID.randomUUID();
    private final UUID userTypeId = UUID.randomUUID();

    @Test
    void checkout_withEmptyCart_throwsBadRequestException() {
        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of());

        assertThatThrownBy(() -> orderService.checkout(userId, userTypeId, "alice"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("empty");
    }

    @Test
    void checkout_withItems_createsOrderAndSendsEmail() {
        var cartItem = new CartItemResponse(
                UUID.randomUUID(), 2, UUID.randomUUID(), "Widget", "/img.jpg",
                10.0, 10.0, 0.2, 20.0, 100);

        var order = new OrderResponse(
                UUID.randomUUID(), 42, LocalDate.now(), "PENDING", List.of(), 20.0);

        var profile = new UserProfileResponse(
                userId, "alice", "alice@example.com", "Alice", "Smith",
                42, LocalDate.of(1990, 1, 1), "F", "1", "Main St",
                UUID.randomUUID(), "Springfield", UUID.randomUUID(), "Standard");

        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of(cartItem));
        when(orderRepository.createFromCart(userId, List.of(cartItem))).thenReturn(order);
        when(userRepository.findProfileByUserId(userId)).thenReturn(Optional.of(profile));

        orderService.checkout(userId, userTypeId, "alice");

        verify(orderRepository).createFromCart(userId, List.of(cartItem));
        verify(mailService).sendOrderConfirmation("alice@example.com", "alice", order);
    }

    @Test
    void checkout_whenProfileMissing_stillCreatesOrder_andSkipsEmail() {
        var cartItem = new CartItemResponse(
                UUID.randomUUID(), 1, UUID.randomUUID(), "Thing", "/img.jpg",
                5.0, 5.0, 0.2, 5.0, 50);
        var order = new OrderResponse(
                UUID.randomUUID(), 43, LocalDate.now(), "PENDING", List.of(), 5.0);

        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of(cartItem));
        when(orderRepository.createFromCart(any(), anyList())).thenReturn(order);
        when(userRepository.findProfileByUserId(userId)).thenReturn(Optional.empty());

        orderService.checkout(userId, userTypeId, "alice");

        verify(orderRepository).createFromCart(any(), anyList());
        verifyNoInteractions(mailService);
    }
}
