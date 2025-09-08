package com.Evently.main.config;

import com.Evently.main.interceptor.SessionInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.servlet.MultipartConfigFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.unit.DataSize;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.MultipartConfigElement;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    private SessionInterceptor sessionInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(sessionInterceptor)
                .addPathPatterns("/**") // Interceptar todas las rutas
                .excludePathPatterns("/", "/login", "/register", "/recuperacion", "/static/**", "/css/**", "/js/**", "/images/**"); // Excluir páginas públicas
    }

    @Bean
    public MultipartConfigElement multipartConfigElement() {
        MultipartConfigFactory factory = new MultipartConfigFactory();
        
        // Tamaño máximo por archivo (10MB)
        factory.setMaxFileSize(DataSize.ofMegabytes(10));
        
        // Tamaño máximo total de la petición (100MB)
        factory.setMaxRequestSize(DataSize.ofMegabytes(100));
        
        // Umbral de tamaño para escribir a disco (2KB)
        factory.setFileSizeThreshold(DataSize.ofKilobytes(2));
        
        // Ubicación temporal para archivos
        factory.setLocation(System.getProperty("java.io.tmpdir"));
        
        return factory.createMultipartConfig();
    }
    
}
