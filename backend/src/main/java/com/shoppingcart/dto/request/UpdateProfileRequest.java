package com.shoppingcart.dto.request;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public record UpdateProfileRequest(
        @NotBlank @Email String email,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull LocalDate dob,
        @NotBlank String gender,
        @NotNull Integer contact,
        @NotBlank String house,
        @NotBlank String street,
        @NotBlank String townId
) {}
