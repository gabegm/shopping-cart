package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AdminCarouselRequest(@NotBlank String imageUrl, @NotBlank String description, boolean active) {}
