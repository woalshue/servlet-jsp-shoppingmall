package com.nhnacademy.shoppingmall.common.mvc.controller;

import com.nhnacademy.shoppingmall.common.mvc.transaction.DbConnectionThreadLocal;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;

import javax.transaction.Transactional;
import java.util.Objects;

@Slf4j
public class TransactionProxy implements BaseController {
    private final BaseController baseController;

    public TransactionProxy(final BaseController baseController) {
        this.baseController = Objects.requireNonNull(baseController);
    }

    // AOP 관점지향 프로그래밍
    @Override
    public String execute(HttpServletRequest req, HttpServletResponse resp) {
        if (this.baseController.getClass().isAnnotationPresent(Transactional.class)) {
            log.debug("Transaction Start for: {}", this.baseController.getClass().getName());
            DbConnectionThreadLocal.initialize(); // 커넥션 할당, 트랜잭션시작

            String viewName;
            try {
                viewName = this.baseController.execute(req, resp);
                return viewName;
                // 성공적으로 마쳤으면 커밋은 reset() 내부에서 sqlError가 false일 때 일어남
            } catch (Throwable e) {
                DbConnectionThreadLocal.setSqlError(true);
                log.error("[TransactionProxy] Transaction Error - Rollback: {}", baseController.getClass().getName());
                throw new RuntimeException(e);
            } finally {
                DbConnectionThreadLocal.reset();
            }
        }

        // 어노테이션 안 붙어있으면 트랜잭션 없이 바로 실행
        return this.baseController.execute(req, resp);
    }
}
