package com.Evently.main.srv;

import com.Evently.main.bo.Usuario;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Random;

@Service
public class RecuperacionSrv {
    
    @Autowired
    private UsuarioSrv usuarioSrv;
    
    @Autowired
    private EmailSrv emailSrv;
    
    // Almacenar PINs temporalmente (en producción usar Redis)
    private final Map<String, PinData> pinsTemporales = new ConcurrentHashMap<>();
    
    private static class PinData {
        String pin;
        String email;
        long timestamp;
        
        PinData(String pin, String email) {
            this.pin = pin;
            this.email = email;
            this.timestamp = System.currentTimeMillis();
        }
        
        boolean isExpired() {
            return System.currentTimeMillis() - timestamp > 600000; // 10 minutos
        }
    }
    
    public Map<String, Object> solicitarRecuperacion(String email) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Verificar si el email existe
            Usuario usuario = usuarioSrv.getByEmail(email);
            if (usuario == null) {
                response.put("success", false);
                response.put("error", "No existe una cuenta con este correo electrónico");
                return response;
            }
            
            // Generar PIN de 6 dígitos
            String pin = generarPin();
            
            // Almacenar PIN temporalmente
            pinsTemporales.put(email, new PinData(pin, email));
            
            // Enviar email
            emailSrv.enviarPinRecuperacion(email, pin);
            
            response.put("success", true);
            response.put("message", "Se ha enviado un código de verificación a tu correo");
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error procesando la solicitud: " + e.getMessage());
        }
        
        return response;
    }
    
    public Map<String, Object> verificarPin(String email, String pin) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            PinData pinData = pinsTemporales.get(email);
            
            if (pinData == null) {
                response.put("success", false);
                response.put("error", "No hay solicitud de recuperación para este correo");
                return response;
            }
            
            if (pinData.isExpired()) {
                pinsTemporales.remove(email);
                response.put("success", false);
                response.put("error", "El código ha expirado. Solicita uno nuevo");
                return response;
            }
            
            if (!pinData.pin.equals(pin)) {
                response.put("success", false);
                response.put("error", "Código incorrecto");
                return response;
            }
            
            // PIN correcto
            response.put("success", true);
            response.put("message", "Código verificado correctamente");
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error verificando el código: " + e.getMessage());
        }
        
        return response;
    }
    
    public Map<String, Object> cambiarContrasena(String email, String nuevaContrasena) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            PinData pinData = pinsTemporales.get(email);
            
            if (pinData == null || pinData.isExpired()) {
                response.put("success", false);
                response.put("error", "Sesión de recuperación expirada. Solicita un nuevo código");
                return response;
            }
            
            // Cambiar contraseña
            Usuario usuario = usuarioSrv.getByEmail(email);
            if (usuario == null) {
                response.put("success", false);
                response.put("error", "Usuario no encontrado");
                return response;
            }
            
            // Actualizar contraseña
            Map<String, Object> camposActualizar = new HashMap<>();
            camposActualizar.put("password", nuevaContrasena);
            
            boolean actualizado = usuarioSrv.update(usuario.getId(), camposActualizar);
            
            if (actualizado) {
                // Limpiar PIN temporal
                pinsTemporales.remove(email);
                response.put("success", true);
                response.put("message", "Contraseña cambiada exitosamente");
            } else {
                response.put("success", false);
                response.put("error", "Error actualizando la contraseña");
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Error cambiando la contraseña: " + e.getMessage());
        }
        
        return response;
    }
    
    private String generarPin() {
        Random random = new Random();
        return String.format("%06d", random.nextInt(1000000));
    }
}
