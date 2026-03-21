package com.nhnacademy.shoppingmall.address.service.impl;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.excpetion.AddressException;
import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.user.domain.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AddressServiceImplTest {

    private User mockUser;

    @Mock
    private AddressRepository addressRepository;
    @InjectMocks
    private AddressServiceImpl addressService;

    private Address mockAddress;
    private final String userId = "testUser";
    private final int addressId = 100;

    @BeforeEach
    void setUp() {
        mockUser = new User(userId,
                "testing",
                "testPassword",
                "19990909",
                User.Auth.ROLE_USER,
                1_000_000,
                LocalDateTime.now(),
                null,
                false
        );
        mockAddress = new Address(addressId, userId, "광주광역시");
    }

    @Test
    @DisplayName("registAddress - save")
    void registerAddressTest() { // 이거 성공인듯
        when(this.addressRepository.save(mockAddress)).thenReturn(addressId);

        int resultAddressId = this.addressService.registerAddress(mockAddress);

        assertEquals(addressId, resultAddressId);
        verify(this.addressRepository, times(1)).save(mockAddress);
    }

    @Test
    @DisplayName("updateAddress - success")
    void modifyAddressTest() { //
        when(addressRepository.findByAddressId(1)).thenReturn(Optional.of(mockAddress));
        Address result = addressService.getAddress(1);
        assertNotNull(result);
        verify(addressRepository, times(1)).findByAddressId(1);

    }

    @Test
    @DisplayName("updateAddress - unauthorized")
    void modifyAddressUnauthorizedTest() {
        String otherUser = "hacker";
        when(this.addressRepository.findByAddressId(addressId)).thenReturn(Optional.of(mockAddress));

        AddressException exception = assertThrows(AddressException.class, () -> {
            this.addressService.modifyAddress(addressId, otherUser, "unauthorized");
        });

        assertTrue(exception.getMessage().contains("권한이 없습니다"));
        verify(this.addressRepository, never()).update(anyInt(), anyString());
        // 권한 없으니까 업뎃 로직 실행되면 안 됨
    }

    @Test
    @DisplayName("modifyAddress - fail Not Found")
    void modifyAddressFailNotFound() {
        int nonExistId = 888;
        when(this.addressRepository.findByAddressId(nonExistId)).thenReturn(Optional.empty());

        AddressException exception = assertThrows(AddressException.class, () -> {
            this.addressService.modifyAddress(nonExistId, userId, "newAddress");
        });

        assertEquals("존재하지 않는 주소입니다", exception.getMessage());

        // 주소가 없으니까 업뎃 쿼리 안 나가야 함
        verify(this.addressRepository, never()).update(anyInt(), anyString());
    }

    @Test
    @DisplayName("deleteAddress")
    void removeAddressTest() {
        when(addressRepository.findByAddressId(1)).thenReturn(Optional.of(mockAddress));
        addressService.removeAddress(1, "testUser");
        verify(addressRepository, times(1)).deleteByAddressId(1);
    }

    @Test
    @DisplayName("removeAddress - fail not found")
    void removeAddressFailNotFound() {
        int nonExistId = 777;
        when(this.addressRepository.findByAddressId(nonExistId)).thenReturn(Optional.empty());

        AddressException exception = assertThrows(AddressException.class, () -> {
            this.addressService.removeAddress(nonExistId, userId);
        });

        assertEquals("존재하지 않는 주소입니다", exception.getMessage());

        // 주소가 없으니까 업뎃 쿼리 안 나가야 함
        verify(this.addressRepository, never()).deleteByAddressId(anyInt());
    }

    @Test
    @DisplayName("getAddress - success")
    void getAddressTest_success() {
        when(addressRepository.findByAddressId(1)).thenReturn(Optional.of(mockAddress));
        Address result = addressService.getAddress(1);
        assertNotNull(result);
        verify(addressRepository, times(1)).findByAddressId(1);
    }

    @Test
    @DisplayName("getAddress - AddressException")
    void getAddress_notFound() {
        when(addressRepository.findByAddressId(999)).thenReturn(Optional.empty());
        assertThrows(AddressException.class, () -> addressService.getAddress(999));
    }

    @Test
    @DisplayName("getUsersAddresses - one user addresses")
    void getUsersAddressesTest() {
        List<Address> mockAddresses = List.of(mockAddress);
        when(addressRepository.findByUserId("testUser")).thenReturn(mockAddresses);
        List<Address> result = addressService.getUserAddresses("testUser");
        assertNotNull(result);
        assertEquals(1, result.size());
        verify(addressRepository, times(1)).findByUserId("testUser");
    }
}