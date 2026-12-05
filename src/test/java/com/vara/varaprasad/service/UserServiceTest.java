
package com.vara.varaprasad.service;

import com.vara.varaprasad.dto.UserRequest;
import com.vara.varaprasad.dto.UserResponse;
import com.vara.varaprasad.model.User;
import com.vara.varaprasad.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    // TEST 1: Successful registration
    @Test
    void testRegisterUserSuccess() {

        UserRequest request = new UserRequest();
        request.setUsername("vara123");
        request.setPassword("vara12345");

        User savedUser = new User();
        savedUser.setUsername("vara123");
        savedUser.setPassword("hashedPassword");

        when(userRepository.existsByUsername("vara123"))
                .thenReturn(false);

        when(passwordEncoder.encode("vara12345"))
                .thenReturn("hashedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User user = invocation.getArgument(0);
                    return user;
                });

        UserResponse response = userService.registerUser(request);

        assertEquals("vara123", response.getUsername());
        assertEquals("User registered successfully", response.getMessage());

        verify(userRepository).save(any(User.class));
    }

    // TEST 2: Duplicate username
    @Test
    void testRegisterUserDuplicate() {

        UserRequest request = new UserRequest();
        request.setUsername("vara123");
        request.setPassword("vara12345");

        when(userRepository.existsByUsername("vara123"))
                .thenReturn(true);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.registerUser(request)
        );

        assertEquals("Username already exists", exception.getMessage());

        verify(userRepository, never()).save(any(User.class));
    }

    // TEST 3: Successful login
    @Test
    void testLoginUserSuccess() {

        UserRequest request = new UserRequest();
        request.setUsername("vara123");
        request.setPassword("vara12345");

        User user = new User();
        user.setUsername("vara123");
        user.setPassword("hashedPassword");

        when(userRepository.findByUsername("vara123"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("vara12345", "hashedPassword"))
                .thenReturn(true);

        UserResponse response = userService.loginUser(request);

        assertEquals("vara123", response.getUsername());
        assertEquals("Login successful", response.getMessage());
    }

    // TEST 4: Incorrect password
    @Test
    void testLoginUserWrongPassword() {

        UserRequest request = new UserRequest();
        request.setUsername("vara123");
        request.setPassword("wrongPassword");

        User user = new User();
        user.setUsername("vara123");
        user.setPassword("hashedPassword");

        when(userRepository.findByUsername("vara123"))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches("wrongPassword", "hashedPassword"))
                .thenReturn(false);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.loginUser(request)
        );

        assertEquals("Invalid username or password", exception.getMessage());
    }

    // TEST 5: Username not found
    @Test
    void testLoginUserNotFound() {

        UserRequest request = new UserRequest();
        request.setUsername("unknown");
        request.setPassword("vara12345");

        when(userRepository.findByUsername("unknown"))
                .thenReturn(Optional.empty());

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> userService.loginUser(request)
        );

        assertEquals("Invalid username or password", exception.getMessage());

        verify(passwordEncoder, never()).matches(anyString(), anyString());
    }
}
