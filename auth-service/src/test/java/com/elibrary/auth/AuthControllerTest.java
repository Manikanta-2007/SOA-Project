
package com.elibrary.auth;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.elibrary.auth.controller.AuthController;
import com.elibrary.auth.entity.User;
import com.elibrary.auth.repository.UserRepository;
import com.elibrary.auth.security.JwtService;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthController authController;

    private User user;

    @BeforeEach
    void setUp() {
        user = new User("mani", "password123", "USER");
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        when(userRepository.findByUsername("mani"))
                .thenReturn(Optional.empty());
        when(passwordEncoder.encode("password123"))
                .thenReturn("encodedPassword");
        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        User result = authController.register(user);

        assertNotNull(result);
        assertEquals("mani", result.getUsername());
        assertEquals("encodedPassword", result.getPassword());
        assertEquals("USER", result.getRole());

        verify(userRepository).save(user);
    }

    @Test
    void shouldRejectDuplicateUsername() {
        when(userRepository.findByUsername("mani"))
                .thenReturn(Optional.of(user));

        assertThrows(RuntimeException.class,
                () -> authController.register(user));

        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void shouldLoginSuccessfully() {
        User loginUser = new User("mani", "password123", null);

        when(userRepository.findByUsername("mani"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("password123", "password123"))
                .thenReturn(true);
        when(jwtService.generateToken("mani", "USER"))
                .thenReturn("test-jwt-token");

        String token = authController.login(loginUser);

        assertEquals("test-jwt-token", token);
    }

    @Test
    void shouldRejectInvalidPassword() {
        User loginUser = new User("mani", "wrongPassword", null);

        when(userRepository.findByUsername("mani"))
                .thenReturn(Optional.of(user));
        when(passwordEncoder.matches("wrongPassword", "password123"))
                .thenReturn(false);

        assertThrows(RuntimeException.class,
                () -> authController.login(loginUser));

        verify(jwtService, never())
                .generateToken(anyString(), anyString());
    }

    @Test
    void shouldRejectUnknownUsername() {
        User loginUser = new User("unknown", "password123", null);

        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        assertThrows(RuntimeException.class,
                () -> authController.login(loginUser));
    }
}
