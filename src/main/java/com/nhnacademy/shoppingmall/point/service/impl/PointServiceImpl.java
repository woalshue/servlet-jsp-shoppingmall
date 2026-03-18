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

    @Override
    @Async
    @Transactional
    public void recordPointChange(String userId, int amount, String description, Integer orderId) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new PointInvalidException("userId cannot be null or blank");
        }
        // 잔액 업데이트
        this.userRepository.updateUserPoint(userId, amount);

        // 이력 저장 (기존에 PointChannelRequest에서 하던 것들)
        PointHistory pointHistory = (Objects.nonNull(orderId)) ?
                PointHistory.creatingOrder(userId, orderId, amount, description) : // 주문
                PointHistory.creatingPoint(userId, amount, description); // 회원가입 혹은 막퍼주기

        this.pointRepository.save(pointHistory);
    }

    // 차감
    @Override
    @Transactional
    public void deductPoint(String userId, int orderId, int point, String description) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new PointInvalidException("userId cannot be null or blank");
        }
        if (Objects.isNull(description) || description.isBlank()) {
            throw new PointInvalidException("description cannot be null or blank");
        }
        if (orderId <= 0) {
            throw new PointInvalidException("orderId cannot be negative or zero");
        }
        if (point <= 0) {
            throw new PointInvalidException("point cannot be negative or zero");
        }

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
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new PointInvalidException("userId cannot be null or blank");
        }
        if (Objects.isNull(description) || description.isBlank()) {
            throw new PointInvalidException("description cannot be null or blank");
        }
        if (orderId <= 0) {
            throw new PointInvalidException("orderId cannot be negative or zero");
        }
        if (point <= 0) {
            throw new PointInvalidException("point cannot be negative or zero");
        }

        // todo: 존재하는 아이디 인지 validation

        // 유저잔액 업데이트 (썻던 포인트 돌려받고 + , 적립됐던 포인트 회수 -)
        userRepository.updateUserPoint(userId, point);

        // 이력저장
        pointRepository.save(new PointHistory(userId, orderId, point, description));
    }


    @Override
    @Transactional
    public Page<PointHistory> getPointHistoryList(String userId, int page, int pageSize) {
        if (Objects.isNull(userId) || userId.isBlank()) {
            throw new PointInvalidException("userId cannot be null or blank");
        }
        if (page <= 0) {
            throw new PointInvalidException("page cannot be negative");
        }
        if (pageSize <= 0) {
            throw new PointInvalidException("page cannot be negative");
        }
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
        if (rate < 0 || rate > 100) {
            throw new PointInvalidException("rate must be between 0 and 100");
        }
        pointPolicyRepository.save(rate);
        pointPolicy = new RatePointPolicy(rate / 100.0);
        log.debug("pointPolicy cash renewal = {}", rate);
    }
}
