package com.shoppingcart.model;

import java.time.LocalDate;
import java.util.UUID;

public record Review(
        UUID id,
        String description,
        int rating,
        LocalDate date,
        boolean active,
        UUID userId,
        UUID productId
) {}
