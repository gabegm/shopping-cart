package com.shoppingcart.model;

import java.util.UUID;

public record OrderDetail(
        UUID id,
        int productQuantity,
        double productPrice,
        double productVatRate,
        UUID orderId,
        UUID productId
) {}
