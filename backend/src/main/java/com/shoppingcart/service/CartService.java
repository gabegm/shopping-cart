package com.shoppingcart.service;

import com.shoppingcart.dto.response.CartItemResponse;
import com.shoppingcart.dto.response.CartResponse;
import com.shoppingcart.exception.BadRequestException;
import com.shoppingcart.repository.CartRepository;
import com.shoppingcart.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.productRepository = productRepository;
    }

    public CartResponse getCart(UUID userId, UUID userTypeId) {
        List<CartItemResponse> items = cartRepository.findByUserId(userId, userTypeId);
        return toCartResponse(items);
    }

    public CartResponse addItem(UUID userId, UUID userTypeId, UUID productId, int quantity) {
        var product = productRepository.findById(productId)
                .orElseThrow(() -> new BadRequestException("Product not found: " + productId));
        if (!product.active()) throw new BadRequestException("Product is not available");
        if (product.quantity() < quantity) throw new BadRequestException("Insufficient stock");

        cartRepository.addOrUpdateItem(userId, productId, quantity);
        return getCart(userId, userTypeId);
    }

    public CartResponse updateItem(UUID userId, UUID userTypeId, UUID productId, int quantity) {
        if (quantity <= 0) {
            cartRepository.removeItem(userId, productId);
        } else {
            cartRepository.updateQuantity(userId, productId, quantity);
        }
        return getCart(userId, userTypeId);
    }

    public CartResponse removeItem(UUID userId, UUID userTypeId, UUID productId) {
        cartRepository.removeItem(userId, productId);
        return getCart(userId, userTypeId);
    }

    private CartResponse toCartResponse(List<CartItemResponse> items) {
        double subtotal = items.stream().mapToDouble(i -> i.effectiveUnitPrice() * i.quantity()).sum();
        double vat      = items.stream().mapToDouble(i ->
                i.effectiveUnitPrice() * i.quantity() * (i.vatRate() / 100.0)).sum();
        return new CartResponse(items, subtotal, vat, subtotal + vat);
    }
}
