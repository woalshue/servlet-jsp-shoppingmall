package com.nhnacademy.shoppingmall.point.service.impl;

import com.nhnacademy.shoppingmall.common.page.Page;
import com.nhnacademy.shoppingmall.point.domain.PointHistory;
import com.nhnacademy.shoppingmall.point.domain.PointPolicy;
import com.nhnacademy.shoppingmall.point.domain.RatePointPolicy;
import com.nhnacademy.shoppingmall.point.exception.InsufficientPointException;
import com.nhnacademy.shoppingmall.point.exception.PointInvalidException;
import com.nhnacademy.shoppingmall.point.exception.PointPolicyException;
import com.nhnacademy.shoppingmall.point.repository.PointPolicyRepository;
import com.nhnacademy.shoppingmall.point.repository.PointRepository;
import com.nhnacademy.shoppingmall.point.service.PointService;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;

@Slf4j
@Service
public class PointServiceImpl implements PointService {

    @Autowired
    private PointRepository pointRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PointPolicyRepository pointPolicyRepository;

    private PointPolicy pointPolicy = null; // 캐시 -> calculate()에서 널이면 DB에서 가져오는 로직 있음

    // 회원가입용 (비동기)
    @Async
    @Override
    @Transactional
    public void recordPointChangeAsync(String userId, int amount, String description, Integer orderId) {
        doRecordPointChange(userId, amount, description, orderId);
    }

    // 출석용 (동기)
    @Override
    @Transactional
    public void recordPointChange(String userId, int amount, String description, Integer orderId) {
        doRecordPointChange(userId, amount, description, orderId);
    }

    // 회원가입 및 출석 시 포인트 적립 (동기 / 비동기) -> 코드 중복줄이기 위해 헬퍼메서드 만듬
    private void doRecordPointChange(String userId, int amount, String description, Integer orderId) {
        this.userRepository.updateUserPoint(userId, amount);

        PointHistory pointHistory = Objects.nonNull(orderId) ?
                PointHistory.creatingOrder(userId, orderId, amount, description) :
                PointHistory.creatingPoint(userId, amount, description);

        this.pointRepository.save(pointHistory);
    }

    // 차감
    @Override
    @Transactional
    public void deductPoint(String userId, int orderId, int point, String description) {

        // 유저잔액 업데이트
        int isSuccess = userRepository.updateUserPoint(userId, -point);
        if (isSuccess == 0) {
            log.error("Not enough point on this user: userId = {}, toDeductPoint = {}", userId, point);
            throw new InsufficientPointException("Not enough point");
        }

        // 이력 저장 (차감내역 / 적립내역)
        // 애초에 deductPoint는 차감의 의미를 내포하고 있으므로, 호출부에서까지 -를 붙여서 호출할 필요는 없음
        // 따라서 부호 붙여주기
        pointRepository.save(new PointHistory(userId, orderId, -point, description));
    }

    // 적립
    @Override
    @Transactional
    public void earnPoint(String userId, int orderId, int point, String description) {

        // 유저잔액 업데이트 (썻던 포인트 돌려받고 + , 적립됐던 포인트 회수 -)
        userRepository.updateUserPoint(userId, point);

        // 이력저장
        pointRepository.save(new PointHistory(userId, orderId, point, description));
    }

    @Override
    @Transactional
    public Page<PointHistory> getPointHistoryList(String userId, int page, int pageSize) {
        return pointRepository.getPointHistoryList(userId, page, pageSize);
    }

    @Override
    @Transactional
    public int calculate(int totalPrice) {
        if (Objects.isNull(pointPolicy)) {
            Double rate = pointPolicyRepository.findRecent();
            if (Objects.isNull(rate)) {
                throw new PointPolicyException("No point policy found. Please register a policy first");
            }
            pointPolicy = new RatePointPolicy(rate / 100.0);
            log.debug("pointPolicy cash reset: rate: {}", rate);
        }
        return pointPolicy.calculate(totalPrice);
    }

    /**
     * @param rate 퍼센트 단위 (예: 10.0 = 10%)
     */
    @Override
    @Transactional
    public void updatePolicy(double rate) {
        pointPolicyRepository.save(rate);
        pointPolicy = new RatePointPolicy(rate / 100.0);
        log.debug("pointPolicy cash renewal = {}", rate);
    }
}
