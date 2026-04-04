package com.shoppingcart.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UpdateProfileRequest(
        @NotBlank @Email String email,
        @NotNull Integer contact,
        @NotBlank String house,
        @NotBlank String street,
        @NotBlank String townId
) {}
