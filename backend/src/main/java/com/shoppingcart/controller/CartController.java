package com.shoppingcart.controller;

import com.shoppingcart.dto.request.CartItemRequest;
import com.shoppingcart.dto.response.CartResponse;
import com.shoppingcart.service.CartService;
import com.shoppingcart.service.CurrentUserResolver;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cart")
public class CartController {

    private final CartService cartService;
    private final CurrentUserResolver currentUser;

    public CartController(CartService cartService, CurrentUserResolver currentUser) {
        this.cartService = cartService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public CartResponse get() {
        return cartService.getCart(currentUser.userId(), currentUser.userTypeId());
    }

    @PostMapping
    public CartResponse add(@Valid @RequestBody CartItemRequest request) {
        return cartService.addItem(currentUser.userId(), currentUser.userTypeId(),
                request.productId(), request.quantity());
    }

    @PutMapping("/{productId}")
    public CartResponse update(@PathVariable UUID productId,
                               @Valid @RequestBody CartItemRequest request) {
        return cartService.updateItem(currentUser.userId(), currentUser.userTypeId(),
                productId, request.quantity());
    }

    @DeleteMapping("/{productId}")
    public CartResponse remove(@PathVariable UUID productId) {
        return cartService.removeItem(currentUser.userId(), currentUser.userTypeId(), productId);
    }
}
