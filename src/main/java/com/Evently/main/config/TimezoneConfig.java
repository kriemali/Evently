package com.Evently.main.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;

@Configuration
public class TimezoneConfig {

    @Value("${TIMEZONE:UTC}")
    private String timezone;

    @Bean
    public ZoneId applicationTimeZone() {
        return ZoneId.of(timezone);
    }

    public String getTimezone() {
        return timezone;
    }
}
