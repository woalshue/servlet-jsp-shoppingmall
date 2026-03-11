package com.nhnacademy.shoppingmall.address.repository;

import com.nhnacademy.shoppingmall.address.domain.Address;

import java.util.List;
import java.util.Optional;

public interface AddressRepository {

    int save(Address address);

    int deleteByUserId(String userId);

    int deleteByAddressId(int addressId);

    int update(int addressId, String addressName);

    Optional<Address> findByAddressId(int addressId);

    List<Address> findByUserId(String userId);
}
