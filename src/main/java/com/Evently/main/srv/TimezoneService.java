package com.Evently.main.srv;

import com.Evently.main.config.TimezoneConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

@Service
public class TimezoneService {

    @Autowired
    private TimezoneConfig timezoneConfig;

    /**
     * Convierte una fecha local a UTC para guardar en base de datos
     */
    public Timestamp toUTC(LocalDateTime localDateTime) {
        ZoneId localZone = timezoneConfig.applicationTimeZone();
        ZonedDateTime localZoned = localDateTime.atZone(localZone);
        ZonedDateTime utcZoned = localZoned.withZoneSameInstant(ZoneId.of("UTC"));
        return Timestamp.from(utcZoned.toInstant());
    }

    /**
     * Convierte una fecha UTC de la base de datos a la zona local
     */
    public LocalDateTime fromUTC(Timestamp utcTimestamp) {
        ZoneId localZone = timezoneConfig.applicationTimeZone();
        return utcTimestamp.toInstant()
                .atZone(ZoneId.of("UTC"))
                .withZoneSameInstant(localZone)
                .toLocalDateTime();
    }

    /**
     * Obtiene la fecha y hora actual en la zona local configurada
     */
    public LocalDateTime now() {
        return LocalDateTime.now(timezoneConfig.applicationTimeZone());
    }

    /**
     * Obtiene la zona horaria configurada
     */
    public ZoneId getTimeZone() {
        return timezoneConfig.applicationTimeZone();
    }
}
