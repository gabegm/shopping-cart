package com.shoppingcart.service;

import com.shoppingcart.dto.response.ProductResponse;
import com.shoppingcart.dto.response.ReviewResponse;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.repository.ProductRepository;
import com.shoppingcart.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public ProductService(ProductRepository productRepository, UserRepository userRepository) {
        this.productRepository = productRepository;
        this.userRepository = userRepository;
    }

    public List<ProductResponse> getAll(UUID userTypeId) {
        return productRepository.findAllActive(resolveUserTypeId(userTypeId));
    }

    public List<ProductResponse> getByCategory(String categoryId, UUID userTypeId) {
        return productRepository.findByCategory(categoryId, resolveUserTypeId(userTypeId));
    }

    public List<ProductResponse> search(String query, UUID userTypeId) {
        return productRepository.search(query, resolveUserTypeId(userTypeId));
    }

    public ProductResponse getById(UUID id, UUID userTypeId) {
        return productRepository.findByIdAsResponse(id, resolveUserTypeId(userTypeId))
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id));
    }

    public List<ReviewResponse> getReviews(UUID productId) {
        return productRepository.findReviewsByProductId(productId);
    }

    public void addReview(UUID productId, UUID userId, String description, int rating) {
        productRepository.addReview(productId, userId, description, rating);
    }

    /** Guests receive a default user type (the first active one). */
    private UUID resolveUserTypeId(UUID userTypeId) {
        if (userTypeId != null) return userTypeId;
        return userRepository.findDefaultUserTypeId()
                .orElseThrow(() -> new ResourceNotFoundException("No default user type configured"));
    }
}
