package com.nhnacademy.shoppingmall.thread.request;

import java.util.concurrent.atomic.AtomicLong;

// 백그라운드에서 처리될 모든 작업의 규격 정의하는 추상클래스
public abstract class ChannelRequest {
    // 여러 스레드가 동시에 ChannelRequest의 자식 객체 생성하더라도, 중복되지 않는 고유한 아이디 생성
    private static final AtomicLong ID_GENERATOR = new AtomicLong();

    // 각 요청 객체에 부여되는 고유 번호. final로 선언되어 생성 시 한 번 할당되면 변경할 수 없음
    private final long requestId;

    protected ChannelRequest() {
        // 객체가 인스턴스화 될 때 아이디 1씩 증가시키며 할당함
        requestId = ID_GENERATOR.incrementAndGet();
    }

    // 추상 메서드 (비동기로 처리할 비즈니스 로직 들어감)
    public abstract void execute();

    @Override
    public String toString() {
        return "ChannelRequest{" +
                "requestId=" + requestId +
                '}';
    }
}