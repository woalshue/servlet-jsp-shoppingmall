package com.nhnacademy.shoppingmall.point.repository.impl;

import com.nhnacademy.shoppingmall.common.mvc.config.RootConfig;
import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.order.domain.Order;
import com.nhnacademy.shoppingmall.order.repository.OrderRepository;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.repository.PointRepository;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {
        RootConfig.class
})
@Transactional
public class PointRepositoryImplTest {

    @Autowired
    private PointRepository pointRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderRepository orderRepository;

    private final String testUserId = "testUser";

    private int testOrderId;

    @BeforeEach
    void setUp() {
        User user = new User(testUserId, "테스트유저", "0000", "20030219", User.Auth.ROLE_USER, 5000, LocalDateTime.now(), null, false);
        userRepository.save(user);

        Order order = new Order(
                testUserId,
                50000,
                0,
                500,
                LocalDateTime.now(),
                "광주광역시 동구 필문대로 309"
        );
        testOrderId = orderRepository.save(order);
    }

    @Test
    @DisplayName("saveAndTotalCount")
    void saveAndTotalCount() {
        PointHistory history = PointHistory.creatingPoint(testUserId, 1000, "포인트 드립니다");

        int result = pointRepository.save(history);

        assertEquals(1, result);
        assertEquals(1, pointRepository.totalCount(testUserId));
    }

    @Test
    @DisplayName("saveOrderPoint")
    void saveOrderPoint() {
        PointHistory history = PointHistory.creatingOrder(testUserId, testOrderId, 500, "상품구매적립");

        int result = pointRepository.save(history);

        assertEquals(1, result);

        // 페이징 조회 1페이지, 10개씩
        Page<PointHistory> historyPage = pointRepository.getPointHistoryList(testUserId, 1, 10);

        // 0번째 아이템에서 orderId 가져와야 함
        assertEquals(testOrderId, historyPage.getContent().get(0).orderId());
    }

    @Test
    @DisplayName("getPointHistoryList")
    void getPointHistoryList() {
        // 3개 이력 적립
        pointRepository.save(PointHistory.creatingPoint(testUserId, 100, "첫 번째"));
        pointRepository.save(PointHistory.creatingPoint(testUserId, 200, "두 번째"));
        pointRepository.save(PointHistory.creatingPoint(testUserId, 300, "세 번째"));

        // 페이지당 2개씩 첫 페이지 조회
        Page<PointHistory> result = pointRepository.getPointHistoryList(testUserId, 1, 2);

        assertEquals(2, result.getContent().size());
        assertEquals(3, result.getTotalCount());
        assertEquals("세 번째", result.getContent().get(0).description()); // desc정렬이니까 마지막에 넣은 세번째가 제일 첫번쨰에 와야 함
    }

}
