package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminTownRequest;
import com.shoppingcart.model.Town;
import com.shoppingcart.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/towns")
@PreAuthorize("hasRole('ADM')")
public class AdminTownController {
    private final AdminCatalogService service;

    public AdminTownController(AdminCatalogService service) {
        this.service = service;
    }

    @GetMapping
    public List<Town> getAll() { return service.getAllTowns(); }

    @GetMapping("/{id}")
    public Town getById(@PathVariable UUID id) { return service.getTownById(id); }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody AdminTownRequest req) {
        UUID id = service.createTown(req);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody AdminTownRequest req) {
        service.updateTown(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteTown(id);
        return ResponseEntity.noContent().build();
    }
}
