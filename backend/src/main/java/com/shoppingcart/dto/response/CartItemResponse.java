package com.shoppingcart.dto.response;

import java.util.UUID;

public record CartItemResponse(
        UUID id,
        int quantity,
        UUID productId,
        String productName,
        String imageUrl,
        double unitPrice,
        double effectiveUnitPrice,
        double vatRate,
        double lineTotal,
        int stock
) {}
