package com.nhnacademy.shoppingmall.user.domain;

import lombok.Builder;
import lombok.Getter;

import java.io.Serial;
import java.io.Serializable;

@Getter
@Builder
public class UserSession implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private final String userId;
    private final String userName;
    private final User.Auth userAuth;
    private final int userPoint;
}
