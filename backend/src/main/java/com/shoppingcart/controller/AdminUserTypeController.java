package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminUserTypeRequest;
import com.shoppingcart.model.UserType;
import com.shoppingcart.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/user-types")
@PreAuthorize("hasRole('ADM')")
public class AdminUserTypeController {
    private final AdminCatalogService service;

    public AdminUserTypeController(AdminCatalogService service) {
        this.service = service;
    }

    @GetMapping
    public List<UserType> getAll() { return service.getAllUserTypes(); }

    @GetMapping("/{id}")
    public UserType getById(@PathVariable UUID id) { return service.getUserTypeById(id); }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody AdminUserTypeRequest req) {
        UUID id = service.createUserType(req);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody AdminUserTypeRequest req) {
        service.updateUserType(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteUserType(id);
        return ResponseEntity.noContent().build();
    }
}
