package com.paigeon.config;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.List;
@Configuration
@PropertySource("classpath:application.properties")
@Slf4j
public class BlacklistedApiConfig {
    @Value("${blacklisted-apis}")
    private List<String> blacklistedApis;

    public List<String> getBlacklistedApis() {
        log.info("Blacklisted APIs : ", blacklistedApis);
        return blacklistedApis;
    }
}
