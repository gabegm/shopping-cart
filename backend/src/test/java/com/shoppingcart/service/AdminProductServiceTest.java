package com.shoppingcart.service;

import com.shoppingcart.dto.request.AdminProductRequest;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.Product;
import com.shoppingcart.repository.ProductRepository;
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
class AdminProductServiceTest {

    @Mock ProductRepository productRepository;
    @InjectMocks AdminProductService service;

    private final UUID productId = UUID.randomUUID();

    private Product stubProduct() {
        return new Product(productId, "Widget", "desc", "img.jpg", 20.0, 10, true, "electronics", null);
    }

    @Test
    void getAll_delegatesToRepository() {
        when(productRepository.findAll()).thenReturn(List.of(stubProduct()));
        assertThat(service.getAll()).hasSize(1);
    }

    @Test
    void getById_whenFound_returnsProduct() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(stubProduct()));
        assertThat(service.getById(productId).id()).isEqualTo(productId);
    }

    @Test
    void getById_whenNotFound_throws() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(productId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void create_delegatesToRepository() {
        var req   = mock(AdminProductRequest.class);
        var newId = UUID.randomUUID();
        when(productRepository.create(req)).thenReturn(newId);
        assertThat(service.create(req)).isEqualTo(newId);
    }

    @Test
    void update_whenFound_callsUpdate() {
        var req = mock(AdminProductRequest.class);
        when(productRepository.findById(productId)).thenReturn(Optional.of(stubProduct()));
        service.update(productId, req);
        verify(productRepository).update(productId, req);
    }

    @Test
    void update_whenNotFound_throws() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.update(productId, mock(AdminProductRequest.class)))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(productRepository, never()).update(any(), any());
    }

    @Test
    void delete_whenFound_callsDelete() {
        when(productRepository.findById(productId)).thenReturn(Optional.of(stubProduct()));
        service.delete(productId);
        verify(productRepository).delete(productId);
    }

    @Test
    void delete_whenNotFound_throws() {
        when(productRepository.findById(productId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(productId))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(productRepository, never()).delete(any());
    }
}
