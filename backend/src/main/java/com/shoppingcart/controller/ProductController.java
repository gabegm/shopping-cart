package com.shoppingcart.controller;

import com.shoppingcart.dto.request.ReviewRequest;
import com.shoppingcart.dto.response.PageResponse;
import com.shoppingcart.dto.response.ProductResponse;
import com.shoppingcart.dto.response.ReviewResponse;
import com.shoppingcart.service.CurrentUserResolver;
import com.shoppingcart.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService productService;
    private final CurrentUserResolver currentUser;

    public ProductController(ProductService productService, CurrentUserResolver currentUser) {
        this.productService = productService;
        this.currentUser = currentUser;
    }

    @GetMapping
    public PageResponse<ProductResponse> list(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) UUID userTypeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        UUID resolvedTypeId = resolveUserTypeId(userTypeId);
        List<ProductResponse> all = category != null
                ? productService.getByCategory(category, resolvedTypeId)
                : productService.getAll(resolvedTypeId);
        return PageResponse.of(all, page, size);
    }

    @GetMapping("/{id}")
    public ProductResponse get(@PathVariable UUID id,
                               @RequestParam(required = false) UUID userTypeId) {
        return productService.getById(id, resolveUserTypeId(userTypeId));
    }

    @GetMapping("/{id}/reviews")
    public PageResponse<ReviewResponse> reviews(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return PageResponse.of(productService.getReviews(id), page, size);
    }

    @PostMapping("/{id}/reviews")
    public ResponseEntity<Void> addReview(@PathVariable UUID id,
                                          @Valid @RequestBody ReviewRequest request) {
        var user = currentUser.currentUser();
        productService.getById(id, user.userTypeId());
        productService.addReview(id, user.id(), request.description(), request.rating());
        return ResponseEntity.noContent().build();
    }

    private UUID resolveUserTypeId(UUID requested) {
        if (requested != null) return requested;
        try {
            return currentUser.userTypeId();
        } catch (Exception e) {
            return null;
        }
    }
}
