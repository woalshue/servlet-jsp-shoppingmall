package com.nhnacademy.shoppingmall.common.mvc.config;

import com.nhnacademy.shoppingmall.common.filter.CharacterEncodingFilter;
import com.nhnacademy.shoppingmall.common.filter.WelcomePageFilter;
import jakarta.servlet.Filter;
import org.springframework.lang.Nullable;
import org.springframework.web.servlet.support.AbstractAnnotationConfigDispatcherServletInitializer;

public class WebAppInitializer extends AbstractAnnotationConfigDispatcherServletInitializer {

    @Nullable
    @Override
    protected Class<?>[] getRootConfigClasses() {
        return new Class[]{
                RootConfig.class
        };
    }

    @Nullable
    @Override
    protected Class<?>[] getServletConfigClasses() {
        return new Class[]{
                WebConfig.class
        };
    }

    @Override
    protected String[] getServletMappings() {
        return new String[]{
                "/"
        };
    }

    @Override
    protected Filter[] getServletFilters() {
        return new Filter[]{
                new CharacterEncodingFilter(),
                new WelcomePageFilter()
        };
    }
}
