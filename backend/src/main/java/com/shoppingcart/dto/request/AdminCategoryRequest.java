package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AdminCategoryRequest(
        @NotBlank String id,
        @NotBlank String name,
        boolean active,
        String parentId
) {}
