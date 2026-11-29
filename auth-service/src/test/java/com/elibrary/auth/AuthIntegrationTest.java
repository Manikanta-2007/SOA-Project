
package com.elibrary.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.elibrary.auth.entity.User;
import com.elibrary.auth.repository.UserRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class AuthIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // TEST 1: Register a new user successfully
    @Test
    void shouldRegisterUserSuccessfully() throws Exception {

        String username = "test_" + UUID.randomUUID();
        String password = "Test@123";

        mockMvc.perform(post("/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username
                        + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value(username))
                .andExpect(jsonPath("$.role").value("USER"));

        User savedUser = userRepository.findByUsername(username)
                .orElseThrow();

        assertNotNull(savedUser.getUserId());

        assertNotEquals(password, savedUser.getPassword());

        assertTrue(passwordEncoder.matches(
                password,
                savedUser.getPassword()
        ));
    }

    // TEST 2: Login successfully and generate JWT token
    @Test
    void shouldLoginAndGenerateJwtToken() throws Exception {

        String username = "login_" + UUID.randomUUID();
        String password = "Test@123";

        User user = new User(
                username,
                passwordEncoder.encode(password),
                "USER"
        );

        userRepository.save(user);

        String token = mockMvc.perform(post("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"" + username
                        + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();

        assertNotNull(token);
        assertTrue(!token.isBlank());

        // JWT must contain three sections
        assertEquals(3, token.split("\\.").length);
    }

    // TEST 3: Login with incorrect password
    @Test
    void shouldRejectLoginWithWrongPassword() throws Exception {

        String username = "wrong_" + UUID.randomUUID();
        String wrongPassword = "Wrong@123";

        User user = new User(
                username,
                passwordEncoder.encode("Correct@123"),
                "USER"
        );

        userRepository.save(user);

        // Current controller throws RuntimeException for wrong password.
        // MockMvc therefore verifies that the request throws an exception.
        org.junit.jupiter.api.Assertions.assertThrows(
                jakarta.servlet.ServletException.class,
                () -> mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + username
                                + "\",\"password\":\"" + wrongPassword + "\"}"))
        );
    }
}
