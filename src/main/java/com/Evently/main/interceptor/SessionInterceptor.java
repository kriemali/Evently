package com.Evently.main.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SessionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        
        // Obtener la URI de la petición
        String requestURI = request.getRequestURI();
        
        // Páginas públicas que no requieren autenticación
        if (requestURI.equals("/") || 
            requestURI.equals("/login") || 
            requestURI.equals("/register") ||
            requestURI.startsWith("/recuperacion") ||
            requestURI.startsWith("/static/") ||
            requestURI.startsWith("/css/") ||
            requestURI.startsWith("/js/") ||
            requestURI.startsWith("/images/")) {
            return true; // Permitir acceso
        }
        
        // Verificar si el usuario tiene sesión activa
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("UsuarioActual") != null) {
            return true; // Usuario autenticado, permitir acceso
        }
        
        // Usuario no autenticado, redirigir al login
        response.sendRedirect("/");
        return false; // No continuar con la petición
    }
}
