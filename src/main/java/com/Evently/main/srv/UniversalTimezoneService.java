package com.Evently.main.srv;

import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class UniversalTimezoneService {
    
    // Zona horaria por defecto de la aplicación (Europe/Madrid)
    private static final ZoneId DEFAULT_TIMEZONE = ZoneId.of("Europe/Madrid");
    
    // Zona horaria UTC para almacenamiento en base de datos
    private static final ZoneId UTC_TIMEZONE = ZoneId.of("UTC");
    
    /**
     * Convierte una fecha local del usuario a UTC para almacenar en base de datos
     * @param localDateTime Fecha en zona horaria local del usuario
     * @param userTimezone Zona horaria del usuario (ej: "Europe/Madrid")
     * @return Timestamp en UTC
     */
    public Timestamp toUTC(LocalDateTime localDateTime, String userTimezone) {
        ZoneId userZone = ZoneId.of(userTimezone);
        ZonedDateTime userZoned = localDateTime.atZone(userZone);
        ZonedDateTime utcZoned = userZoned.withZoneSameInstant(UTC_TIMEZONE);
        return Timestamp.from(utcZoned.toInstant());
    }
    
    /**
     * Convierte una fecha UTC de la base de datos a la zona horaria del usuario
     * @param utcTimestamp Timestamp en UTC
     * @param userTimezone Zona horaria del usuario (ej: "Europe/Madrid")
     * @return LocalDateTime en la zona horaria del usuario
     */
    public LocalDateTime fromUTC(Timestamp utcTimestamp, String userTimezone) {
        ZoneId userZone = ZoneId.of(userTimezone);
        return utcTimestamp.toInstant()
                .atZone(UTC_TIMEZONE)
                .withZoneSameInstant(userZone)
                .toLocalDateTime();
    }
    
    /**
     * Convierte una fecha UTC a ZonedDateTime en la zona horaria del usuario
     * @param utcTimestamp Timestamp en UTC
     * @param userTimezone Zona horaria del usuario
     * @return ZonedDateTime en la zona horaria del usuario
     */
    public ZonedDateTime fromUTCToZoned(Timestamp utcTimestamp, String userTimezone) {
        ZoneId userZone = ZoneId.of(userTimezone);
        return utcTimestamp.toInstant()
                .atZone(UTC_TIMEZONE)
                .withZoneSameInstant(userZone);
    }
    
    /**
     * Convierte una fecha local del usuario a ZonedDateTime en UTC
     * @param localDateTime Fecha en zona horaria local del usuario
     * @param userTimezone Zona horaria del usuario
     * @return ZonedDateTime en UTC
     */
    public ZonedDateTime toUTCZoned(LocalDateTime localDateTime, String userTimezone) {
        ZoneId userZone = ZoneId.of(userTimezone);
        ZonedDateTime userZoned = localDateTime.atZone(userZone);
        return userZoned.withZoneSameInstant(UTC_TIMEZONE);
    }
    
    /**
     * Obtiene la zona horaria por defecto de la aplicación
     */
    public ZoneId getDefaultTimezone() {
        return DEFAULT_TIMEZONE;
    }
    
    /**
     * Obtiene la zona horaria UTC
     */
    public ZoneId getUTCTimezone() {
        return UTC_TIMEZONE;
    }
    
    /**
     * Detecta la zona horaria del usuario desde el navegador (si está disponible)
     * @param userTimezoneHeader Header de zona horaria del navegador
     * @return Zona horaria del usuario o la por defecto si no se puede detectar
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
        return DEFAULT_TIMEZONE.getId();
    }
    
    /**
     * Formatea una fecha para mostrar al usuario
     * @param zonedDateTime Fecha con zona horaria
     * @param pattern Patrón de formato (ej: "dd/MM/yyyy HH:mm")
     * @return Fecha formateada como string
     */
    public String formatForUser(ZonedDateTime zonedDateTime, String pattern) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
        return zonedDateTime.format(formatter);
    }
}
