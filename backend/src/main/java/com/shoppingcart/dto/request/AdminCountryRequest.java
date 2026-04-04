package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AdminCountryRequest(@NotBlank String name, boolean active) {}
