package com.shoppingcart.dto.response;

import java.util.List;

public record MenuTreeResponse(
        String id,
        String name,
        String actionName,
        String controllerName,
        List<MenuTreeResponse> children
) {}
