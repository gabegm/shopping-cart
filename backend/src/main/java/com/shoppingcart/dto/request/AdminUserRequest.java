package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminUserRequest(boolean active, @NotBlank String userTypeId) {}
