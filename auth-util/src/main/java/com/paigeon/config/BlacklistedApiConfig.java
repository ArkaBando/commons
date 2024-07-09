package com.paigeon.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.PropertySource;

import java.util.List;
@Configuration
@PropertySource("classpath:application.properties")
public class BlacklistedApiConfig {
    private static final Logger LOG = LoggerFactory.getLogger(BlacklistedApiConfig.class);
    @Value("#{'${blacklisted-apis}'.split(',')}")
    private String[] blacklistedApis;

    public String[] getBlacklistedApis() {
        LOG.info("Blacklisted APIs : " + blacklistedApis);
        return blacklistedApis;
    }
}
