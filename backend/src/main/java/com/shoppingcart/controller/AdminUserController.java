package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminUserRequest;
import com.shoppingcart.dto.response.AdminUserResponse;
import com.shoppingcart.service.AdminUserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADM')")
public class AdminUserController {
    private final AdminUserService service;

    public AdminUserController(AdminUserService service) {
        this.service = service;
    }

    @GetMapping
    public List<AdminUserResponse> getAll() { return service.getAll(); }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody AdminUserRequest req) {
        service.update(id, req);
        return ResponseEntity.noContent().build();
    }
}
