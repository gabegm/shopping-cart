package com.shoppingcart.service;

import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.Category;
import com.shoppingcart.repository.CategoryRepository;
import com.shoppingcart.service.CategoryService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock CategoryRepository categoryRepository;
    @InjectMocks CategoryService categoryService;

    @Test
    void getAll_returnsAllActiveCategories() {
        var electronics = new Category("electronics", "Electronics", true, null);
        var clothing    = new Category("clothing",    "Clothing",    true, null);
        when(categoryRepository.findAllActive()).thenReturn(List.of(electronics, clothing));

        var result = categoryService.getAll();

        assertThat(result).hasSize(2)
                .extracting(Category::name)
                .containsExactly("Electronics", "Clothing");
    }

    @Test
    void getAll_whenEmpty_returnsEmptyList() {
        when(categoryRepository.findAllActive()).thenReturn(List.of());
        assertThat(categoryService.getAll()).isEmpty();
    }

    @Test
    void getById_found_returnsCategory() {
        when(categoryRepository.findById("electronics"))
                .thenReturn(Optional.of(new Category("electronics", "Electronics", true, null)));

        var result = categoryService.getById("electronics");

        assertThat(result.id()).isEqualTo("electronics");
        assertThat(result.name()).isEqualTo("Electronics");
    }

    @Test
    void getById_notFound_throwsResourceNotFoundException() {
        when(categoryRepository.findById("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getById("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
    }
}
