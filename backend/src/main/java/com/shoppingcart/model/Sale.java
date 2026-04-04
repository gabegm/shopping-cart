package com.shoppingcart.model;

import java.time.LocalDate;
import java.util.UUID;

public record Sale(UUID id, double value, LocalDate startDate, LocalDate stopDate, boolean active) {}
