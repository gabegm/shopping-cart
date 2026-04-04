package com.shoppingcart.service;

import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.Audit;
import com.shoppingcart.repository.AuditRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminAuditServiceTest {

    @Mock AuditRepository auditRepository;
    @InjectMocks AdminAuditService service;

    private final UUID auditId = UUID.randomUUID();
    private final UUID userId  = UUID.randomUUID();

    private Audit stubAudit() {
        return new Audit(auditId, "ProductController.create", "ProductController", userId);
    }

    @Test
    void getAll_delegatesToRepository() {
        when(auditRepository.findAll()).thenReturn(List.of(stubAudit()));
        assertThat(service.getAll()).hasSize(1);
    }

    @Test
    void getById_whenFound_returnsAudit() {
        when(auditRepository.findById(auditId)).thenReturn(Optional.of(stubAudit()));
        assertThat(service.getById(auditId).id()).isEqualTo(auditId);
    }

    @Test
    void getById_whenNotFound_throws() {
        when(auditRepository.findById(auditId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(auditId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_delegatesToRepository() {
        var newId = UUID.randomUUID();
        when(auditRepository.create("desc", "type", userId)).thenReturn(newId);
        assertThat(service.create("desc", "type", userId)).isEqualTo(newId);
    }

    @Test
    void delete_whenFound_callsDelete() {
        when(auditRepository.findById(auditId)).thenReturn(Optional.of(stubAudit()));
        service.delete(auditId);
        verify(auditRepository).delete(auditId);
    }

    @Test
    void delete_whenNotFound_throws() {
        when(auditRepository.findById(auditId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(auditId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(auditRepository, never()).delete(any());
    }
}
