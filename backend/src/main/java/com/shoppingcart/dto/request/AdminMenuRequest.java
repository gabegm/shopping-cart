package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AdminMenuRequest(
        @NotBlank String id,
        @NotBlank String name,
        boolean active,
        @NotBlank String actionName,
        @NotBlank String controllerName,
        String parentId
) {}
