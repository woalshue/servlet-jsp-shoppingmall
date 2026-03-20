package com.nhnacademy.shoppingmall.user.repository;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;

import java.time.LocalDateTime;
import java.util.Optional;

public interface UserRepository {

    Optional<User> findByUserIdAndUserPassword(String userId, String userPassword);

    Optional<User> findById(String userId);

    int save(User user);

    int deleteByUserId(String userId);

    int update(User user);

    void updateUser(String userId, String userName, String userPassword);

    int updateLatestLoginAtByUserId(String userId, LocalDateTime latestLoginAt);

    int countByUserId(String userId);

    int updateUserPoint(String userId, int point);

    long totalCount();

    Page<User> findAllUsers(int page, int pageSize);

    Page<User> findAllUsersActive(int page, int pageSize);

    Page<User> findAllUsersDeleted(int page, int pageSize);

    Page<User> findRoleUsers(int page, int pageSize);

    Page<User> findRoleAdmin(int page, int pageSize);
}
