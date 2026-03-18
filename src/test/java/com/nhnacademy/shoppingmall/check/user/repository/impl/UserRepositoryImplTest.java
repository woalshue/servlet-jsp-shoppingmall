//package com.nhnacademy.shoppingmall.check.user.repository.impl;
//
//import com.nhnacademy.shoppingmall.common.page.Page;
//import com.nhnacademy.shoppingmall.user.domain.User;
//import com.nhnacademy.shoppingmall.user.repository.UserRepository;
//import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
//import lombok.extern.slf4j.Slf4j;
//import org.junit.jupiter.api.*;
//
//import java.sql.SQLException;
//import java.sql.SQLIntegrityConstraintViolationException;
//import java.time.LocalDateTime;
//import java.util.Optional;
//
//@Slf4j
//@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
//class UserRepositoryImplTest {
//    UserRepository userRepository = new UserRepositoryImpl();
//
//    User testUser;
//
//    @BeforeEach
//    void setUp() throws SQLException {
//        DbConnectionThreadLocal.initialize();
//        testUser = new User("nhnacademy-test-user","nhn아카데미","nhnacademy-test-password","19900505", User.Auth.ROLE_USER,100_0000,LocalDateTime.now(),null, false);
//        userRepository.save(testUser);
//    }
//
//    @AfterEach
//    void tearDown() throws SQLException {
//        DbConnectionThreadLocal.setSqlError(true);
//        DbConnectionThreadLocal.reset();
//    }
//
//    @Test
//    @Order(1)
//    @DisplayName("로그인: user 조회 by userId and userPassword")
//    void findByUserIdAndUserPassword() {
//        Optional<User> userOptional = userRepository.findByUserIdAndUserPassword(testUser.getUserId(), testUser.getUserPassword());
//        Assertions.assertEquals(testUser,userOptional.get());
//    }
//
//    @Test
//    @Order(2)
//    @DisplayName("로그인 : sql injection 방어")
//    @Disabled
//    void findByUserIdAndUserPassword_sql_injection(){
//        String password = "' or '1'='1";
//        Optional<User> userOptional = userRepository.findByUserIdAndUserPassword(testUser.getUserId(), password);
//        log.debug("user:{}",userOptional.orElse(null));
//        Assertions.assertFalse(userOptional.isPresent());
//    }
//
//    @Test
//    @Order(3)
//    @DisplayName("user 조회 by userId")
//    void findById() {
//        Optional<User> userOptional = userRepository.findById(testUser.getUserId());
//        Assertions.assertEquals(testUser,userOptional.get());
//    }
//
//    @Test
//    @Order(4)
//    @DisplayName("user 등록")
//    void save() {
//        User newUser = new User("nhnacademy-test-user2","nhn아카데미2","nhnacademy-test-password2","19900502", User.Auth.ROLE_USER,100_0000,LocalDateTime.now(),null, false);
//        int result = userRepository.save(newUser);
//        Assertions.assertAll(
//                ()->Assertions.assertEquals(1,result),
//                ()->Assertions.assertEquals(newUser, userRepository.findById(newUser.getUserId()).get())
//        );
//    }
//
//    @Test
//    @Order(5)
//    @DisplayName("user 중복 등록 - 제약조건 확인")
//    void save_duplicate_user_id() {
//
//        Throwable throwable =
//                Assertions.assertThrows(RuntimeException.class,() -> {userRepository.save(testUser);
//                });
//
//        Assertions.assertInstanceOf(SQLIntegrityConstraintViolationException.class, throwable.getCause());
//        log.debug("errorMessage:{}", throwable.getMessage());
//    }
//
//    @Test
//    @Order(6)
//    @DisplayName("user 삭제")
//    void deleteByUserId() {
//        int result = userRepository.deleteByUserId(testUser.getUserId());
//        Assertions.assertAll(
//                ()->Assertions.assertEquals(1,result),
//                ()->Assertions.assertFalse(userRepository.findById(testUser.getUserId()).isPresent())
//        );
//    }
//
//    @Test
//    @Order(7)
//    @DisplayName("user 수정")
//    void update() {
//        testUser.setUserName("nhn아카데미");
//        testUser.setUserAuth(User.Auth.ROLE_ADMIN);
//        testUser.setUserBirth("20100505");
//        testUser.setUserPoint(20_0000);
//        testUser.setUserPassword("new-password");
//
//        int result = userRepository.update(testUser);
//        Assertions.assertAll(
//                ()-> Assertions.assertEquals(1,result),
//                ()-> Assertions.assertEquals(testUser, userRepository.findById(testUser.getUserId()).get())
//        );
//    }
//
//    @Test
//    @Order(8)
//    @DisplayName("최근 로그인시간 update")
//    void updateLatestLoginAtByUserId() {
//        int result = userRepository.updateLatestLoginAtByUserId(testUser.getUserId(),LocalDateTime.now());
//        Assertions.assertEquals(1,result);
//    }
//
//    @Test
//    @Order(8)
//    @DisplayName("updateUser")
//    void updateUserTest() {
//        userRepository.updateUser(testUser.getUserId(), "nhn", "a123");
//        User updatedUser = userRepository.findById(testUser.getUserId()).get();
//        Assertions.assertAll(
//                () -> Assertions.assertEquals("nhn", updatedUser.getUserName()),
//                () -> Assertions.assertEquals("a123", updatedUser.getUserPassword())
//        );
//    }
//
//    @Test
//    @Order(9)
//    @DisplayName("count by user id")
//    void countByUserIdTest() {
//        int result = userRepository.countByUserId(testUser.getUserId());
//        Assertions.assertEquals(1, result);
//    }
//
//    @Test
//    @Order(10)
//    @DisplayName("update user point")
//    void updateUserPointTest() {
//        userRepository.updateUserPoint(testUser.getUserId(), 100_0000);
//        User updatedUser = userRepository.findById(testUser.getUserId()).get();
//        Assertions.assertEquals(200_0000, updatedUser.getUserPoint());
//    }
//
//    @Test
//    @Order(11)
//    @DisplayName("count total user")
//    void totalCountTest() {
//        long before = userRepository.totalCount();
//        userRepository.save(new User("nhnacademy-test-user2","nhn아카데미2","nhnacademy-test-password2","19900502", User.Auth.ROLE_USER,100_0000,LocalDateTime.now(),null, false));
//        long after = userRepository.totalCount();
//        Assertions.assertEquals(before + 1, after);
//    }
//
//    @Test
//    @Order(12)
//    @DisplayName("find all users")
//    void findAllUsersTest() {
//
//        for (int i = 0; i < 5; i++) {
//            User user = new User(
//                    "pageUser" + i,
//                    "name" + i,
//                    "pw" + i,
//                    "19900101",
//                    User.Auth.ROLE_USER,
//                    0,
//                    LocalDateTime.now(),
//                    null,
//                    false
//            );
//            userRepository.save(user);
//
//            int pageSize = 2;
//            Page<User> page1 = userRepository.findAllUsers(1, pageSize);
//        }
//    }
//}