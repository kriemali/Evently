package com.Evently.main.srv;

import com.Evently.main.bo.Imagen;
import com.Evently.main.dao.ImagenDAO;
import org.springframework.stereotype.Service;

@Service
public class ImagenSrv {
    public static int insert(byte[] imagen){ //Para añadir imagen a la base de datos
        int id = ImagenDAO.insertarImagen(imagen);
        return id;
    }

    public static byte[] getbyId(int id){
        byte[] imagen = ImagenDAO.getbyId(id);
        return imagen;
    }

    public static Imagen procesar(String base64Image) {
        if (base64Image == null || base64Image.isEmpty()) {
            return null;
        }

        try {
            // Decodificamos la cadena Base64 a bytes
            byte[] imageBytes = java.util.Base64.getDecoder().decode(base64Image);

            // Creamos y devolvemos el objeto Imagen
            return new Imagen(0, imageBytes);
        } catch (Exception e) {
            System.err.println("Error al procesar la imagen: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }
}
