package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminCountryRequest;
import com.shoppingcart.model.Country;
import com.shoppingcart.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/countries")
@PreAuthorize("hasRole('ADM')")
public class AdminCountryController {
    private final AdminCatalogService service;

    public AdminCountryController(AdminCatalogService service) {
        this.service = service;
    }

    @GetMapping
    public List<Country> getAll() { return service.getAllCountries(); }

    @GetMapping("/{id}")
    public Country getById(@PathVariable UUID id) { return service.getCountryById(id); }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody AdminCountryRequest req) {
        UUID id = service.createCountry(req);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody AdminCountryRequest req) {
        service.updateCountry(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteCountry(id);
        return ResponseEntity.noContent().build();
    }
}
