package com.nhnacademy.shoppingmall.common.mvc.controller;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.exception.ControllerNotFoundException;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;

import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Slf4j
public class ControllerFactory {
    public static final String CONTEXT_CONTROLLER_FACTORY_NAME = "CONTEXT_CONTROLLER_FACTORY";

    // 여기에 모든 컨트롤러 객체를 싱글톤(하나만 생성)으로 저장함
    private final ConcurrentMap<String, Object> beanMap = new ConcurrentHashMap<>();

    // 애플리케이션이 시작될 때(WebAppInitializer), BaseController를 구현한 모든 클래스 목록이 Set<Class<?>> c로 전달됨
    public void initialize(Set<Class<?>> c, ServletContext ctx) {

        if (Objects.isNull(c)) {
            log.info("Controller not found");
            return;
        }

        /*todo#5-1 ControllerFactory 초기화, 아래 설명을 참고하여 구현합니다.
         * 1. Set<Class<?>> c 에는 com.nhnacademy.shoppingmall.common.initialize.WebAppInitializer 에서  HandlesTypes에
         * com.nhnacademy.shoppingmall.common.mvc.controller.BaseController.class인 class를 set에 담겨서 parameter로 전달 됩니다.
         * BaseController를 구현한 Controller class가 전달됩니다.
         *
         * 2.Java Reflection API를 사용하여 Controller class의 instance를 생성하고 beanMap에 등록합니다. key/value는 다음과 같습니다.
         *  ex) key= GET-/index.do , value = IndexController's instance
         *
         * 3. @RequestMapping(method = RequestMapping.Method.GET,value = {"/index.do","/main.do"}) 처럼 value는 String 배열일 수 있습니다.
         *  즉 /index.do, /main.do -> IndexController로 맵핑 됩니다.
         */

        //#todo5-2 ctx(ServletContext)에  attribute를 추가합니다. -> key : CONTEXT_CONTROLLER_FACTORY_NAME, value : ControllerFactory

        for (Class<?> clazz : c) {
            if (clazz.isAnnotationPresent(RequestMapping.class)) { // 전달받은 클래스들 중 @RequestMapping 붙어있는 클래스만 골라냄 (안 붙어있는 클래스는 컨트롤러가 아니라고 판단하고 무시)
                try {
                    // 실행 중에 클래스 정보(clazz)만 가지고 객체 생성 (리플렉션)
                    Object controller = clazz.getDeclaredConstructor().newInstance();

                    // 클래스 위에 적힌 @RequestMapping(method=..., value=...) 설정값들을 코드로 읽어옴
                    RequestMapping requestMapping = clazz.getAnnotation(RequestMapping.class);

                    String method = requestMapping.method().name();
                    String[] values = requestMapping.value();

                    // 하나의 컨트롤러가 여러 주소에 대응할 수 있도록 반복문 돌림
                    // 예) IndexController가 /index.do와 /main.do 두 곳에 연결되어있다면, beanMap에는 두 개의 키가 생성되지만 Value(객체)는 동일한 IndexController를 가리킴
                    for (String path : values) {
                        String key = getKey(method, path);
                        beanMap.put(key, controller);
                        log.debug("Controller Mapping: {} -> {}", key, clazz.getName());
                    }
                } catch (NoSuchMethodException | InstantiationException | IllegalAccessException |
                         InvocationTargetException e) {
                    log.error("컨트롤러 초기화 중 오류 발생: {}", clazz.getName(), e);
                    throw new RuntimeException(e);
                }
            }
        }

        ctx.setAttribute(CONTEXT_CONTROLLER_FACTORY_NAME, this);
    }

    // 만약 사용자가 등록하지 않은 주소로 들어오면 beanMap에서 찾을 수 없음 -> 예외 던짐
    private Object getBean(String key) {
        //todo#5-3 beanMap에서 controller 객체를 반환 합니다.
        Object bean = this.beanMap.get(key); // key가 준비되었으니, beanMap에서 해당 컨트롤러를 꺼냄

        // 해당 컨트롤러가 없다면, (만들지 않은 이상한 주소로 왔다면 beanMap에 key가 없을거임) 예외 던짐
        if (Objects.isNull(bean)) {
            throw new ControllerNotFoundException(key);
        }

        // 해당 컨트롤러가 있다면, 그 컨트롤러 객체를 반환해서 실행하게 함
        return bean;
    }

    // request에서 현재 접속 정보 뽑아옴
    public Object getController(HttpServletRequest request) {
        //todo#5-4 request의 method, servletPath를 이용해서 Controller 객체를 반환합니다.
        String method = request.getMethod(); // 사용자가 보낸 방식(POST/GET)
        String path = request.getServletPath(); // 사용자가 요청한 주소 (/index.do)
        return getController(method, path); // getKey에 전달 -> 현재 요청에 맞는 위치(key)가 나옴
    }

    public Object getController(String method, String path) {
        //todo#5-5 method, path를 이용해서 Controller 객체를 반환 합니다.
        return getBean(getKey(method, path));
    }

    // HTTP 통신에서 주소(path)가 같아도 전송방식(method)에 따라 하는 일이 다르기 때문
    // GET-/login.do -> 로그인 화면 보여줘라
    // POST-/login.do -> 아이디/비번 검사해서 로그인 시켜줘라
    // 이 둘 구분하기 위해 메서드-주소 조합을 유일한 키로 사용
    private String getKey(String method, String path) {
        //todo#5-6  {method}-{key}  형식으로 Key를 반환 합니다.
        //ex GET-/index.do
        //ex POST-/loginAction.do

        return method.toUpperCase() + "-" + path;
    }
}
