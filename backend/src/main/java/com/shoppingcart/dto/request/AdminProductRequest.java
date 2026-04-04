package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminProductRequest(
        @NotBlank String name,
        @NotBlank String description,
        @NotBlank String imageUrl,
        @NotNull Double vatRate,
        @NotNull Integer quantity,
        boolean active,
        @NotBlank String categoryId,
        String saleId
) {}
