package com.shoppingcart.controller;

import com.shoppingcart.model.Audit;
import com.shoppingcart.service.AdminAuditService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/audits")
@PreAuthorize("hasRole('ADM')")
public class AdminAuditController {
    private final AdminAuditService service;

    public AdminAuditController(AdminAuditService service) {
        this.service = service;
    }

    @GetMapping
    public List<Audit> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public Audit getById(@PathVariable UUID id) { return service.getById(id); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
