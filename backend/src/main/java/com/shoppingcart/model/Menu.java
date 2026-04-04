package com.shoppingcart.model;

public record Menu(
        String id,
        String name,
        boolean active,
        String actionName,
        String controllerName,
        String parentId
) {}
