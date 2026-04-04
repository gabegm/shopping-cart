package com.shoppingcart.model;

import java.util.UUID;

public record Role(UUID id, String code, String name, boolean active) {}
