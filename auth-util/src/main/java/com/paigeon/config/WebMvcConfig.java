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
        String blackListedApi = blacklistedApiConfig.getBlacklistedApis().get(0);
        log.info("API : " + blackListedApi);
        registry.addInterceptor(this.firebaseTokenInterceptor)
                .addPathPatterns("/api/v1/video/**")
                .excludePathPatterns("/api/v1/video/webhook");
    }
}
