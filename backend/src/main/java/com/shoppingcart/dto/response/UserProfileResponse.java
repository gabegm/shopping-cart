package com.shoppingcart.dto.response;

import java.time.LocalDate;
import java.util.UUID;

public record UserProfileResponse(
        UUID id,
        String username,
        String email,
        String firstName,
        String lastName,
        int contact,
        LocalDate dob,
        String gender,
        String house,
        String street,
        UUID townId,
        String townName,
        UUID userTypeId,
        String userTypeName
) {}
