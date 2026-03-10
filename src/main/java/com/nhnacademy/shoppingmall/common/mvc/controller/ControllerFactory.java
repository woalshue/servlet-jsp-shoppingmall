package com.nhnacademy.shoppingmall.common.mvc.controller;

import com.nhnacademy.shoppingmall.common.mvc.annotation.RequestMapping;
import com.nhnacademy.shoppingmall.common.mvc.exception.ControllerNotFoundException;
import com.nhnacademy.shoppingmall.user.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;

import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import org.eclipse.tags.shaded.org.apache.regexp.recompile;

import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
//todo#5-1 ControllerFactory 초기화, 아래 설명을 참고하여 구현합니다.
// * 1. Set<Class<?>> c 에는 com.nhnacademy.shoppingmall.common.initialize.WebAppInitializer 에서  HandlesTypes에
// * com.nhnacademy.shoppingmall.common.mvc.controller.BaseController.class인 class를 set에 담겨서 parameter로 전달 됩니다.
// * BaseController를 구현한 Controller class가 전달됩니다.
// *
// * 2.Java Reflection API를 사용하여 Controller class의 instance를 생성하고 beanMap에 등록합니다. key/value는 다음과 같습니다.
// *  ex) key= GET-/index.do , value = IndexController's instance
// *
// * 3. @RequestMapping(method = RequestMapping.Method.GET,value = {"/index.do","/main.do"}) 처럼 value는 String 배열일 수 있습니다.
// *  즉 /index.do, /main.do -> IndexController로 맵핑 됩니다.
 //todo#5-2 ctx(ServletContext)에  attribute를 추가합니다. -> key : CONTEXT_CONTROLLER_FACTORY_NAME, value : ControllerFactory
 //todo#5-3 beanMap에서 controller 객체를 반환 합니다.
 //todo#5-4 request의 method, servletPath를 이용해서 Controller 객체를 반환합니다.
 //todo#5-5 method, path를 이용해서 Controller 객체를 반환 합니다.
 //todo#5-6  {method}-{key}  형식으로 Key를 반환 합니다.
 */

@Slf4j
public class ControllerFactory {

    public static final String CONTEXT_CONTROLLER_FACTORY_NAME = "CONTEXT_CONTROLLER_FACTORY";
    private final ConcurrentMap<String, Object> beanMap = new ConcurrentHashMap<>();

    public void initialize(Set<Class<?>> c, ServletContext ctx) {

        if (Objects.isNull(c)) {
            log.info("Controller not found");
            return;
        }
        for (Class<?>  clazz : c) {
            RequestMapping requestMapping = clazz.getAnnotation(RequestMapping.class);
            if (Objects.isNull(requestMapping)) {
                continue;
                // Tomcat이 @HandlesTypes(BaseController.class)를 보고 BaseController 구현체를 전부 찾아서 Set<Class<?>>에 담아 전달
                // 그 중 @RequestMapping이 없는 클래스는 skip
            }
            try {
                Object instance; // Controller 객체
                try {
                    instance = clazz.getDeclaredConstructor(ServletContext.class).newInstance(ctx);
                } catch (NoSuchMethodException e) {
                    instance = clazz.getDeclaredConstructor().newInstance();
                }
                for (String value : requestMapping.value()) {
                    // beanMap에 저장하는 key와 value는 @RequestMapping에 정의되어 있음
                    String key = getKey(requestMapping.method().name(), value);
                    log.debug("key: {}", key);
                    beanMap.put(key, instance);
                }
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        ctx.setAttribute(CONTEXT_CONTROLLER_FACTORY_NAME, this);
        // setAttribute를 통해서 ServletContext에 저장
        // FrontServlet에 ServletContext에서 꺼내서 사용
        // key: CONTEXT_CONTROLLER_FACTORY_NAME, value: this(ControllerFactory)
    }

    private Object getBean(String key){
        if (Objects.isNull(key) || key.isBlank()) {
            throw new IllegalArgumentException("key cannot be null or blank");
        }
        return beanMap.get(key);
    }

    public Object getController(HttpServletRequest request){
        if (Objects.isNull(request)) {
            throw new IllegalArgumentException("request cannot be null");
        }
        String method = request.getMethod();
        String path = request.getServletPath();
        Object controller = getBean(getKey(method, path));
        if (Objects.isNull(controller)) {
            throw new ControllerNotFoundException("controller not found: %s".formatted(getKey(method, path)));
        }
        return controller;
    }

    public Object getController(String method, String path){
        if (Objects.isNull(method) || method.isBlank()) {
            throw new IllegalArgumentException("method cannot be null or blank");
        }
        if (Objects.isNull(path) || path.isBlank()) {
            throw new IllegalArgumentException("path cannot be null or blank");
        }
        Object controller = getBean(getKey(method, path));
        if (Objects.isNull(controller)) {
            throw new ControllerNotFoundException("controller not found: %s".formatted(getKey(method, path)));
        }
        return controller;
    }

    private String getKey(String method, String path){
        //ex GET-/index.do
        //ex POST-/loginAction.do
        if (Objects.isNull(method) || method.isBlank()) {
            throw new IllegalArgumentException("method cannot be null or blank");
        }
        if (Objects.isNull(path) || path.isBlank()) {
            throw new IllegalArgumentException("path cannot be null or blank");
        }
        return String.format("%s-%s", method, path);
    }
}
