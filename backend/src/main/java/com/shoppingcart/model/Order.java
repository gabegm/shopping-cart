package com.shoppingcart.model;

import java.time.LocalDate;
import java.util.UUID;

public record Order(UUID id, LocalDate date, String status, int number, UUID userId) {}
