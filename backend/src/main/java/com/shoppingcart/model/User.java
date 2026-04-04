package com.shoppingcart.model;

import java.time.LocalDate;
import java.util.UUID;

public record User(
        UUID id,
        String email,
        String firstName,
        String lastName,
        int contact,
        LocalDate dob,
        String gender,
        boolean active,
        String house,
        String street,
        UUID townId,
        UUID userAccountId,
        UUID userTypeId
) {}
