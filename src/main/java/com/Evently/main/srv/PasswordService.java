package com.Evently.main.srv;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Servicio para el manejo seguro de contraseñas utilizando BCrypt
 */
@Service
public class PasswordService {
    
    // BCryptPasswordEncoder con strength 12 (más seguro que el default 10)
    private final BCryptPasswordEncoder passwordEncoder;
    
    public PasswordService() {
        this.passwordEncoder = new BCryptPasswordEncoder(12);
    }
    
    /**
     * Encripta una contraseña en texto plano usando BCrypt
     * @param plainPassword Contraseña en texto plano
     * @return Hash BCrypt de la contraseña
     */
    public String encodePassword(String plainPassword) {
        if (plainPassword == null || plainPassword.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía");
        }
        return passwordEncoder.encode(plainPassword);
    }
    
    /**
     * Verifica si una contraseña en texto plano coincide con un hash BCrypt
     * @param plainPassword Contraseña en texto plano a verificar
     * @param hashedPassword Hash BCrypt almacenado en la base de datos
     * @return true si la contraseña coincide, false en caso contrario
     */
    public boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null) {
            return false;
        }
        return passwordEncoder.matches(plainPassword, hashedPassword);
    }
    
    /**
     * Verifica si un hash necesita ser actualizado (por ejemplo, si cambió la strength)
     * @param hashedPassword Hash a verificar
     * @return true si necesita actualización, false en caso contrario
     */
    public boolean needsUpgrade(String hashedPassword) {
        return passwordEncoder.upgradeEncoding(hashedPassword);
    }
}
