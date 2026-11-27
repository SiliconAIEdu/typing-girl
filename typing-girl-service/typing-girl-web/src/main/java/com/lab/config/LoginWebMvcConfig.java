package com.lab.config;

import com.lab.interceptor.LoginInterceptor;
import com.lab.modules.login.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@RequiredArgsConstructor
@Configuration
public class LoginWebMvcConfig implements WebMvcConfigurer {
    private final LoginService loginService;


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(new LoginInterceptor(loginService))
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login");
    }
}
