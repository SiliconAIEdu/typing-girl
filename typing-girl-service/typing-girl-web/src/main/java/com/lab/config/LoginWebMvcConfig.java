package com.lab.config;

import com.lab.interceptor.LoginInterceptor;
import com.lab.interceptor.PlayerAdminInterceptor;
import com.lab.modules.players.constant.PlayerAdminApi;
import com.lab.modules.login.service.LoginService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@RequiredArgsConstructor
@Configuration
public class LoginWebMvcConfig implements WebMvcConfigurer {
    private final LoginService loginService;

    private final PlayerAdminInterceptor playerAdminInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        String internal = PlayerAdminApi.INTERNAL + "/**";
        registry.addInterceptor(playerAdminInterceptor).addPathPatterns(internal);
        registry.addInterceptor(new LoginInterceptor(loginService))
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/auth/login", internal);
    }
}
