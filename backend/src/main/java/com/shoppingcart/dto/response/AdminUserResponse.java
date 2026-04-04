package com.shoppingcart.dto.response;

import java.util.List;
import java.util.UUID;

public record AdminUserResponse(
        UUID id,
        String username,
        String email,
        String firstName,
        String lastName,
        boolean active,
        String userTypeName,
        List<String> roles
) {}
