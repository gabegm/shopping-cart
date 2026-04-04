package com.shoppingcart.model;

import java.util.UUID;

public record CartItem(UUID id, int quantity, UUID productId, UUID userId) {}
