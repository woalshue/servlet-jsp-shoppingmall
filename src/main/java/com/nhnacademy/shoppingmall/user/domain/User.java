package com.nhnacademy.shoppingmall.user.domain;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Getter
@ToString
@EqualsAndHashCode
public class User {

    public enum Auth {
        ROLE_ADMIN, ROLE_USER
    }

    private final String userId;
    private String userName;
    private String userPassword;
    private String userBirth;
    private Auth userAuth;
    private int userPoint;
    private final LocalDateTime createdAt;
    private final boolean isDeleted;

    @Setter
    private LocalDateTime latestLoginAt;

    @SuppressWarnings("java:S107")
    public User(String userId, String userName, String userPassword, String userBirth, Auth userAuth, int userPoint, LocalDateTime createdAt, LocalDateTime latestLoginAt, boolean isDeleted) {
        this.userId = Objects.requireNonNull(userId, "userId cannot be null");
        this.userName = Objects.requireNonNull(userName, "userName cannot be null");
        this.userPassword = Objects.requireNonNull(userPassword, "userPassword cannot be null");
        this.userBirth = Objects.requireNonNull(userBirth, "userBirth cannot be null");
        this.userAuth = Objects.requireNonNull(userAuth, "userAuth cannot be null");
        this.userPoint = userPoint;
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt cannot be null");
        this.latestLoginAt = latestLoginAt;
        this.isDeleted = isDeleted;
    }

    public void setUserName(String userName) {
        if (Objects.isNull(userName) || userName.isBlank()) {
            throw new IllegalArgumentException("userName cannot be null or blank");
        }
        this.userName = userName;
    }

    public void setUserPassword(String userPassword) {
        if (Objects.isNull(userPassword) || userPassword.isBlank()) {
            throw new IllegalArgumentException("userPassword cannot be null or blank");
        }
        this.userPassword = userPassword;
    }

    public void setUserBirth(String userBirth) {
        if (Objects.isNull(userBirth) || userBirth.isBlank()) {
            throw new IllegalArgumentException("userBirth cannot be null or blank");
        }
        this.userBirth = userBirth;
    }

    public void setUserAuth(Auth userAuth) {
        if (Objects.isNull(userAuth)) {
            throw new IllegalArgumentException("userAuth cannot be null");
        }
        this.userAuth = userAuth;
    }

    public void setUserPoint(int userPoint) {
        if (userPoint < 0) {
            throw new IllegalArgumentException("userPoint cannot be negative");
        }
        this.userPoint = userPoint;
    }

    public boolean isEnoughPoint(int totalPrice) {
        return this.userPoint >= totalPrice;
    }
}