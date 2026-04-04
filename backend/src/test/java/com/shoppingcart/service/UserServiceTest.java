package com.shoppingcart.service;

import com.shoppingcart.dto.request.UpdateProfileRequest;
import com.shoppingcart.dto.response.UserProfileResponse;
import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.UserAccount;
import com.shoppingcart.model.User;
import com.shoppingcart.repository.UserRepository;
import com.shoppingcart.service.CurrentUserResolver;
import com.shoppingcart.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock UserRepository userRepository;
    @Mock CurrentUserResolver currentUser;
    @InjectMocks UserService userService;

    private final UUID accountId = UUID.randomUUID();
    private final UUID userId    = UUID.randomUUID();
    private final UUID townId    = UUID.randomUUID();

    private UserAccount stubAccount() {
        return new UserAccount(accountId, "alice", "hashed", true);
    }

    private User stubUser() {
        return new User(userId, "alice@example.com", "Alice", "Smith",
                42, LocalDate.of(1990, 1, 1), "F", true, "1", "Main St",
                townId, accountId, UUID.randomUUID());
    }

    private UserProfileResponse stubProfile() {
        return new UserProfileResponse(userId, "alice", "alice@example.com",
                "Alice", "Smith", 42, LocalDate.of(1990, 1, 1), "F",
                "1", "Main St", townId, "Springfield", UUID.randomUUID(), "Standard");
    }

    @Test
    void getProfile_returnsProfileForCurrentUser() {
        when(currentUser.username()).thenReturn("alice");
        when(userRepository.findAccountByUsername("alice")).thenReturn(Optional.of(stubAccount()));
        when(userRepository.findProfileByAccountId(accountId)).thenReturn(Optional.of(stubProfile()));

        UserProfileResponse result = userService.getProfile();

        assertThat(result.username()).isEqualTo("alice");
        assertThat(result.email()).isEqualTo("alice@example.com");
    }

    @Test
    void getProfile_whenAccountNotFound_throwsResourceNotFoundException() {
        when(currentUser.username()).thenReturn("ghost");
        when(userRepository.findAccountByUsername("ghost")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.getProfile())
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void updateProfile_updatesAndReturnsRefreshedProfile() {
        var req = new UpdateProfileRequest("new@example.com", "Alice", "Smith",
                java.time.LocalDate.of(1990, 1, 1), "Female", 99, "2", "Oak Ave", townId.toString());

        when(currentUser.username()).thenReturn("alice");
        when(userRepository.findAccountByUsername("alice")).thenReturn(Optional.of(stubAccount()));
        when(userRepository.findByAccountId(accountId)).thenReturn(Optional.of(stubUser()));
        when(userRepository.findProfileByAccountId(accountId)).thenReturn(Optional.of(stubProfile()));

        UserProfileResponse result = userService.updateProfile(req);

        verify(userRepository).updateProfile(eq(userId), eq("new@example.com"),
                eq("Alice"), eq("Smith"), eq(java.time.LocalDate.of(1990, 1, 1)),
                eq("Female"), eq(99), eq("2"), eq("Oak Ave"), eq(townId));
        assertThat(result).isNotNull();
    }

    @Test
    void updateProfile_whenUserNotFound_throwsResourceNotFoundException() {
        var req = new UpdateProfileRequest("x@x.com", "Test", "User",
                java.time.LocalDate.of(1990, 1, 1), "Male", 1, "1", "A St", townId.toString());

        when(currentUser.username()).thenReturn("alice");
        when(userRepository.findAccountByUsername("alice")).thenReturn(Optional.of(stubAccount()));
        when(userRepository.findByAccountId(accountId)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.updateProfile(req))
                .isInstanceOf(ResourceNotFoundException.class);
    }
}
