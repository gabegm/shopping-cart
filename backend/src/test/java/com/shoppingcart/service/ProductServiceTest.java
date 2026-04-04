package com.shoppingcart.service;

import com.shoppingcart.dto.response.ProductResponse;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.repository.ProductRepository;
import com.shoppingcart.repository.UserRepository;
import com.shoppingcart.service.ProductService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock ProductRepository productRepository;
    @Mock UserRepository    userRepository;
    @InjectMocks ProductService productService;

    private final UUID typeId    = UUID.randomUUID();
    private final UUID productId = UUID.randomUUID();

    private ProductResponse stubProduct() {
        return new ProductResponse(productId, "Widget", "A widget", "widget.jpg",
                20.0, 10, "cat-1", "Category", null, null, null, null,
                100.0, 100.0, 4.5, 3L);
    }

    // ── getAll ────────────────────────────────────────────────────────────────

    @Test
    void getAll_withExplicitUserType_passesDirectlyToRepo() {
        when(productRepository.findAllActive(typeId)).thenReturn(List.of(stubProduct()));

        var result = productService.getAll(typeId);

        assertThat(result).hasSize(1);
        verify(productRepository).findAllActive(typeId);
        verifyNoInteractions(userRepository);
    }

    @Test
    void getAll_withNullUserType_resolvesDefaultFromRepo() {
        UUID defaultType = UUID.randomUUID();
        when(userRepository.findDefaultUserTypeId()).thenReturn(Optional.of(defaultType));
        when(productRepository.findAllActive(defaultType)).thenReturn(List.of());

        productService.getAll(null);

        verify(userRepository).findDefaultUserTypeId();
        verify(productRepository).findAllActive(defaultType);
    }

    @Test
    void getAll_withNullUserType_whenNoDefaultConfigured_throwsResourceNotFound() {
        when(userRepository.findDefaultUserTypeId()).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getAll(null))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("user type");
    }

    // ── getById ───────────────────────────────────────────────────────────────

    @Test
    void getById_found_returnsProduct() {
        when(productRepository.findByIdAsResponse(productId, typeId))
                .thenReturn(Optional.of(stubProduct()));

        var result = productService.getById(productId, typeId);

        assertThat(result.id()).isEqualTo(productId);
        assertThat(result.name()).isEqualTo("Widget");
    }

    @Test
    void getById_notFound_throwsResourceNotFoundException() {
        when(productRepository.findByIdAsResponse(productId, typeId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.getById(productId, typeId))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining(productId.toString());
    }

    // ── getByCategory ─────────────────────────────────────────────────────────

    @Test
    void getByCategory_delegatesToRepo() {
        when(productRepository.findByCategory("electronics", typeId))
                .thenReturn(List.of(stubProduct()));

        var result = productService.getByCategory("electronics", typeId);

        assertThat(result).hasSize(1);
        verify(productRepository).findByCategory("electronics", typeId);
    }

    // ── search ────────────────────────────────────────────────────────────────

    @Test
    void search_delegatesToRepo() {
        when(productRepository.search("widget", typeId)).thenReturn(List.of(stubProduct()));

        var result = productService.search("widget", typeId);

        assertThat(result).hasSize(1);
        verify(productRepository).search("widget", typeId);
    }
}
