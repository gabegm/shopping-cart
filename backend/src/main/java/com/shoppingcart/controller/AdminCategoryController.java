package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminCategoryRequest;
import com.shoppingcart.model.Category;
import com.shoppingcart.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/categories")
@PreAuthorize("hasRole('ADM')")
public class AdminCategoryController {
    private final AdminCatalogService service;

    public AdminCategoryController(AdminCatalogService service) {
        this.service = service;
    }

    @GetMapping
    public List<Category> getAll() { return service.getAllCategories(); }

    @GetMapping("/{id}")
    public Category getById(@PathVariable String id) { return service.getCategoryById(id); }

    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody AdminCategoryRequest req) {
        service.createCategory(req);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable String id, @Valid @RequestBody AdminCategoryRequest req) {
        service.updateCategory(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }
}
