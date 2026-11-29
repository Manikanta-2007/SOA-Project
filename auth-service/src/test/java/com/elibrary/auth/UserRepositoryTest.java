
package com.elibrary.auth;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;

import com.elibrary.auth.entity.User;
import com.elibrary.auth.repository.UserRepository;

@DataJpaTest
@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @BeforeEach
    void setUp() {
        userRepository.deleteAll();
    }

    @Test
    void shouldSaveUser() {
        User user = new User("mani", "encodedPassword", "USER");

        User savedUser = userRepository.save(user);

        assertNotNull(savedUser.getUserId());
        assertEquals("mani", savedUser.getUsername());
    }

    @Test
    void shouldFindUserByUsername() {
        userRepository.save(new User("mani", "encodedPassword", "USER"));

        Optional<User> result = userRepository.findByUsername("mani");

        assertTrue(result.isPresent());
        assertEquals("mani", result.get().getUsername());
    }

    @Test
    void shouldReturnEmptyForUnknownUsername() {
        Optional<User> result = userRepository.findByUsername("unknown");

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeleteUser() {
        User savedUser = userRepository.save(
            new User("mani", "encodedPassword", "USER")
        );

        userRepository.deleteById(savedUser.getUserId());

        assertFalse(userRepository.existsById(savedUser.getUserId()));
    }
}
