package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminMenuRequest;
import com.shoppingcart.model.Menu;
import com.shoppingcart.service.AdminContentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/menus")
@PreAuthorize("hasRole('ADM')")
public class AdminMenuController {
    private final AdminContentService service;

    public AdminMenuController(AdminContentService service) {
        this.service = service;
    }

    @GetMapping
    public List<Menu> getAll() { return service.getAllMenus(); }

    @GetMapping("/{id}")
    public Menu getById(@PathVariable String id) { return service.getMenuById(id); }

    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody AdminMenuRequest req) {
        service.createMenu(req);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable String id, @Valid @RequestBody AdminMenuRequest req) {
        service.updateMenu(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable String id) {
        service.deleteMenu(id);
        return ResponseEntity.noContent().build();
    }
}
