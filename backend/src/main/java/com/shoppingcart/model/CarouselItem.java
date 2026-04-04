package com.shoppingcart.model;

import java.util.UUID;

public record CarouselItem(UUID id, String imageUrl, String description, boolean active) {}
