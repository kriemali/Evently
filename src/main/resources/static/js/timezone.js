/**
 * Utilidades para manejo de zonas horarias
 * Convierte fechas UTC a la zona horaria local del usuario
 */

// Función principal para convertir fechas de eventos a zona horaria local
function convertEventDatesToUserTimezone() {
    const eventDateElements = document.querySelectorAll('.event-date[data-utc-date]');
    
    if (eventDateElements.length === 0) return;

    // Detectar la zona horaria del usuario una sola vez
    const userTimezone = Intl.DateTimeFormat().resolvedOptions().timeZone;
    
    // Crear formatter una sola vez
    const formatter = new Intl.DateTimeFormat('es-ES', {
        timeZone: userTimezone,
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        hour12: false
    });

    eventDateElements.forEach(function(element) {
        const utcDateString = element.getAttribute('data-utc-date');
        if (!utcDateString) return;

        try {
            const utcDate = new Date(utcDateString);
            const localDateString = formatter.format(utcDate);
            element.textContent = localDateString;
        } catch (error) {
            console.error('Error al convertir fecha:', error);
        }
    });

    console.log('Fechas convertidas a zona horaria:', userTimezone);
}

// Función específica para la vista de evento individual (con información de timezone)
function convertEventDateToUserTimezone() {
    const fechaElement = document.getElementById('evento-fecha');
    const timezoneInfo = document.getElementById('timezone-info');
    
    if (!fechaElement || !timezoneInfo) return;

    // Obtener la fecha UTC del atributo data
    const utcDateString = fechaElement.getAttribute('data-utc-date');
    if (!utcDateString) return;

    try {
        // Crear objeto Date desde la fecha UTC
        const utcDate = new Date(utcDateString);
        
        // Detectar la zona horaria del usuario
        const userTimezone = Intl.DateTimeFormat().resolvedOptions().timeZone;
        
        // Formatear la fecha en la zona horaria del usuario
        const formatter = new Intl.DateTimeFormat('es-ES', {
            timeZone: userTimezone,
            year: 'numeric',
            month: '2-digit',
            day: '2-digit',
            hour: '2-digit',
            minute: '2-digit',
            hour12: false
        });

        const localDateString = formatter.format(utcDate);
        
        // Actualizar el contenido del elemento
        fechaElement.innerHTML = localDateString;
        
        // Mostrar información de la zona horaria
        const timezoneOffset = utcDate.getTimezoneOffset();
        const offsetHours = Math.abs(timezoneOffset) / 60;
        const offsetSign = timezoneOffset <= 0 ? '+' : '-';
        const offsetString = `UTC${offsetSign}${offsetHours}`;
        
        timezoneInfo.textContent = `(${userTimezone} ${offsetString})`;
        
        console.log('Fecha convertida:', {
            original: utcDateString,
            local: localDateString,
            timezone: userTimezone,
            offset: offsetString
        });
        
    } catch (error) {
        console.error('Error al convertir la fecha:', error);
        // Mantener la fecha original si hay error
    }
}

// Función para obtener la zona horaria del usuario
function getUserTimezone() {
    return Intl.DateTimeFormat().resolvedOptions().timeZone;
}

// Función para obtener el offset de la zona horaria del usuario
function getUserTimezoneOffset() {
    const now = new Date();
    const offset = now.getTimezoneOffset();
    const offsetHours = Math.abs(offset) / 60;
    const offsetSign = offset <= 0 ? '+' : '-';
    return `UTC${offsetSign}${offsetHours}`;
}

// Función para formatear una fecha UTC a la zona horaria local
function formatDateToUserTimezone(utcDateString, options = {}) {
    const defaultOptions = {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit',
        hour: '2-digit',
        minute: '2-digit',
        hour12: false
    };
    
    const formatterOptions = { ...defaultOptions, ...options };
    const userTimezone = getUserTimezone();
    
    try {
        const utcDate = new Date(utcDateString);
        const formatter = new Intl.DateTimeFormat('es-ES', {
            timeZone: userTimezone,
            ...formatterOptions
        });
        
        return formatter.format(utcDate);
    } catch (error) {
        console.error('Error al formatear fecha:', error);
        return utcDateString;
    }
}

// Auto-ejecutar cuando el DOM esté listo
document.addEventListener('DOMContentLoaded', function() {
    // Ejecutar conversión general de fechas de eventos
    convertEventDatesToUserTimezone();
    
    // Ejecutar conversión específica para vista de evento individual (solo si existe)
    const eventoFecha = document.getElementById('evento-fecha');
    if (eventoFecha) {
        convertEventDateToUserTimezone();
    }
});
