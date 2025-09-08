package com.Evently.main.ctrl;

import com.Evently.main.srv.RecuperacionSrv;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Controller
@RequestMapping("/recuperacion")
public class RecuperacionCtrl {
    
    @Autowired
    private RecuperacionSrv recuperacionSrv;

    @GetMapping("")
    public String mostrarFormulario() {
        return "recuperacion";
    }
    
    @PostMapping("/solicitar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> solicitarRecuperacion(@RequestParam String email) {
        Map<String, Object> response = recuperacionSrv.solicitarRecuperacion(email);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/verificar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> verificarPin(@RequestParam String email, @RequestParam String pin) {
        Map<String, Object> response = recuperacionSrv.verificarPin(email, pin);
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/cambiar")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> cambiarContrasena(@RequestParam String email, @RequestParam String pin, @RequestParam String nuevaContrasena) {
        // Verificar PIN antes de cambiar contraseña
        Map<String, Object> verificacion = recuperacionSrv.verificarPin(email, pin);
        if (!(Boolean) verificacion.get("success")) {
            return ResponseEntity.ok(verificacion);
        }
        
        Map<String, Object> response = recuperacionSrv.cambiarContrasena(email, nuevaContrasena);
        return ResponseEntity.ok(response);
    }
}

