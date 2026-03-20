package com.nhnacademy.shoppingmall.common.mvc.config;

import com.nhnacademy.shoppingmall.common.mvc.interceptor.LayoutInterceptor;
import com.nhnacademy.shoppingmall.controller.ControllerBase;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.stereotype.Controller;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ViewResolverRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.InternalResourceViewResolver;

// 이거 붙여야 환경설정 됨. 안 붙이면 안 됨.
// 컨트롤러 빈만 등록(인클루드)
@EnableWebMvc
@ComponentScan(
        basePackageClasses = {ControllerBase.class},
        includeFilters = @ComponentScan.Filter(
                type = FilterType.ANNOTATION,
                classes = Controller.class
        ),
        useDefaultFilters = false
)
public class WebConfig implements WebMvcConfigurer {

    @Override
    public void configureViewResolvers(ViewResolverRegistry registry) {
        InternalResourceViewResolver viewResolver = new InternalResourceViewResolver();
        viewResolver.setPrefix("/WEB-INF/views/");
        viewResolver.setSuffix(".jsp");
        registry.viewResolver(viewResolver);
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 스프링한테 '모든 요청에 이 인터셉트 적용해라' 라고 등록하는 것
        registry.addInterceptor(new LayoutInterceptor());
    }
}
