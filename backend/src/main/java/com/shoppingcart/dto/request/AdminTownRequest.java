package com.shoppingcart.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record AdminTownRequest(@NotBlank String name, boolean active, @NotNull UUID countryId) {}
