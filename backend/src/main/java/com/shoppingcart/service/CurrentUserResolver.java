package com.shoppingcart.service;

import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.User;
import com.shoppingcart.repository.UserRepository;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Resolves the authenticated user's domain IDs (userId, userTypeId)
 * from the JWT username stored in the SecurityContext.
 */
@Component
public class CurrentUserResolver {

    private final UserRepository userRepository;

    public CurrentUserResolver(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public String username() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    public User currentUser() {
        String username = username();
        var account = userRepository.findAccountByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + username));
        return userRepository.findByAccountId(account.id())
                .orElseThrow(() -> new ResourceNotFoundException("User profile not found: " + username));
    }

    public UUID userId() {
        return currentUser().id();
    }

    public UUID userTypeId() {
        return currentUser().userTypeId();
    }
}
