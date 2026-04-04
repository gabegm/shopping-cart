package com.shoppingcart.service;

import com.shoppingcart.dto.request.AdminUserRequest;
import com.shoppingcart.dto.response.AdminUserResponse;
import com.shoppingcart.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class AdminUserService {
    private final UserRepository userRepository;

    public AdminUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<AdminUserResponse> getAll() {
        return userRepository.findAllUsersForAdmin();
    }

    public void update(UUID userId, AdminUserRequest req) {
        userRepository.updateUserAdmin(userId, req);
    }
}
