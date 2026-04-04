package com.shoppingcart.service;

import com.shoppingcart.dto.request.UpdateProfileRequest;
import com.shoppingcart.dto.response.UserProfileResponse;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final CurrentUserResolver currentUser;

    public UserService(UserRepository userRepository, CurrentUserResolver currentUser) {
        this.userRepository = userRepository;
        this.currentUser = currentUser;
    }

    public UserProfileResponse getProfile() {
        var account = userRepository.findAccountByUsername(currentUser.username())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        return userRepository.findProfileByAccountId(account.id())
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }

    public UserProfileResponse updateProfile(UpdateProfileRequest req) {
        var account = userRepository.findAccountByUsername(currentUser.username())
                .orElseThrow(() -> new ResourceNotFoundException("Account not found"));
        var user = userRepository.findByAccountId(account.id())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        userRepository.updateProfile(user.id(), req.email(), req.firstName(), req.lastName(),
                req.dob(), req.gender(), req.contact(),
                req.house(), req.street(), UUID.fromString(req.townId()));

        return userRepository.findProfileByAccountId(account.id())
                .orElseThrow(() -> new ResourceNotFoundException("Profile not found"));
    }
}
