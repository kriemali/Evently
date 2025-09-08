package com.Evently.main.ctrl;

import com.Evently.main.srv.ConfirmacionParticipacionSrv;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Map;

@Controller
@RequestMapping("/confirmarparticipacion")
public class ConfirmacionCtrl {

    @Autowired
    private ConfirmacionParticipacionSrv confirmacionParticipacionSrv;

    @GetMapping("")
    public String confirmarParticipacion(@RequestParam String token, Model model) {
        System.out.println("🔍 DEBUG: Endpoint /confirmarparticipacion llamado con token: " + token);
        
        try {
            if (confirmacionParticipacionSrv == null) {
                System.err.println("❌ ERROR: confirmacionParticipacionSrv es null");
                model.addAttribute("success", false);
                model.addAttribute("error", "Servicio no disponible");
                return "confirmacion-participacion";
            }
            
            System.out.println("✅ DEBUG: Servicio disponible, procesando confirmación...");
            Map<String, Object> resultado = confirmacionParticipacionSrv.confirmarParticipacion(token);
            
            if ((Boolean) resultado.get("success")) {
                System.out.println("✅ DEBUG: Confirmación exitosa");
                model.addAttribute("success", true);
                model.addAttribute("message", resultado.get("message"));
                model.addAttribute("eventoId", resultado.get("eventoId"));
                model.addAttribute("eventoNombre", resultado.get("eventoNombre"));
            } else {
                System.out.println("❌ DEBUG: Error en confirmación: " + resultado.get("error"));
                model.addAttribute("success", false);
                model.addAttribute("error", resultado.get("error"));
            }
            
        } catch (Exception e) {
            System.err.println("❌ ERROR en confirmación de participación: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("success", false);
            model.addAttribute("error", "Error interno del servidor: " + e.getMessage());
        }
        
        return "confirmacion-participacion";
    }
}
