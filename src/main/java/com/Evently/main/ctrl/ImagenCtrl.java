package com.Evently.main.ctrl;

import com.Evently.main.srv.ImagenSrv;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/imagen")
public class ImagenCtrl {

    @Autowired
    private ImagenSrv imagenSrv;

    @GetMapping("/{id}")
    public ResponseEntity<byte[]> obtenerImagen(@PathVariable int id) {
        try {
            byte[] imagen = imagenSrv.getbyId(id);
            
            if (imagen == null || imagen.length == 0) {
                return ResponseEntity.notFound().build();
            }
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.IMAGE_JPEG); // Asumimos JPEG por defecto
            headers.setContentLength(imagen.length);
            headers.setCacheControl("max-age=3600"); // Cache por 1 hora
            
            return new ResponseEntity<>(imagen, headers, HttpStatus.OK);
            
        } catch (Exception e) {
            System.err.println("Error obteniendo imagen " + id + ": " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}
