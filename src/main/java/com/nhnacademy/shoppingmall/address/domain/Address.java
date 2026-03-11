package com.nhnacademy.shoppingmall.address.domain;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@ToString
@EqualsAndHashCode
@Getter
public class Address {
    private final Integer addressId;
    private final String userId;
    @Setter
    private String addressName;

    // DB 조회 시 사용
    public Address(Integer addressId, String userId, String addressName) {
        this.addressId = addressId;
        this.userId = userId;
        this.addressName = addressName;
    }

    // 아이디 없는 생성자 (처음 등록 시 사용)
    public Address(String userId, String addressName) {
        this(null, userId, addressName);
    }
}