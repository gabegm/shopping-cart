package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminRoleRequest;
import com.shoppingcart.model.Role;
import com.shoppingcart.service.AdminCatalogService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/roles")
@PreAuthorize("hasRole('ADM')")
public class AdminRoleController {
    private final AdminCatalogService service;

    public AdminRoleController(AdminCatalogService service) {
        this.service = service;
    }

    @GetMapping
    public List<Role> getAll() { return service.getAllRoles(); }

    @GetMapping("/{id}")
    public Role getById(@PathVariable UUID id) { return service.getRoleById(id); }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody AdminRoleRequest req) {
        UUID id = service.createRole(req);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody AdminRoleRequest req) {
        service.updateRole(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteRole(id);
        return ResponseEntity.noContent().build();
    }
}
