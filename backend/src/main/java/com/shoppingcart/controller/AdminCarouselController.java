package com.shoppingcart.controller;

import com.shoppingcart.dto.request.AdminCarouselRequest;
import com.shoppingcart.model.CarouselItem;
import com.shoppingcart.service.AdminContentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/admin/carousel")
@PreAuthorize("hasRole('ADM')")
public class AdminCarouselController {
    private final AdminContentService service;

    public AdminCarouselController(AdminContentService service) {
        this.service = service;
    }

    @GetMapping
    public List<CarouselItem> getAll() { return service.getAllCarouselItems(); }

    @GetMapping("/{id}")
    public CarouselItem getById(@PathVariable UUID id) { return service.getCarouselItemById(id); }

    @PostMapping
    public ResponseEntity<Map<String, UUID>> create(@Valid @RequestBody AdminCarouselRequest req) {
        UUID id = service.createCarouselItem(req);
        return ResponseEntity.ok(Map.of("id", id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Void> update(@PathVariable UUID id, @Valid @RequestBody AdminCarouselRequest req) {
        service.updateCarouselItem(id, req);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        service.deleteCarouselItem(id);
        return ResponseEntity.noContent().build();
    }
}
