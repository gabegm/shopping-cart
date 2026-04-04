package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AdminUserTypeRequest(@NotBlank String name, boolean active) {}
