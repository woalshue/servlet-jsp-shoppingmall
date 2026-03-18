package com.nhnacademy.shoppingmall.user.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.product.exception.productexception.ProductInvalidException;
import com.nhnacademy.shoppingmall.user.exception.UserAlreadyExistsException;
import com.nhnacademy.shoppingmall.user.exception.UserInvalidException;
import com.nhnacademy.shoppingmall.user.exception.UserNotFoundException;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * //todo#4-1 회원조회
 * // todo#4-2 회원등록
 * //todo#4-3 회원수정
 * //todo#4-4 회원삭제
 * //todo#4-5 로그인 구현, userId, userPassword로 일치하는 회원 조회
 */

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = Objects.requireNonNull(userRepository, "userRepository cannot be null");
    }

    @Override
    public User getUser(String userId) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new IllegalArgumentException("userId cannot be null or blank");
        }
        return userRepository.findById(userId).orElse(null);
    }

    @Override
    public void saveUser(User user) {
        if (Objects.isNull(user)) {
            throw new IllegalArgumentException("user cannot be null");
        }
        if (userRepository.countByUserId(user.getUserId()) > 0) {
            throw new UserAlreadyExistsException("user is already member");
        }
        userRepository.save(user);
    }

    @Override
    public void updateUser(User user) {
        if (Objects.isNull(user)) {
            throw new IllegalArgumentException("user cannot be null");
        }
        if (userRepository.countByUserId(user.getUserId()) <= 0) {
            throw new UserNotFoundException("user doesn't exist");
        }
        userRepository.update(user);
    }

    @Override
    public void editUser(String userId, String userName, String userPassword) {
        if (Objects.isNull(userPassword) || userPassword.isBlank()) {

            if (Objects.isNull(userId) || userId.isBlank()) {
                throw new IllegalArgumentException("userId cannot be null or blank");
            }
            if (Objects.isNull(userName) || userName.isBlank()) {
                throw new UserInvalidException("userName cannot be null or blank");
            }

            String originPassword = userRepository
                    .findById(userId)
                    .orElseThrow(() -> new UserNotFoundException("user not found: %s".formatted(userId)))
                    .getUserPassword();

            userRepository.updateUser(userId, userName, originPassword);

        } else {

            userRepository.updateUser(userId, userName, userPassword);
        }
    }

    @Override
    public void deleteUser(String userId) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new IllegalArgumentException("userId cannot be null or blank");
        }
        if (userRepository.countByUserId(userId) <= 0) {
            throw new UserNotFoundException("user doesn't exist");
        }
        userRepository.deleteByUserId(userId);
    }

    @Override
    public void updatePoint(String userId, int point) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new IllegalStateException("userId cannot be null and blank");
        }
        userRepository.updateUserPoint(userId, point);
    }

    @Override
    public long totalCount() {
        return userRepository.totalCount();
    }

    @Override
    public Page<User> findAllUsers(int page, int pageSize) {
        if (page <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return userRepository.findAllUsers(page, pageSize);
    }

    @Override
    public Page<User> findAllUsersActive(int page, int pageSize) {
        if (page <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return userRepository.findAllUsersActive(page, pageSize);
    }

    @Override
    public Page<User> findAllUsersDeleted(int page, int pageSize) {
        if (page <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        if (pageSize <= 0) {
            throw new ProductInvalidException("productId cannot be negative or zero");
        }
        return userRepository.findAllUsersDeleted(page, pageSize);
    }

    @Override
    public User doLogin(String userId, String userPassword) {
        User user = userRepository.findByUserIdAndUserPassword(userId, userPassword)
                .orElseThrow(() -> new UserNotFoundException("user doesn't exist"));
        userRepository.updateLatestLoginAtByUserId(userId, LocalDateTime.now());
        return user;
    }

}
