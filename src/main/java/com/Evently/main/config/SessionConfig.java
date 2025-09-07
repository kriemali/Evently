package com.Evently.main.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.session.jdbc.config.annotation.web.http.EnableJdbcHttpSession;

@Configuration
@Profile("!fallback")
@EnableJdbcHttpSession
public class SessionConfig {
    // Configuración de Spring Session JDBC solo para perfiles que no sean fallback
}
