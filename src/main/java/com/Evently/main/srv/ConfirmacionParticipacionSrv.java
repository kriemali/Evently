package com.Evently.main.srv;

import com.Evently.main.bo.Evento.Evento;
import com.Evently.main.bo.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.UUID;

@Service
public class ConfirmacionParticipacionSrv {

    @Autowired
    private EventoSrv eventoSrv;

    @Autowired
    private UsuarioSrv usuarioSrv;

    @Autowired
    private EmailSrv emailSrv;

    // Almacenar tokens de confirmación temporalmente (en producción usar Redis)
    private final Map<String, ConfirmacionData> confirmacionesTemporales = new ConcurrentHashMap<>();

    private static class ConfirmacionData {
        Integer eventoId;
        Integer usuarioId;
        String email;
        long timestamp;

        ConfirmacionData(Integer eventoId, Integer usuarioId, String email) {
            this.eventoId = eventoId;
            this.usuarioId = usuarioId;
            this.email = email;
            this.timestamp = System.currentTimeMillis();
        }

        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > 86400000; // 24 horas
        }
    }

    public Map<String, Object> solicitarParticipacion(Integer eventoId, Integer usuarioId) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Verificar si el evento existe
            Evento evento = eventoSrv.getbyid(eventoId);
            if (evento == null) {
                response.put("success", false);
                response.put("error", "Evento no encontrado");
                return response;
            }

            // Obtener información del usuario
            Usuario usuario = usuarioSrv.getbyId(usuarioId);
            if (usuario == null) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }

            // Verificar si ya participa
            if (eventoSrv.isUserParticipant(eventoId, usuarioId)) {
                response.put("success", false);
                response.put("error", "Ya participas en este evento");
                return response;
            }

            // Generar token único
            String token = UUID.randomUUID().toString();

            // Almacenar confirmación temporalmente
            confirmacionesTemporales.put(token, new ConfirmacionData(eventoId, usuarioId, usuario.getCorreo()));

            // Crear URL de confirmación
            String confirmacionUrl = "https://evently-6wi8.onrender.com/confirmarparticipacion?token=" + token;

            // Enviar email de confirmación
            emailSrv.enviarConfirmacionParticipacion(
                usuario.getCorreo(),
                usuario.getFullname(),
                evento.getNombre(),
                confirmacionUrl
            );

            boolean participacionAñadida = eventoSrv.participar(eventoId, usuarioId, 2,false);

            response.put("success", true);
            response.put("message", "Se ha enviado un email de confirmación a tu correo");

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error procesando la solicitud: " + e.getMessage());
        }

        return response;
    }

    public Map<String, Object> confirmarParticipacion(String token) {
        Map<String, Object> response = new HashMap<>();

        try {
            ConfirmacionData confirmacion = confirmacionesTemporales.get(token);

            if (confirmacion == null) {
                response.put("success", false);
                response.put("error", "Token de confirmación no válido");
                return response;
            }

            if (confirmacion.isExpired()) {
                confirmacionesTemporales.remove(token);
                response.put("success", false);
                response.put("error", "El enlace de confirmación ha expirado");
                return response;
            }

            // Verificar que el evento aún existe
            Evento evento = eventoSrv.getbyid(confirmacion.eventoId);
            if (evento == null) {
                response.put("success", false);
                response.put("error", "El evento ya no existe");
                return response;
            }

            // Verificar que el usuario aún existe
            Usuario usuario = usuarioSrv.getbyId(confirmacion.usuarioId);
            if (usuario == null) {
                response.put("success", false);
                response.put("error", "El usuario ya no existe");
                return response;
            }

            // Confirmar participación
            boolean confirmada = eventoSrv.confirmarParticipacion(confirmacion.eventoId, confirmacion.usuarioId);
            if (!confirmada) {
                response.put("success", false);
                response.put("error", "Error confirmando participación");
                return response;
            }

            // Limpiar token temporal
            confirmacionesTemporales.remove(token);

            response.put("success", true);
            response.put("message", "Participación confirmada exitosamente");
            response.put("eventoId", confirmacion.eventoId);
            response.put("eventoNombre", evento.getNombre());

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error confirmando participación: " + e.getMessage());
        }

        return response;
    }

    public Map<String, Object> reenviarConfirmacion(Integer eventoId, Integer usuarioId) {
        Map<String, Object> response = new HashMap<>();

        try {
            // Verificar si el evento existe
            Evento evento = eventoSrv.getbyid(eventoId);
            if (evento == null) {
                response.put("success", false);
                response.put("error", "Evento no encontrado");
                return response;
            }

            // Obtener información del usuario
            Usuario usuario = usuarioSrv.getbyId(usuarioId);
            if (usuario == null) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }

            // Verificar si tiene participación pendiente
            if (!eventoSrv.isUserPendingParticipant(eventoId, usuarioId)) {
                response.put("success", false);
                response.put("error", "No tienes una solicitud de participación pendiente para este evento");
                return response;
            }

            // Buscar el token existente en las confirmaciones temporales
            String tokenExistente = null;
            for (Map.Entry<String, ConfirmacionData> entry : confirmacionesTemporales.entrySet()) {
                ConfirmacionData confirmacion = entry.getValue();
                if (confirmacion.eventoId.equals(eventoId) && confirmacion.usuarioId.equals(usuarioId)) {
                    tokenExistente = entry.getKey();
                    break;
                }
            }

            if (tokenExistente == null) {
                response.put("success", false);
                response.put("error", "No se encontró una solicitud de participación pendiente");
                return response;
            }

            // Crear URL de confirmación con el token existente
            String confirmacionUrl = "https://evently-6wi8.onrender.com/confirmarparticipacion?token=" + tokenExistente;

            // Reenviar email de confirmación
            emailSrv.enviarConfirmacionParticipacion(
                usuario.getCorreo(),
                usuario.getFullname(),
                evento.getNombre(),
                confirmacionUrl
            );

            response.put("success", true);
            response.put("message", "Se ha reenviado el email de confirmación a tu correo");

        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error reenviando la confirmación: " + e.getMessage());
        }

        return response;
    }
}
