package com.nhnacademy.shoppingmall.common.initialize;

import com.nhnacademy.shoppingmall.thread.channel.RequestChannel;
import com.nhnacademy.shoppingmall.thread.worker.WorkerThread;

import jakarta.servlet.ServletContainerInitializer;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletException;

import java.util.Set;

// ServletContainerInitializer를 상속받음 -> 톰캣 서버 시작 전, onStartup부터 처리됨
public class PointThreadInitializer implements ServletContainerInitializer {

    @Override
    public void onStartup(Set<Class<?>> c, ServletContext ctx) throws ServletException {
        // 큐의 최대 크기 10
        RequestChannel requestChannel = new RequestChannel(10);

        //todo#14-1 servletContext에 requestChannel을 등록합니다.
        ctx.setAttribute("requestChannel", requestChannel); // ServletContext는 애플리케이션당 하나만 존재하는 전역 저장소

        //todo#14-2 WorkerThread 사작합니다.
        WorkerThread workerThread = new WorkerThread(requestChannel);
        workerThread.start();
    }
}
