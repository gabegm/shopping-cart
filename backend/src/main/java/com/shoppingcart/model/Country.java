package com.shoppingcart.model;

import java.util.UUID;

public record Country(UUID id, String name, boolean active) {}
