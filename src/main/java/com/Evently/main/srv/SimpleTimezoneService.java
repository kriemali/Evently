package com.Evently.main.srv;

import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
public class SimpleTimezoneService {
    
    /**
     * Convierte LocalDateTime del usuario a UTC
     * @param userLocalDateTime LocalDateTime en zona horaria del usuario
     * @param userTimezone Zona horaria del usuario
     * @return LocalDateTime en UTC
     */
    public LocalDateTime toUTC(LocalDateTime userLocalDateTime, String userTimezone) {
        ZoneId userZone = ZoneId.of(userTimezone);
        return userLocalDateTime.atZone(userZone)
                .withZoneSameInstant(ZoneId.of("UTC"))
                .toLocalDateTime();
    }
    
    /**
     * Convierte LocalDateTime UTC a zona horaria del usuario
     * @param utcLocalDateTime LocalDateTime en UTC
     * @param userTimezone Zona horaria del usuario
     * @return LocalDateTime en zona horaria del usuario
     */
    public LocalDateTime fromUTC(LocalDateTime utcLocalDateTime, String userTimezone) {
        ZoneId userZone = ZoneId.of(userTimezone);
        return utcLocalDateTime.atZone(ZoneId.of("UTC"))
                .withZoneSameInstant(userZone)
                .toLocalDateTime();
    }
    
    /**
     * Detecta la zona horaria del usuario desde el navegador
     * @param userTimezoneHeader Header de zona horaria del navegador
     * @return Zona horaria del usuario o Europe/Madrid por defecto
     */
    public String detectUserTimezone(String userTimezoneHeader) {
        if (userTimezoneHeader != null && !userTimezoneHeader.isEmpty()) {
            try {
                // Validar que la zona horaria es válida
                ZoneId.of(userTimezoneHeader);
                return userTimezoneHeader;
            } catch (Exception e) {
                // Si no es válida, usar la por defecto
            }
        }
        return "Europe/Madrid"; // Zona horaria por defecto
    }
}
