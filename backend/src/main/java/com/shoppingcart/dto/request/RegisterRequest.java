package com.shoppingcart.dto.request;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public record RegisterRequest(
        @NotBlank String username,
        @NotBlank @Size(min = 8) String password,
        @NotBlank @Email String email,
        @NotBlank String firstName,
        @NotBlank String lastName,
        @NotNull @Past LocalDate dob,
        @NotBlank String gender,
        @NotNull Integer contact,
        @NotBlank String house,
        @NotBlank String street,
        @NotBlank String townId
) {}
