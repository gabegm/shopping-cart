package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminSaleRequest;
import com.shoppingcart.model.Sale;
import com.shoppingcart.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/sales")
@PreAuthorize("hasRole('ADM')")
public class AdminSaleController {
    private final AdminCatalogService service;

    public AdminSaleController(AdminCatalogService service) {
        this.service = service;
    }

    @GetMapping
    public List<Sale> getAll() { return service.getAllSales(); }

    @GetMapping("/{id}")
    public Sale getById(@PathVariable UUID id) { return service.getSaleById(id); }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody AdminSaleRequest req) {
        UUID id = service.createSale(req);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody AdminSaleRequest req) {
        service.updateSale(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteSale(id);
        return ResponseEntity.noContent().build();
    }
}
