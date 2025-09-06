package com.Evently.main.config;

import org.springframework.boot.web.embedded.tomcat.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class TomcatConfig {

    @Bean
    public WebServerFactoryCustomizer<TomcatServletWebServerFactory> tomcatCustomizer() {
        return factory -> {
            factory.addConnectorCustomizers(connector -> {
                // Configurar límites específicos de Tomcat para archivos multipart
                connector.setMaxParameterCount(10000);
                connector.setMaxPostSize(100 * 1024 * 1024); // 100MB
                
                // Configurar límites específicos para archivos multipart (Spring Boot 3.x)
                connector.setProperty("maxPartCount", "100"); // Número máximo de partes (archivos + campos)
                connector.setProperty("maxPartHeaderSize", "8192"); // Tamaño máximo de headers de partes
                connector.setProperty("maxFileCount", "100");
                connector.setProperty("maxParameterCount", "10000");
                connector.setProperty("maxPostSize", "104857600"); // 100MB en bytes
                connector.setProperty("maxHttpHeaderSize", "8192"); // 8KB en bytes
                
                // Configuración adicional para manejo de archivos
                connector.setProperty("parseBodyMethods", "POST,PUT,PATCH");
            });
        };
    }
}
