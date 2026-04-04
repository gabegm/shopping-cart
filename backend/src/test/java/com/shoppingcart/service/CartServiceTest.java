package com.shoppingcart.service;

import com.shoppingcart.dto.response.CartItemResponse;
import com.shoppingcart.dto.response.CartResponse;
import com.shoppingcart.exception.BadRequestException;
import com.shoppingcart.model.Product;
import com.shoppingcart.repository.CartRepository;
import com.shoppingcart.repository.ProductRepository;
import com.shoppingcart.service.CartService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock CartRepository    cartRepository;
    @Mock ProductRepository productRepository;
    @InjectMocks CartService cartService;

    private final UUID userId     = UUID.randomUUID();
    private final UUID userTypeId = UUID.randomUUID();
    private final UUID productId  = UUID.randomUUID();

    private Product activeProduct(int stock) {
        return new Product(productId, "Widget", "desc", "img.jpg", 20.0, stock, true, "cat-1", null);
    }

    private CartItemResponse cartItem(double effectivePrice, double vatRate, int qty) {
        return new CartItemResponse(UUID.randomUUID(), qty, productId, "Widget",
                "img.jpg", effectivePrice, effectivePrice, vatRate, effectivePrice * qty, 10);
    }

    // ── getCart ───────────────────────────────────────────────────────────────

    @Test
    void getCart_aggregatesSubtotalVatAndTotal() {
        // 2 × €10.00 at 20% VAT
        when(cartRepository.findByUserId(userId, userTypeId))
                .thenReturn(List.of(cartItem(10.0, 20.0, 2)));

        CartResponse cart = cartService.getCart(userId, userTypeId);

        assertThat(cart.subtotal()).isEqualTo(20.0);
        assertThat(cart.vat()).isCloseTo(4.0, org.assertj.core.data.Offset.offset(0.001));
        assertThat(cart.total()).isCloseTo(24.0, org.assertj.core.data.Offset.offset(0.001));
        assertThat(cart.items()).hasSize(1);
    }

    @Test
    void getCart_whenEmpty_returnsZeroTotals() {
        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of());

        CartResponse cart = cartService.getCart(userId, userTypeId);

        assertThat(cart.subtotal()).isEqualTo(0.0);
        assertThat(cart.total()).isEqualTo(0.0);
        assertThat(cart.items()).isEmpty();
    }

    // ── addItem ───────────────────────────────────────────────────────────────

    @Test
    void addItem_withValidProductAndStock_addsToCart() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(activeProduct(10)));
        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of());

        cartService.addItem(userId, userTypeId, productId, 3);

        verify(cartRepository).addOrUpdateItem(userId, productId, 3);
    }

    @Test
    void addItem_whenProductNotFound_throwsBadRequest() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> cartService.addItem(userId, userTypeId, productId, 1))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Product not found");
    }

    @Test
    void addItem_whenProductInactive_throwsBadRequest() {
        var inactive = new Product(productId, "X", "", "", 0, 5, false, "cat", null);
        when(productRepository.findById(productId)).thenReturn(Optional.of(inactive));

        assertThatThrownBy(() -> cartService.addItem(userId, userTypeId, productId, 1))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("not available");
    }

    @Test
    void addItem_whenInsufficientStock_throwsBadRequest() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(activeProduct(2)));

        assertThatThrownBy(() -> cartService.addItem(userId, userTypeId, productId, 5))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("stock");
    }

    // ── updateItem ────────────────────────────────────────────────────────────

    @Test
    void updateItem_withPositiveQuantity_callsUpdateQuantity() {
        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of());

        cartService.updateItem(userId, userTypeId, productId, 3);

        verify(cartRepository).updateQuantity(userId, productId, 3);
        verify(cartRepository, never()).removeItem(any(), any());
    }

    @Test
    void updateItem_withZeroQuantity_removesItem() {
        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of());

        cartService.updateItem(userId, userTypeId, productId, 0);

        verify(cartRepository).removeItem(userId, productId);
        verify(cartRepository, never()).updateQuantity(any(), any(), anyInt());
    }

    @Test
    void updateItem_withNegativeQuantity_removesItem() {
        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of());

        cartService.updateItem(userId, userTypeId, productId, -1);

        verify(cartRepository).removeItem(userId, productId);
    }

    // ── removeItem ────────────────────────────────────────────────────────────

    @Test
    void removeItem_callsRemoveAndReturnsUpdatedCart() {
        when(cartRepository.findByUserId(userId, userTypeId)).thenReturn(List.of());

        CartResponse cart = cartService.removeItem(userId, userTypeId, productId);

        verify(cartRepository).removeItem(userId, productId);
        assertThat(cart.items()).isEmpty();
    }
}
