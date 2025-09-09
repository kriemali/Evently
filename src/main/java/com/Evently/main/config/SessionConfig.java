package com.Evently.main.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.session.jdbc.config.annotation.web.http.EnableJdbcHttpSession;

@Configuration
@EnableJdbcHttpSession(maxInactiveIntervalInSeconds = 86400) // 24 horas
public class SessionConfig {
    // Spring Session se configurará automáticamente usando la configuración de application.yaml
}
