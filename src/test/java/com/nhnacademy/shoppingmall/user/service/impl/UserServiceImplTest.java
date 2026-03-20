package com.nhnacademy.shoppingmall.user.service.impl;

import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    private User mockUser;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserServiceImpl userService;

    @BeforeEach
    void setUp() {
        mockUser = new User("testUser",
                "testing",
                "testPassword",
                "19990909",
                User.Auth.ROLE_USER,
                1_000_000,
                LocalDateTime.now(),
                null,
                false
        );
    }

    @Test
    @DisplayName("getUser - verify existing user")
    void getUserTest() {
        when(userRepository.findById("testUser")).thenReturn(Optional.of(mockUser));
        User result = userService.getUser("testUser");
        assertNotNull(result);
        assertEquals("testUser", result.getUserId());
        verify(userRepository, times(1)).findById("testUser");
    }

    @Test
    @DisplayName("getUser - user not found")
    void getUserNotFoundTest() {
        when(userRepository.findById("notFoundUser")).thenReturn(Optional.empty());
        User result = userService.getUser("notFoundUser");
        assertNull(result);
        verify(userRepository, times(1)).findById("notFoundUser");
    }

}
