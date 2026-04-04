package com.shoppingcart.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record ProductResponse(
        UUID id,
        String name,
        String description,
        String imageUrl,
        double vatRate,
        int quantity,
        String categoryId,
        String categoryName,
        UUID saleId,
        Double saleValue,
        LocalDate saleStart,
        LocalDate saleStop,
        double price,
        double effectivePrice,
        double avgRating,
        long reviewCount
) {}
