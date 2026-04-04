package com.shoppingcart.model;

import java.util.UUID;

public record UserAccount(UUID id, String username, String password, boolean active) {}
