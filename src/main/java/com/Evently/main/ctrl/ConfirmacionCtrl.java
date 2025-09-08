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
        
        try {
            if (confirmacionParticipacionSrv == null) {
                System.err.println("ERROR: confirmacionParticipacionSrv es null");
                model.addAttribute("success", false);
                model.addAttribute("error", "Servicio no disponible");
                return "confirmacion-participacion";
            }
            
            Map<String, Object> resultado = confirmacionParticipacionSrv.confirmarParticipacion(token);
            
            if ((Boolean) resultado.get("success")) {
                model.addAttribute("success", true);
                model.addAttribute("message", resultado.get("message"));
                model.addAttribute("eventoId", resultado.get("eventoId"));
                model.addAttribute("eventoNombre", resultado.get("eventoNombre"));
            } else {
                model.addAttribute("success", false);
                model.addAttribute("error", resultado.get("error"));
            }
            
        } catch (Exception e) {
            System.err.println("ERROR en confirmación de participación: " + e.getMessage());
            e.printStackTrace();
            model.addAttribute("success", false);
            model.addAttribute("error", "Error interno del servidor: " + e.getMessage());
        }
        
        return "confirmacion-participacion";
    }
}
