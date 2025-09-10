package com.Evently.main.ctrl;

import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.UsuarioSrv;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Controlador para la funcionalidad de login
 */
@Controller
public class LoginCtrl {

    private static final Logger logger = LoggerFactory.getLogger(LoginCtrl.class);

    @Autowired
    private UsuarioSrv usuarioSrv;

    /**
     * Muestra la página de login
     */
    @GetMapping("/login")
    public String mostrarLogin() {
        return "login";
    }

    /**
     * Procesa el formulario de login
     */
    @PostMapping("/login")
    public String procesarLogin(@RequestParam String username, 
                               @RequestParam String password, 
                               HttpSession session, 
                               Model model) {
        logger.info("Intento de login para usuario: {}", username);

        boolean valido = usuarioSrv.login(username, password);

        if (valido) {
            Usuario usuario = usuarioSrv.getbyusername(username);
            session.setAttribute("UsuarioActual", usuario);
            logger.info("Login exitoso para usuario: {}", usuario.getUsername());
            return "redirect:/feed";
        } else {
            logger.warn("Intento de login fallido para usuario: {}", username);
            model.addAttribute("status", "401");
            model.addAttribute("error", "Credenciales inválidas");
            model.addAttribute("path", "/login");
            model.addAttribute("timestamp", java.sql.Timestamp.valueOf(java.time.LocalDateTime.now()));
            model.addAttribute("message", "No se encontró coincidencia entre el usuario y la contraseña proporcionados.");
            return "error";
        }
    }
}