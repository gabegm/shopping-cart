package com.shoppingcart.model;

import java.util.UUID;

public record Audit(UUID id, String description, String type, UUID userId) {}
