package com.example.sportstore.service;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.example.sportstore.entity.User;
import com.example.sportstore.repository.UserRepository;
import com.example.sportstore.service.impl.UserServiceImpl;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void testFindUserByEmail() {
        // 1. ПОДГОТОВКА
        User testUser = new User("test1@example.com", "password789", "Test", "User");
        testUser.setId(3L);

        // 2. НАСТРОЙКА
        when(userRepository.findByEmail("test1@example.com"))
                .thenReturn(java.util.Optional.of(testUser));

        // 3. ВЫПОЛНЕНИЕ
        java.util.Optional<User> foundUser = userService.findByEmail("test1@example.com");

        // 4. ПРОВЕРКА
        assertTrue(foundUser.isPresent());
        User actualUser = foundUser.get();
        assertEquals("test1@example.com", actualUser.getEmail());
        assertEquals("Test", actualUser.getFirstName());
        assertEquals("User", actualUser.getLastName());
        verify(userRepository, times(1)).findByEmail("test1@example.com");

    }

    @Test
    void testSaveUser() {
        // 1. ПОДГОТОВКА
        User newUser = new User();
        newUser.setEmail("new@example.com");
        newUser.setPassword("newpassword");
        newUser.setFirstName("New");
        newUser.setLastName("User");

        User savedUser = new User("new@example.com", "newpassword", "New", "User");
        savedUser.setId(10L);

        // 2. НАСТРОЙКА
        when(passwordEncoder.encode("newpassword")).thenReturn("encoded-password");
        when(userRepository.save(newUser)).thenReturn(savedUser);

        // 3. ВЫПОЛНЕНИЕ
        User result = userService.save(newUser);

        // 4. ПРОВЕРКА
        assertEquals(10L, result.getId());
        assertEquals("new@example.com", result.getEmail());
        assertEquals("New", result.getFirstName());
        assertEquals("User", result.getLastName());
        verify(passwordEncoder).encode("newpassword");
        assertEquals("encoded-password", newUser.getPassword());
        assertTrue(newUser.getCreatedAt() != null);
        verify(userRepository, times(1)).save(newUser);

    }
}
