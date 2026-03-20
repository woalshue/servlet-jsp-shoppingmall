package com.nhnacademy.shoppingmall.address.repositroy.impl;

import com.nhnacademy.shoppingmall.address.domain.Address;
import com.nhnacademy.shoppingmall.address.repository.AddressRepository;
import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {RootConfig.class})
@TestMethodOrder(value = MethodOrderer.OrderAnnotation.class)
@Transactional // 각 테스트 후 자동 롤백
class AddressRepositoryImplTest {

    @Autowired
    private DataSource dataSource;

    @Autowired
    private AddressRepository addressRepository;

    private Address testAddress;
    private int testAddressId;

    @BeforeEach
    void setUp() {
        testAddress = new Address("test", "testAddressName");
        testAddressId = addressRepository.save(testAddress);
    }

    @Test
    @Order(1)
    @DisplayName("save")
    void save() {
        assertEquals("test", testAddress.getUserId());
    }

    @Test
    @Order(2)
    @DisplayName("deleteByAddressId")
    void deleteByAddressId() {
        int result = addressRepository.deleteByAddressId(testAddressId);
        assertEquals(1, result);
        assertFalse(addressRepository.findByAddressId(testAddressId).isPresent());
    }

    @Test
    @Order(3)
    @DisplayName("deleteByUserId")
    void deleteByUserId() {
        int result = addressRepository.deleteByUserId("test");
        assertTrue(result > 0);
    }

    @Test
    @Order(4)
    @DisplayName("update")
    void update() {
        int result = addressRepository.update(testAddressId, "업데이트주소");
        assertEquals(1, result);
    }

    @Test
    @Order(5)
    @DisplayName("findByAddressId")
    void findByAddressId() {
        Optional<Address> result = addressRepository.findByAddressId(testAddressId);
        assertTrue(result.isPresent());
        assertEquals("testAddressName", result.get().getAddressName());
    }

    @Test
    @Order(6)
    @DisplayName("findByUserId")
    void findByUserId() {
        List<Address> result = addressRepository.findByUserId("test");
        assertFalse(result.isEmpty());
    }
}