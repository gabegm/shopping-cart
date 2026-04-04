package com.shoppingcart.service;

import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.Review;
import com.shoppingcart.repository.ReviewRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AdminReviewService {
    private final ReviewRepository reviewRepository;

    public AdminReviewService(ReviewRepository reviewRepository) {
        this.reviewRepository = reviewRepository;
    }

    public List<Review> getAll() { return reviewRepository.findAll(); }
    public List<Review> getByProductId(UUID productId) { return reviewRepository.findByProductId(productId); }
    public Review getById(UUID id) { return reviewRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Review not found: " + id)); }
    public void setActive(UUID id, boolean active) { getById(id); reviewRepository.updateActive(id, active); }
    public void delete(UUID id) { getById(id); reviewRepository.delete(id); }
}
