package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record AdminSaleRequest(
        @NotNull Double value,
        @NotNull LocalDate startDate,
        @NotNull LocalDate stopDate,
        boolean active
) {}
