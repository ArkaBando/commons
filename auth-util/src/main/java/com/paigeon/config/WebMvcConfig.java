package com.paigeon.config;

import com.paigeon.interceptor.FirebaseTokenInterceptor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;
@Slf4j
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Autowired
    private FirebaseTokenInterceptor firebaseTokenInterceptor;

    @Autowired
    private BlacklistedApiConfig blacklistedApiConfig;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        String[] blackListedApis = blacklistedApiConfig.getBlacklistedApis();
        log.info("API : " + blackListedApis);
        registry.addInterceptor(this.firebaseTokenInterceptor)
                .addPathPatterns("/api/v1/video/**")
                .addPathPatterns("/api/v1/users/**")
                .addPathPatterns("/api/v1/comment/**")
                .addPathPatterns("/api/v1/playlist/**")
                .addPathPatterns("/api/v1/subscriptions/**")
                .addPathPatterns("/video/trending/**")
                .addPathPatterns("/api/{version}/admin/user/**")
                .addPathPatterns("/api/{version}/reports/**")
                .excludePathPatterns(blackListedApis);
    }
}
