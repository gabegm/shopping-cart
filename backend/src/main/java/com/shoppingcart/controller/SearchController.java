package com.shoppingcart.controller;

import com.shoppingcart.dto.response.ProductResponse;
import com.shoppingcart.service.CurrentUserResolver;
import com.shoppingcart.service.ProductService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/search")
public class SearchController {

    private final ProductService productService;
    private final CurrentUserResolver currentUser;

    public SearchController(ProductService productService, CurrentUserResolver currentUser) {
        this.productService = productService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public List<ProductResponse> search(@RequestParam String q) {
        try {
            return productService.search(q, currentUser.userTypeId());
        } catch (Exception e) {
            return productService.search(q, null); // guest fallback
        }
    }
}
