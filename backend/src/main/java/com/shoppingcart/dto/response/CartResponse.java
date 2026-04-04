package com.shoppingcart.dto.response;

import java.util.List;

public record CartResponse(List<CartItemResponse> items, double subtotal, double vat, double total) {}
