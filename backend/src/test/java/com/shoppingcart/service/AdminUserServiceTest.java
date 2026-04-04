package com.shoppingcart.service;

import com.shoppingcart.dto.request.AdminUserRequest;
import com.shoppingcart.dto.response.AdminUserResponse;
import com.shoppingcart.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminUserServiceTest {

    @Mock UserRepository userRepository;
    @InjectMocks AdminUserService service;

    private final UUID userId = UUID.randomUUID();

    @Test
    void getAll_returnsAllUsers() {
        var user = new AdminUserResponse(userId, "alice", "alice@example.com",
                "Alice", "Smith", true, "Standard", List.of("USR"));
        when(userRepository.findAllUsersForAdmin()).thenReturn(List.of(user));
        assertThat(service.getAll()).hasSize(1);
    }

    @Test
    void update_delegatesUpdateToRepository() {
        var req = new AdminUserRequest(true, UUID.randomUUID().toString());
        service.update(userId, req);
        verify(userRepository).updateUserAdmin(userId, req);
    }
}
