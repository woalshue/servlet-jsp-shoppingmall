package com.nhnacademy.shoppingmall.user.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;


import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        RootConfig.class
})
@Transactional
class UserRepositoryImplTest {

    @Autowired
    private UserRepository userRepository;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = new User(
                "testUser111",
                "테스트유저",
                "password",
                "19990101",
                User.Auth.ROLE_USER,
                0,
                LocalDateTime.now(),
                null,
                false
        );
        userRepository.save(testUser);
    }

    @Test
    @DisplayName("findByUserIdAndUserPassword")
    void findByUserIdAndUserPasswordTest() {
        Optional<User> found = userRepository.findByUserIdAndUserPassword("testUser111", "password");
        assertTrue(found.isPresent());
        assertEquals("테스트유저", found.get().getUserName());
    }

    @Test
    @DisplayName("findById")
    void findByIdTest() {
        Optional<User> found = userRepository.findById("testUser111");
        assertTrue(found.isPresent());
        assertEquals("테스트유저", found.get().getUserName());
    }

    @Test
    @DisplayName("save")
    void saveTest() {
        User userForTest = new User(
                "testUser10",
                "테스트유저",
                "password",
                "19990101",
                User.Auth.ROLE_USER,
                0,
                LocalDateTime.now(),
                null,
                false
        );
        userRepository.save(userForTest);
        Optional<User> found = userRepository.findById("testUser10");
        assertTrue(found.isPresent());
        assertEquals("테스트유저", found.get().getUserName());

    }

    @Test
    @DisplayName("deleteByUserId")
    void deleteByUserIdTest() {
        int result = userRepository.deleteByUserId("testUser111");
        assertEquals(1, result);
    }

    @Test
    @DisplayName("update")
    void updateTest() {
        User userForTest = new User(
                "testUser111",
                "테스트유저1",
                "password1",
                "19990101",
                User.Auth.ROLE_USER,
                0,
                LocalDateTime.now(),
                null,
                false
        );
        int result = userRepository.update(userForTest);
        assertEquals(1, result);
        Optional<User> found = userRepository.findById("testUser111");
        assertEquals("테스트유저1", found.get().getUserName());
        assertEquals("password1", found.get().getUserPassword());
    }

    @Test
    @DisplayName("updateUser")
    void updateUserTest() {
        String userId = "testUser111";
        String userName = "testUserName";
        String userPassword = "1111";

        userRepository.updateUser(userId, userName, userPassword);

        // 여기도 "testUser111" 로 조회
        Optional<User> found = userRepository.findById("testUser111");
        assertEquals("testUserName", found.get().getUserName());
        assertEquals("1111", found.get().getUserPassword());
    }

    @Test
    @DisplayName("updateLatestLoginAtByUserId")
    void updateLatestLoginAtByUserIdTest() {
        String userId = "testUser111";
        LocalDateTime latestLoginAt = LocalDateTime.now();
        int result = userRepository.updateLatestLoginAtByUserId(userId, latestLoginAt);
        assertEquals(1, result);
        Optional<User> found = userRepository.findById("testUser111");
        assertTrue(found.isPresent());
        assertEquals(latestLoginAt, found.get().getLatestLoginAt());
    }


    @Test
    @DisplayName("countByUserId")
    void countByUserId() {
        int result = userRepository.countByUserId("testUser111");
        assertEquals(1, result);
    }

    @Test
    @DisplayName("updateUserPoint")
    void updateUserPointTest() {
        String userId = "testUser111";
        int updatePoint = 10000;
        int result = userRepository.updateUserPoint(userId, updatePoint);
        assertEquals(1, result);
        Optional<User> found = userRepository.findById("testUser111");
        assertEquals(10000, found.get().getUserPoint());
    }

    @Test
    @DisplayName("totalCount")
    void totalCountTest() {
        long initialCount = userRepository.totalCount();
        User userForTest = new User(
                "testUser10",
                "테스트유저1",
                "password1",
                "19990101",
                User.Auth.ROLE_USER,
                0,
                LocalDateTime.now(),
                null,
                false
        );
        userRepository.save(userForTest);
        long countAfterSave = userRepository.totalCount();
        assertEquals(initialCount + 1L, countAfterSave);
    }

    @Test
    @DisplayName("findAllUsers")
    void findAllUsersTest() {
        for (int i = 0; i < 3; i++) {
            userRepository.save(new User("tempUser" + i, "임시유저", "pw", "990101", User.Auth.ROLE_USER, 0, LocalDateTime.now(), null, false));
        }
        Page<User> resultPage = userRepository.findAllUsers(1, 4);
        List<User> resultList = resultPage.getContent();
        assertTrue(resultList.size() >= 4);
    }

    @Test
    @DisplayName("findAllUsersActive")
    void findAllUsersActiveTest() {
        for (int i = 0; i < 3; i++) {
            userRepository.save(new User("tempUser" + i, "임시유저", "pw", "990101", User.Auth.ROLE_USER, 0, LocalDateTime.now(), null, false));
        }
        Page<User> resultPage = userRepository.findAllUsersActive(1, 4);
        List<User> resultList = resultPage.getContent();
        assertTrue(resultList.size() >= 4);
    }

    @Test
    @DisplayName("findAllUsersDeleted")
    void findAllUsersDeletedTest() {
        for (int i = 0; i < 10; i++) {
            userRepository.save(new User("tempUser" + i, "임시유저", "pw", "990101", User.Auth.ROLE_USER, 0, LocalDateTime.now(), null, true));
        }
        Page<User> resultPage = userRepository.findAllUsersActive(1, 4);
        List<User> resultList = resultPage.getContent();
        assertEquals(resultList.size(), 4);
    }

    @Test
    @DisplayName("findRoleUsers")
    void findRoleUsersTest() {
        for (int i = 0; i < 10; i++) {
            userRepository.save(new User("tempUser" + i, "임시유저", "pw", "990101", User.Auth.ROLE_USER, 0, LocalDateTime.now(), null, false));
        }
        Page<User> resultPage = userRepository.findAllUsersActive(1, 4);
        List<User> resultList = resultPage.getContent();
        assertTrue(resultList.size() >= 4);
    }

    @Test
    @DisplayName("findRoleAdmin")
    void findRoleAdminTest() {
        for (int i = 0; i < 10; i++) {
            userRepository.save(new User("tempUser" + i, "임시유저", "pw", "990101", User.Auth.ROLE_ADMIN, 0, LocalDateTime.now(), null, false));
        }
        Page<User> resultPage = userRepository.findAllUsersActive(1, 4);
        List<User> resultList = resultPage.getContent();
        assertTrue(resultList.size() >= 4);
    }

}
