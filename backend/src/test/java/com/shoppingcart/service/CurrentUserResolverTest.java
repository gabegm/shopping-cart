package com.shoppingcart.service;

import com.shoppingcart.exception.ResourceNotFoundException;
import com.shoppingcart.model.User;
import com.shoppingcart.model.UserAccount;
import com.shoppingcart.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CurrentUserResolverTest {

    @Mock UserRepository userRepository;
    @InjectMocks CurrentUserResolver resolver;

    private final UUID accountId  = UUID.randomUUID();
    private final UUID userId     = UUID.randomUUID();
    private final UUID userTypeId = UUID.randomUUID();
    private final UUID townId     = UUID.randomUUID();

    @BeforeEach
    void setSecurityContext() {
        var auth = new UsernamePasswordAuthenticationToken("alice", null, List.of());
        SecurityContextHolder.getContext().setAuthentication(auth);
    }

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    private UserAccount stubAccount() {
        return new UserAccount(accountId, "alice", "hashed", true);
    }

    private User stubUser() {
        return new User(userId, "alice@example.com", "Alice", "Smith",
                42, LocalDate.of(1990, 1, 1), "F", true, "1", "Main St",
                townId, accountId, userTypeId);
    }

    @Test
    void username_returnsAuthenticatedPrincipalName() {
        assertThat(resolver.username()).isEqualTo("alice");
    }

    @Test
    void currentUser_lookupsAccountThenUser() {
        when(userRepository.findAccountByUsername("alice")).thenReturn(Optional.of(stubAccount()));
        when(userRepository.findByAccountId(accountId)).thenReturn(Optional.of(stubUser()));

        User user = resolver.currentUser();
        assertThat(user.id()).isEqualTo(userId);
    }

    @Test
    void currentUser_whenAccountNotFound_throws() {
        when(userRepository.findAccountByUsername("alice")).thenReturn(Optional.empty());
        assertThatThrownBy(resolver::currentUser)
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("alice");
    }

    @Test
    void userId_returnsUserIdFromCurrentUser() {
        when(userRepository.findAccountByUsername("alice")).thenReturn(Optional.of(stubAccount()));
        when(userRepository.findByAccountId(accountId)).thenReturn(Optional.of(stubUser()));
        assertThat(resolver.userId()).isEqualTo(userId);
    }

    @Test
    void userTypeId_returnsUserTypeIdFromCurrentUser() {
        when(userRepository.findAccountByUsername("alice")).thenReturn(Optional.of(stubAccount()));
        when(userRepository.findByAccountId(accountId)).thenReturn(Optional.of(stubUser()));
        assertThat(resolver.userTypeId()).isEqualTo(userTypeId);
    }
}
