package com.elibrary.auth.controller;

import com.elibrary.auth.entity.User;
import com.elibrary.auth.repository.UserRepository;
import com.elibrary.auth.security.JwtService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthController(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // =========================
    // REGISTER USER / ADMIN
    // =========================
    @PostMapping("/register")
    public User register(@RequestBody User user) {

        // Check whether username already exists
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }

        // Encrypt password
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        // Default role
        if (user.getRole() == null || user.getRole().isBlank()) {
            user.setRole("USER");
        }

        // Allow only USER or ADMIN
        if (!user.getRole().equalsIgnoreCase("USER")
                && !user.getRole().equalsIgnoreCase("ADMIN")) {

            throw new RuntimeException(
                    "Role must be USER or ADMIN"
            );
        }

        user.setRole(user.getRole().toUpperCase());

        return userRepository.save(user);
    }

    // =========================
    // LOGIN USER / ADMIN
    // =========================
    @PostMapping("/login")
    public String login(@RequestBody User loginUser) {

        User user = userRepository
                .findByUsername(loginUser.getUsername())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Check password
        if (!passwordEncoder.matches(
                loginUser.getPassword(),
                user.getPassword())) {

            throw new RuntimeException(
                    "Invalid username or password"
            );
        }

        // Generate JWT containing username + role
        return jwtService.generateToken(
                user.getUsername(),
                user.getRole()
        );
    }

    // =========================
    // DELETE USER
    // =========================
    @DeleteMapping("/users/{id}")
    public ResponseEntity<Void> deleteUser(
            @PathVariable Long id) {

        if (!userRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        userRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }
}