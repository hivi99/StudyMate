package com.studymate.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;

@Configuration
public class ClockConfig {

    @Bean
    public ZoneId studyZoneId(@Value("${studymate.timezone:Asia/Kolkata}") String timezone) {
        return ZoneId.of(timezone);
    }
}
