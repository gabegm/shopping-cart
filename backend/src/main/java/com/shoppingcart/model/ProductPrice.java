package com.shoppingcart.model;

import java.util.UUID;

public record ProductPrice(UUID productId, UUID userTypeId, double price) {}
