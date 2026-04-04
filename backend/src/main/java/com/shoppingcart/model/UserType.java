package com.shoppingcart.model;

import java.util.UUID;

public record UserType(UUID id, String name, boolean active) {}
