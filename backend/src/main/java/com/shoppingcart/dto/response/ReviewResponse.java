package com.shoppingcart.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record ReviewResponse(
        UUID id,
        String description,
        int rating,
        LocalDate date,
        String username
) {}
