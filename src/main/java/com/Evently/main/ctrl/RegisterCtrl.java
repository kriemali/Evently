package com.Evently.main.ctrl;

import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.UsuarioSrv;
import com.Evently.main.srv.ImagenSrv;
import com.Evently.main.srv.PasswordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

@Controller
public class RegisterCtrl {
    
    @Autowired
    private PasswordService passwordService;
    
    @GetMapping("/register")
    public String mostrarRegistro() {
        return "register";
    }

    @PostMapping("/register")
    public String procesarRegistro(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("fullname") String fullname,
            @RequestParam("email") String email,
            @RequestParam(value = "profileImage", required = false) MultipartFile profileImage,
            Model model) {

        Integer Fotopordecto = 28; //Modificar dependiendo de la base de datos.
        try {
            // Crear objeto Usuario con los datos del formulario
            Usuario usuario = new Usuario();
            usuario.setUsername(username);
            // Encriptar la contraseña usando BCrypt
            String hashedPassword = passwordService.encodePassword(password);
            usuario.setPassword(hashedPassword);
            usuario.setFullname(fullname);
            usuario.setCorreo(email);
            usuario.setFotoId(Fotopordecto);
            
            // Procesar la imagen de perfil si se proporciona
            if (profileImage != null && !profileImage.isEmpty()) {
                try {
                    byte[] imageBytes = profileImage.getBytes();
                    int fotoId = ImagenSrv.insert(imageBytes);
                    
                    if (fotoId > 0) {
                        usuario.setFotoId(fotoId);
                    } else {
                        usuario.setFotoId(Fotopordecto);
                    }
                } catch (Exception e) {
                    System.out.println("Error RegisterCtrl:" + e);
                }
            }
            
            // Llamar al servicio para insertar el usuario
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            int userId = usuarioSrv.insert(usuario);
            
            if (userId > 0) {
                model.addAttribute("success", "Usuario registrado correctamente");
                return "redirect:/feed";
            } else {
                model.addAttribute("error", "Error al crear el usuario");
                return "register";
            }
            
        } catch (RuntimeException e) {
            if (e.getMessage().contains("Usuario ya existe")) {
                model.addAttribute("usernameExists", true);
            } else {
                model.addAttribute("error", e.getMessage());
            }
            return "register";
        } catch (Exception e) {
            model.addAttribute("error", "Error inesperado: " + e.getMessage());
            return "register";
        }
    }
}
