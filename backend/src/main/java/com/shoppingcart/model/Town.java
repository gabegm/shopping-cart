package com.shoppingcart.model;

import java.util.UUID;

public record Town(UUID id, String name, boolean active, UUID countryId) {}
