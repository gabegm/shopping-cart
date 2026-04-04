package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AdminRoleRequest(@NotBlank String code, @NotBlank String name, boolean active) {}
