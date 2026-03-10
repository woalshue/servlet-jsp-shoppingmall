package com.nhnacademy.shoppingmall.thread.channel;


import com.nhnacademy.shoppingmall.thread.request.ChannelRequest;

import java.util.LinkedList;
import java.util.Queue;

// 멀티스레드 환경에서 공유자원(큐)에 대한 접근 제어하고 스레드 간의 통신 관리
public class RequestChannel {
    private final Queue<ChannelRequest> queue;
    private final int queueMaxSize;

    public RequestChannel(int queueMaxSize) {
        this.queueMaxSize = queueMaxSize;
        this.queue = new LinkedList<>();
    }

    public synchronized ChannelRequest getRequest() throws InterruptedException {

        //todo#14-3 queue가 비어있다면 대기합니다.
        while (this.queue.isEmpty()) {
            wait();
        }

        //todo#14-4 queue에서 request 반환합니다.
        notifyAll();
        return this.queue.poll();
    }

    public synchronized void addRequest(ChannelRequest request) throws InterruptedException {

        //todo#14-5 queue가 가득차있다면 요청이 소비될 때까지 대기합니다.
        while (this.queue.size() >= this.queueMaxSize) {
            wait();
        }

        //todo#14-6 queue에 요청을 추가하고 대기하고 있는 스레드를 깨웁니다
        this.queue.add(request);
        notifyAll();
    }

}
