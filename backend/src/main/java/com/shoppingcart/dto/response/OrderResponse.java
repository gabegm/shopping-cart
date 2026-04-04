package com.shoppingcart.dto.response;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record OrderResponse(
        UUID id,
        int number,
        LocalDate date,
        String status,
        List<OrderItemResponse> items,
        double total
) {}
