package com.nhnacademy.shoppingmall.point.repository.impl;

import static org.junit.jupiter.api.Assertions.*;
import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.point.repository.PointPolicyRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        RootConfig.class
})
@Transactional
class PointPolicyRepositoryImplTest {

    @Autowired
    private PointPolicyRepository pointPolicyRepository;

    @Test
    @DisplayName("save")
    void save() {
        double rate = 10;
        int result = pointPolicyRepository.save(rate);
        assertEquals(1, result);
    }

    @Test
    @DisplayName("findRecent")
    void findRecent() {
        double rate = 10;
        int result = pointPolicyRepository.save(rate);
        double rating = pointPolicyRepository.findRecent();
        assertEquals(10.0, rating);

    }
}
