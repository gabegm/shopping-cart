package com.shoppingcart.dto.response;

import java.util.UUID;

public record OrderItemResponse(
        UUID productId,
        String productName,
        int quantity,
        double unitPrice,
        double vatRate,
        double lineTotal
) {}
