package com.nhnacademy.shoppingmall.address.service;

import com.nhnacademy.shoppingmall.address.domain.Address;

import java.util.List;


public interface AddressService {

    // 주소 등록 (등록된 address_id 키 반환)
    int registerAddress(Address address);

    // 주소 수정
    void modifyAddress(int addressId, String userId, String addressName);

    // 특정 주소 하나 삭제
    void removeAddress(int addressId, String userId);

    // 회원 탈퇴 등을 위한 ..? 전체 삭제 (해당 유저의 모든 주소)
    void terminateAllAddress(String userId);

    // 특정 주소 하나 조회
    Address getAddress(int addressId);

    // 특정 유저 한 놈의 모든 주소 조회
    List<Address> getUserAddresses(String userId);
}
