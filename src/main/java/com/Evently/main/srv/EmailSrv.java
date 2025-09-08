package com.Evently.main.srv;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailSrv {
    
    @Autowired
    private JavaMailSender mailSender;
    
    public void enviarPinRecuperacion(String email, String pin) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("evently.uah@gmail.com");
            message.setTo(email);
            message.setSubject("🔐 Código de Recuperación - Evently");
            message.setText(crearMensajePin(pin));
            
            mailSender.send(message);
            System.out.println("✅ Email de recuperación enviado a: " + email);
        } catch (Exception e) {
            System.err.println("❌ Error enviando email: " + e.getMessage());
            throw new RuntimeException("Error enviando email de recuperación", e);
        }
    }
    
    public void enviarConfirmacionParticipacion(String email, String nombreUsuario, String nombreEvento, String confirmacionUrl) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom("evently.uah@gmail.com");
            message.setTo(email);
            message.setSubject("🎉 Confirma tu participación - Evently");
            message.setText(crearMensajeConfirmacion(nombreUsuario, nombreEvento, confirmacionUrl));
            
            mailSender.send(message);
            System.out.println("✅ Email de confirmación de participación enviado a: " + email);
        } catch (Exception e) {
            System.err.println("❌ Error enviando email de confirmación: " + e.getMessage());
            throw new RuntimeException("Error enviando email de confirmación de participación", e);
        }
    }
    
    private String crearMensajePin(String pin) {
        return String.format("""
            🎉 ¡Hola desde Evently!
            
            Has solicitado recuperar tu contraseña en nuestra plataforma.
            
            📱 Tu código de verificación es:
            
            ╔══════════════════════════════════════╗
            ║              %s              ║
            ╚══════════════════════════════════════╝
            
            ⏰ Este código expirará en 10 minutos.
            
            🔒 Si no solicitaste este cambio, ignora este email.
            
            ¡Gracias por usar Evently!
            
            El equipo de Evently
            📧 evently.uah@gmail.com
            """, pin);
    }
    
    private String crearMensajeConfirmacion(String nombreUsuario, String nombreEvento, String confirmacionUrl) {
        return String.format("""
            🎉 ¡Hola %s!
            
            Has solicitado participar en el evento "%s" en Evently.
            
            Para confirmar tu participación, haz clic en el siguiente enlace:
            
            🔗 %s
            
            ⏰ Este enlace expirará en 24 horas.
            
            🎊 ¡Esperamos verte en el evento!
            
            Si no solicitaste participar en este evento, ignora este email.
            
            ¡Gracias por usar Evently!
            
            El equipo de Evently
            📧 evently.uah@gmail.com
            """, nombreUsuario, nombreEvento, confirmacionUrl);
    }
}
