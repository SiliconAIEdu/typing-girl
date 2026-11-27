package com.lab.config;

import com.lab.filter.RequestWrapperFilter;
import com.lab.filter.TraceIdFilter;
import org.springframework.core.Ordered;

import javax.servlet.DispatcherType;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FilterConfig {
    private static final String API_PATH = "/api/*";
    private static final int REQUEST_WRAPPER_ORDER = 1;

    @Bean
    public FilterRegistrationBean<TraceIdFilter> traceIdFilter() {
        FilterRegistrationBean<TraceIdFilter> registration = new FilterRegistrationBean<>(new TraceIdFilter());
        registration.setDispatcherTypes(DispatcherType.REQUEST, DispatcherType.ERROR, DispatcherType.ASYNC);
        registration.setOrder(Ordered.HIGHEST_PRECEDENCE);
        return registration;
    }

    /**
     * 仅向业务 API 注册一次可重复读过滤器。
     */
    @Bean
    public FilterRegistrationBean<RequestWrapperFilter> requestWrapperFilter() {
        FilterRegistrationBean<RequestWrapperFilter> registration = new FilterRegistrationBean<>(new RequestWrapperFilter());
        registration.addUrlPatterns(API_PATH);
        registration.setOrder(REQUEST_WRAPPER_ORDER);
        return registration;
    }
}
