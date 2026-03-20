package com.nhnacademy.shoppingmall.user.service;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.user.domain.User;

public interface UserService {

    User getUser(String userId);

    void saveUser(User user);

    void editUser(String userId, String userName, String userPassword);

    void deleteUser(String userId);

    User doLogin(String userId, String userPassword);

    void updatePoint(String userId, int point);

    long totalCount();

    Page<User> findAllUsers(int page, int pageSize);

    Page<User> findAllUsersActive(int page, int pageSize);

    Page<User> findAllUsersDeleted(int page, int pageSize);

    Page<User> getRoleUser(int page, int pageSize);

    Page<User> getRoleAdmin(int page, int pageSize);

    Page<User> findUsersByFilter(String filter, int page, int pageSize);

    Page<User> findUsersByRole(String roleFilter, int page, int pageSize);
}
