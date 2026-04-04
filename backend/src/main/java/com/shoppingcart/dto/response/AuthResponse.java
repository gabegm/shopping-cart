package com.shoppingcart.dto.response;

import java.util.List;

public record AuthResponse(String username, List<String> roles) {}
