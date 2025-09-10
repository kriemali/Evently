package com.Evently.main.ctrl;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador para la página de portada/landing
 */
@Controller
public class LandingCtrl {
    
    /**
     * Página principal de la aplicación (portada)
     * Accesible sin autenticación
     */
    @GetMapping("/")
    public String landing() {
        return "landing";
    }
}
