package com.nhnacademy.shoppingmall.address.service.impl;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.excpetion.AddressException;
import com.nhnacademy.shoppingmall.address.excpetion.AddressInvalidException;
import com.nhnacademy.shoppingmall.address.excpetion.AddressTableException;
import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.address.service.AddressService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressRepository addressRepository;


    // 주소 등록 (등록된 address_id 키 리턴)
    @Override
    @Transactional
    public int registerAddress(Address address) {
        if (Objects.isNull(address.getUserId()) || Objects.isNull(address.getAddressName())) {
            throw new AddressInvalidException("userId OR addressName is NULL");
        }

        log.debug("주소 등록 시작 : user = {}, address = {}", address.getUserId(), address.getAddressName());
        return this.addressRepository.save(address);
    }

    @Override
    @Transactional
    public void modifyAddress(int addressId, String userId, String addressName) {
        if (addressId < 0) {
            throw new AddressInvalidException("addressId cannot be null");
        }
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new AddressInvalidException("userId cannot be null or blank");
        }
        if (Objects.isNull(addressName) || addressName.isBlank()) {
            throw new AddressInvalidException("addressName cannot be null or blank");
        }
        checkAuthority(addressId, userId);
        addressRepository.update(addressId, addressName);
        log.debug("주소 수정 완료 : addressid = {}, newName = {}", addressId, addressName);
    }

    // 특정 주소 하나 삭제
    @Override
    @Transactional
    public void removeAddress(int addressId, String userId) {
        if (addressId < 0) {
            throw new AddressInvalidException("addressId cannot be null");
        }
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new AddressInvalidException("userId cannot be null or blank");
        }
        checkAuthority(addressId, userId);
        addressRepository.deleteByAddressId(addressId);
        log.debug("주소 삭제 완료 : addressId = {}", addressId);
    }

    @Override
    @Transactional
    public void terminateAllAddress(String userId) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new AddressInvalidException("userId cannot be null or blank");
        }
        addressRepository.deleteByUserId(userId);
        log.debug("해당 유저의 모든 주소 삭제 완료 - userId = {}", userId);
    }

    // 특정 주소 하나 조회
    @Override
    @Transactional
    public Address getAddress(int addressId) {
        if (addressId < 0) {
            throw new AddressInvalidException("addressId cannot be null");
        }
        return this.addressRepository.findByAddressId(addressId)
                .orElseThrow(() -> new AddressException("해당 주소를 찾을 수 없습니다"));
    }

    // 특정 유저 한 놈의 모든 주소 조회
    @Override
    @Transactional
    public List<Address> getUserAddresses(String userId) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new AddressInvalidException("userId cannot be null or blank");
        }

        return addressRepository.findByUserId(userId);
    }

    // 공통 권한 체크 로직
    private void checkAuthority(int addressId, String userId) {
        Address address = this.addressRepository.findByAddressId(addressId)
                .orElseThrow(() -> new AddressException("존재하지 않는 주소입니다"));

        if (!address.getUserId().equals(userId)) {
            log.warn("권한 없는 주소 접근 시도 => user = {}, targetAddressId = {}", userId, addressId);
            throw new AddressException("해당 주소에 대한 권한이 없습니다.");
        }
    }
}
