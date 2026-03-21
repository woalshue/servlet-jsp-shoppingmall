package com.nhnacademy.shoppingmall.user.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.exception.UserInvalidException;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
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
import java.util.List;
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

    @Test
    @DisplayName("editUser - without password")
    void editUser_withoutPassword() {
        when(userRepository.findById("testUser")).thenReturn(Optional.of(mockUser));
        userService.editUser("testUser", "newName", null);
        verify(userRepository, times(1)).findById("testUser");
        verify(userRepository, times(1)).updateUser("testUser", "newName", "testPassword");
    }

    @Test
    @DisplayName("editUser - with password")
    void editUser_withPassword() {
        userService.editUser("testUser", "newName", "newPassword");
        verify(userRepository, never()).findById(any());
        verify(userRepository, times(1)).updateUser("testUser", "newName", "newPassword");
    }

    @Test
    @DisplayName("editUser - userId, userName null UserInvalidException")
    void editUser_nullUserId() {
        assertThrows(UserInvalidException.class,
                () -> userService.editUser(null, "newName", null));
        assertThrows(UserInvalidException.class,
                () -> userService.editUser("testUser", null, null));
    }

    @Test
    @DisplayName("editUser - UserNotFoundException")
    void editUser_userNotFound() {
        when(userRepository.findById("notFoundUser")).thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class,
                () -> userService.editUser("notFoundUser", "newName", null));
    }

    @Test
    @DisplayName("deleteUser - normal delete")
    void deleteUser_success() {
        when(userRepository.countByUserId("testUser")).thenReturn(1);
        userService.deleteUser("testUser");
        verify(userRepository, times(1)).deleteByUserId("testUser");
    }

    @Test
    @DisplayName("delete - UserNotFoundException")
    void delete_userNotFound() {
        when(userRepository.countByUserId("notFoundUser")).thenReturn(0);
        assertThrows(UserNotFoundException.class, () -> userService.deleteUser("notFoundUser"));
        verify(userRepository, never()).deleteByUserId(any());
    }

    @Test
    @DisplayName("updatePoint - point update")
    void updatePointTest() {
        userService.updatePoint("testUser", 5000);
        verify(userRepository, times(1)).updateUserPoint("testUser", 5000);
    }

    @Test
    @DisplayName("totalCount - user total count")
    void totalCountTest() {
        when(userRepository.totalCount()).thenReturn(10L);
        long result = userService.totalCount();
        assertEquals(10L, result);
        verify(userRepository, times(1)).totalCount();
    }

    @Test
    @DisplayName("findAllUsers - find all users")
    void findAllUsersTest() {
        Page<User> mockPage = new Page<>(List.of(), 10L, 1, 10);
        when(userRepository.findAllUsers(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.findAllUsers(1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findAllUsers(1, 10);
    }

    @Test
    @DisplayName("findAllUserActive - find all active users")
    void findAllUsersActiveTest() {
        Page<User> mockPage = new Page<>(List.of(), 5L, 1, 10);
        when(userRepository.findAllUsersActive(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.findAllUsersActive(1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findAllUsersActive(1, 10);
    }

    @Test
    @DisplayName("findAllUsersDeleted - find all deleted users")
    void findAllUsersDeletedTest() {
        Page<User> mockPage = new Page<>(List.of(), 3L, 1, 10);
        when(userRepository.findAllUsersDeleted(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.findAllUsersDeleted(1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findAllUsersDeleted(1, 10);
    }

    @Test
    @DisplayName("doLogin - login success")
    void doLogin_success() {
        when(userRepository.findByUserIdAndUserPassword("testUser", "testPassword"))
                .thenReturn(Optional.of(mockUser));
        User result = userService.doLogin("testUser", "testPassword");
        assertNotNull(result);
        assertEquals("testUser", result.getUserId());
        verify(userRepository, times(1))
                .findByUserIdAndUserPassword("testUser", "testPassword");
        verify(userRepository, times(1))
                .updateLatestLoginAtByUserId(eq("testUser"), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("doLogin - UserNotFoundException")
    void doLogin_userNotFound() {
        when(userRepository.findByUserIdAndUserPassword("notFoundUser", "notFoundPassword"))
                .thenReturn(Optional.empty());
        assertThrows(UserNotFoundException.class,
                () -> userService.doLogin("notFoundUser", "notFoundPassword"));
        verify(userRepository, never()).updateLatestLoginAtByUserId(any(), any());
    }

    @Test
    @DisplayName("getRoleUser - ROLE_USER paging")
    void getRoleUserTest() {
        Page<User> mockPage = new Page<>(List.of(), 5L, 1, 10);
        when(userRepository.findRoleUsers(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.getRoleUser(1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findRoleUsers(1, 10);
    }

    @Test
    @DisplayName("getRoleAdmin - ROLE_ADMIN paging")
    void getRoleAdminTest() {
        Page<User> mockPage = new Page<>(List.of(), 3L, 1, 10);
        when(userRepository.findRoleAdmin(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.getRoleAdmin(1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findRoleAdmin(1, 10);
    }

    @Test
    @DisplayName("findUserByFilter - ActiveUser filter")
    void findUsersByFilter_active() {
        Page<User> mockPage = new Page<>(List.of(), 5L, 1, 10);
        when(userRepository.findAllUsersActive(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.findUsersByFilter("active", 1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findAllUsersActive(1, 10);
    }

    @Test
    @DisplayName("findUserByFilter - deleted filter")
    void findUsersByFilter_deleted() {
        Page<User> mockPage = new Page<>(List.of(), 10L, 1, 10);
        when(userRepository.findAllUsersDeleted(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.findUsersByFilter("deleted", 1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findAllUsersDeleted(1, 10);
    }

    @Test
    @DisplayName("findUserByFilter - none filter")
    void findUserByFiler_none() {
        Page<User> mockPage = new Page<>(List.of(), 10L, 1, 10);
        when(userRepository.findAllUsers(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.findUsersByFilter(null, 1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findAllUsers(1, 10);
    }

    @Test
    @DisplayName("findUsersByRole - ROLE_USER filter")
    void findUsersByRole_roleUser() {
        Page<User> mockPage = new Page<>(List.of(), 5L, 1, 10);
        when(userRepository.findRoleUsers(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.findUsersByRole("ROLE_USER", 1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findRoleUsers(1, 10);
    }

    @Test
    @DisplayName("findUserByAdmin - ROLE_ADMIN filter")
    void findUsersByRole_roleAdmin() {
        Page<User> mockPage = new Page<>(List.of(), 3L, 1, 10);
        when(userRepository.findRoleAdmin(1, 10)).thenReturn(mockPage);
        Page<User> result = userService.findUsersByRole("ROLE_ADMIN", 1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findRoleAdmin(1, 10);
    }

    @Test
    @DisplayName("findUsersByRole - none filter")
    void findUsersByRole_none() {
        Page<User> mockUser = new Page<>(List.of(), 10L, 1, 10);
        when(userRepository.findAllUsers(1, 10)).thenReturn(mockUser);
        Page<User> result = userService.findUsersByRole(null, 1, 10);
        assertNotNull(result);
        verify(userRepository, times(1)).findAllUsers(1, 10);
    }


}
