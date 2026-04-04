package com.shoppingcart.model;

import java.util.UUID;

public record Product(
        UUID id,
        String name,
        String description,
        String imageUrl,
        double vatRate,
        int quantity,
        boolean active,
        String categoryId,
        UUID saleId
) {}
