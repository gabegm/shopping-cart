package com.shoppingcart.service;

import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.Audit;
import com.shoppingcart.repository.AuditRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AdminAuditService {
    private final AuditRepository auditRepository;

    public AdminAuditService(AuditRepository auditRepository) {
        this.auditRepository = auditRepository;
    }

    public List<Audit> getAll() { return auditRepository.findAll(); }
    public Audit getById(UUID id) { return auditRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Audit not found: " + id)); }
    public UUID create(String description, String type, UUID userId) { return auditRepository.create(description, type, userId); }
    public void delete(UUID id) { getById(id); auditRepository.delete(id); }
}
