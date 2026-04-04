package com.shoppingcart.service;

import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.Review;
import com.shoppingcart.repository.ReviewRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminReviewServiceTest {

    @Mock ReviewRepository reviewRepository;
    @InjectMocks AdminReviewService service;

    private final UUID reviewId   = UUID.randomUUID();
    private final UUID productId  = UUID.randomUUID();
    private final UUID userId     = UUID.randomUUID();

    private Review stubReview() {
        return new Review(reviewId, "Great product", 5, LocalDate.now(), true, userId, productId);
    }

    @Test
    void getAll_delegatesToRepository() {
        when(reviewRepository.findAll()).thenReturn(List.of(stubReview()));
        assertThat(service.getAll()).hasSize(1);
    }

    @Test
    void getByProductId_delegatesToRepository() {
        when(reviewRepository.findByProductId(productId)).thenReturn(List.of(stubReview()));
        assertThat(service.getByProductId(productId)).hasSize(1);
    }

    @Test
    void getById_whenFound_returnsReview() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(stubReview()));
        assertThat(service.getById(reviewId).id()).isEqualTo(reviewId);
    }

    @Test
    void getById_whenNotFound_throws() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getById(reviewId))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void setActive_whenFound_callsUpdateActive() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(stubReview()));
        service.setActive(reviewId, false);
        verify(reviewRepository).updateActive(reviewId, false);
    }

    @Test
    void setActive_whenNotFound_throws() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.setActive(reviewId, true))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void delete_whenFound_callsDelete() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(stubReview()));
        service.delete(reviewId);
        verify(reviewRepository).delete(reviewId);
    }

    @Test
    void delete_whenNotFound_throws() {
        when(reviewRepository.findById(reviewId)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.delete(reviewId))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
