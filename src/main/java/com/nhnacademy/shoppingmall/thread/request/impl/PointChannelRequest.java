package com.nhnacademy.shoppingmall.thread.request.impl;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import com.nhnacademy.shoppingmall.thread.request.ChannelRequest;
import com.nhnacademy.shoppingmall.user.domain.User;
import com.nhnacademy.shoppingmall.user.repository.impl.UserRepositoryImpl;
import com.nhnacademy.shoppingmall.user.service.UserService;
import com.nhnacademy.shoppingmall.user.service.impl.UserServiceImpl;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public class PointChannelRequest extends ChannelRequest {
    private final String userId;
    private final int amount;

    private final UserService userService = new UserServiceImpl(new UserRepositoryImpl());

    public PointChannelRequest(String userId, int amount) {
        this.userId = userId;
        this.amount = amount;
    }

    @Override
    public void execute() {
        //todo#14-5 포인트 적립구현, connection은 point적립이 완료되면 반납합니다.
        log.debug("pointChannel execute");

        if(this.amount == 0) {
            return; // amount가 0인 경우 처리 -> 불필요한 DB연결 시간 아낄 수 있음
        }

        DbConnectionThreadLocal.initialize();

        try {
            log.debug("포인트 적립: 유저 = {}, 금액 = {}", this.userId, this.amount);

            User user = userService.getUser(userId);
            if (Objects.nonNull(user)) {
                int updatedPonit = user.getUserPoint() + this.amount;
                user.setUserPoint(updatedPonit);
                this.userService.updateUser(user);

                log.debug("유저 {}에게 {} 포인트 적립 완료", userId, this.amount);
            }
        } catch (Exception e) {
            log.error("포인트 적립 중 에러 발생: {}", e.getMessage());
            DbConnectionThreadLocal.setSqlError(true); // 에러 발생 시 롤백 마킹
        } finally {
            log.debug("PointChannelRequest 종료 및 커넥션 반납");
            DbConnectionThreadLocal.reset();
        }
    }
}
