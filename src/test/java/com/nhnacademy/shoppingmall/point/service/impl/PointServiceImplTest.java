package com.nhnacademy.shoppingmall.point.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.exception.InsufficientPointException;
import com.nhnacademy.shoppingmall.point.exception.PointPolicyException;
import com.nhnacademy.shoppingmall.point.repository.PointPolicyRepository;
import com.nhnacademy.shoppingmall.point.repository.PointRepository;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.time.LocalDateTime;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class PointServiceImplTest {

    private User mockUser;

    @Mock
    private PointRepository pointRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PointPolicyRepository pointPolicyRepository;
    @InjectMocks
    private PointServiceImpl pointService;

    @BeforeEach
    void setUp() {
        mockUser = new User("testUser",
                "testing",
                "testPassword",
                "19990909",
                User.Auth.ROLE_USER,
                1_000_000,
                LocalDateTime.now(),
                null,
                false
        );
    }

    @Test
    @DisplayName("recordPointChangeAsync")
    void recordPointChangeAsyncTest() {
        pointService.recordPointChange("testUser", 1000, "적립", 1);
        verify(userRepository, times(1)).updateUserPoint("testUser", 1000);
        verify(pointRepository, times(1)).save(any(PointHistory.class));
    }

    @Test
    @DisplayName("recordPointChange - no orderId")
    void recordPointChange_withOrderId() {
        pointService.recordPointChange("testUser", 500, "적립", null);
        verify(userRepository, times(1)).updateUserPoint("testUser", 500);
        verify(pointRepository, times(1)).save(any(PointHistory.class));
    }


    @Test
    @DisplayName("deductPoint - success")
    void deductPoint_success() {
        int orderId = 100;
        int pointToDeduct = 500; // 깎일 것

        // 성공했다고 정가
        when(this.userRepository.updateUserPoint(mockUser.getUserId(), -pointToDeduct)).thenReturn(1);

        this.pointService.deductPoint(mockUser.getUserId(), orderId, pointToDeduct, "테스트");

        // 유저 잔액 업이데트 -> 음수로 호출됐는지
        verify(this.userRepository).updateUserPoint(mockUser.getUserId(), -pointToDeduct);

        // 돌아갈지는 모르겠움
        verify(this.pointRepository).save(argThat(pointHistory ->
                pointHistory.getUserId().equals(mockUser.getUserId()) &&
                        pointHistory.getPoint() == -pointToDeduct &&
                        pointHistory.orderId() == orderId
        ));
    }

    @Test
    @DisplayName("deductPoint - InsufficientPoint")
    void deductPoint_InsufficientPoint() {
        int deductAmount = 500;

        // 0 리턴 -> 업데이트 실패한 것 처럼
        when(this.userRepository.updateUserPoint(anyString(), anyInt())).thenReturn(0);

        assertThrows(InsufficientPointException.class, () -> {
            this.pointService.deductPoint(mockUser.getUserId(), 100, deductAmount, "테스트");
        });
    }

    @Test
    @DisplayName("earnPoint - success")
    void earnPoint_success() {
        pointService.earnPoint("testUser", 1, 500, "적립");
        verify(userRepository, times(1)).updateUserPoint("testUser", 500);
        verify(pointRepository, times(1)).save(any(PointHistory.class));
    }

    @Test
    @DisplayName("getPointHistoryList - find, paging")
    void getPointHistoryListTest() {
        Page<PointHistory> mockPage = new Page<>(List.of(), 10L, 1, 10);
        when(pointRepository.getPointHistoryList("testUser", 1, 10)).thenReturn(mockPage);
        Page<PointHistory> result = pointService.getPointHistoryList("testUser", 1, 10);
        assertNotNull(result);
        verify(pointRepository, times(1)).getPointHistoryList("testUser", 1, 10);
    }

    @Test
    @DisplayName("calculate")
    void calculate_success() {
        when(pointPolicyRepository.findRecent()).thenReturn(10.0);
        int result = pointService.calculate(10000);
        assertEquals(1000, result);
        verify(pointPolicyRepository, times(1)).findRecent();
    }

    @Test
    @DisplayName("calculate - PointPolicyException")
    void calculate_policyNon() {
        when(pointPolicyRepository.findRecent()).thenReturn(null);
        assertThrows(PointPolicyException.class, () -> pointService.calculate(10000));
    }

    @Test
    @DisplayName("calculate - one find")
    void calculate_casheTest() {

        int totalPrice = 20000;
        double rate = 5.0;

        // findRecent() 호출되면 5.0 리턴하도록 (딱 한 번만 일어남)
        when(this.pointPolicyRepository.findRecent()).thenReturn(rate);

        // 첫 번째 호출 -> pointPolicy가 널이니까 DB 탐 (조회)
        this.pointService.calculate(totalPrice);

        // 두 번째 호출 -> 이미 pointPolicy 객체 생성돼있으므로 DB 안 탐
        this.pointService.calculate(totalPrice);

        // 마찬가지
        this.pointService.calculate(totalPrice);

        // calculate는 세 번 실행됐지만, 실제 DB타는 조회 findRecent는 딱 한 번만 함
        verify(this.pointPolicyRepository, times(1)).findRecent();
    }

    @Test
    @DisplayName("updatePolicy")
    void updatePolicyTest() {
        pointService.updatePolicy(10.0);
        verify(pointPolicyRepository, times(1)).save(10.0);
    }
}
