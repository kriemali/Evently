package com.Evently.main.websocket;

import com.Evently.main.bo.Mensaje;
import com.Evently.main.bo.Usuario;
import com.Evently.main.srv.MensajeSrv;
import com.Evently.main.srv.UsuarioSrv;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatWebSocketHandler extends TextWebSocketHandler {

    // Mapa para mantener conexiones activas por usuario
    private static final Map<Integer, WebSocketSession> userSessions = new ConcurrentHashMap<>();
    private static final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        Integer userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.put(userId, session);
        } else {
            session.close();
        }
    }

    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) throws Exception {
        try {
            JsonNode messageData = objectMapper.readTree(message.getPayload());
            String messageType = messageData.get("type").asText();

            switch (messageType) {
                case "send_message":
                    handleSendMessage(session, messageData);
                    break;
                case "ping":
                    handlePing(session);
                    break;
                default:
                    sendErrorMessage(session, "Tipo de mensaje no reconocido");
            }
        } catch (Exception e) {
            sendErrorMessage(session, "Error procesando mensaje");
        }
    }

    private void handleSendMessage(WebSocketSession session, JsonNode messageData) {
        try {
            Integer senderId = getUserIdFromSession(session);
            Integer receiverId = messageData.get("receiverId").asInt();
            String content = messageData.get("content").asText();

            if (senderId == null) {
                sendErrorMessage(session, "Usuario no autenticado");
                return;
            }

            // Validar contenido
            if (content == null || content.trim().isEmpty()) {
                sendErrorMessage(session, "El mensaje no puede estar vacío");
                return;
            }

            if (content.length() > 500) {
                sendErrorMessage(session, "El mensaje es demasiado largo (máximo 500 caracteres)");
                return;
            }

            // Verificar que el receptor es amigo del emisor
            UsuarioSrv usuarioSrv = new UsuarioSrv();
            List<Usuario> amigos = usuarioSrv.getAmigos(senderId);
            boolean esAmigo = amigos.stream().anyMatch(amigo -> amigo.getId().equals(receiverId));

            if (!esAmigo) {
                sendErrorMessage(session, "Solo puedes enviar mensajes a tus amigos");
                return;
            }

            // Crear y guardar mensaje
            Mensaje nuevoMensaje = new Mensaje();
            nuevoMensaje.setEmisor(senderId);
            nuevoMensaje.setReceptor(receiverId);
            nuevoMensaje.setContenido(content.trim());

            int mensajeId = MensajeSrv.crearMensaje(nuevoMensaje);

            if (mensajeId > 0) {
                // Obtener el mensaje completo con timestamp
                Mensaje mensajeCompleto = MensajeSrv.getById(mensajeId);
                
                // Obtener información del emisor
                Usuario emisor = usuarioSrv.getbyId(senderId);

                // Enviar confirmación al emisor
                sendMessage(session, createMessage("message_sent", Map.of(
                    "success", true,
                    "mensajeId", mensajeId,
                    "timestamp", mensajeCompleto.getFecha().getTime()
                )));

                // Enviar mensaje al receptor si está conectado
                WebSocketSession receiverSession = userSessions.get(receiverId);
                if (receiverSession != null && receiverSession.isOpen()) {
                    Map<String, Object> messageForReceiver = Map.of(
                        "type", "new_message",
                        "mensajeId", mensajeId,
                        "senderId", senderId,
                        "senderName", emisor.getFullname(),
                        "senderUsername", emisor.getUsername(),
                        "content", content,
                        "timestamp", mensajeCompleto.getFecha().getTime(),
                        "editado", false
                    );

                    sendMessage(receiverSession, messageForReceiver);
                }

            } else {
                sendErrorMessage(session, "Error al guardar el mensaje");
            }

        } catch (Exception e) {
            sendErrorMessage(session, "Error interno del servidor");
        }
    }

    private void handlePing(WebSocketSession session) {
        try {
            sendMessage(session, Map.of("type", "pong"));
        } catch (Exception e) {
            // Silenciar error
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        Integer userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.remove(userId);
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        Integer userId = getUserIdFromSession(session);
        if (userId != null) {
            userSessions.remove(userId);
        }
    }

    // Métodos auxiliares

    private Integer getUserIdFromSession(WebSocketSession session) {
        try {
            String query = session.getUri().getQuery();
            if (query != null) {
                String[] params = query.split("&");
                for (String param : params) {
                    String[] keyValue = param.split("=");
                    if (keyValue.length == 2 && "userId".equals(keyValue[0])) {
                        return Integer.parseInt(keyValue[1]);
                    }
                }
            }
        } catch (Exception e) {
            // Silenciar error
        }
        return null;
    }

    private void sendMessage(WebSocketSession session, Object message) {
        try {
            if (session.isOpen()) {
                String jsonMessage = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(jsonMessage));
            }
        } catch (IOException e) {
            // Silenciar error
        }
    }

    private void sendErrorMessage(WebSocketSession session, String error) {
        sendMessage(session, createMessage("error", Map.of("message", error)));
    }

    private Map<String, Object> createMessage(String type, Map<String, Object> data) {
        Map<String, Object> message = new HashMap<>();
        message.put("type", type);
        message.putAll(data);
        return message;
    }

    // Método estático para enviar mensajes desde otros componentes
    public static void sendMessageToUser(Integer userId, Object message) {
        WebSocketSession session = userSessions.get(userId);
        if (session != null && session.isOpen()) {
            try {
                String jsonMessage = objectMapper.writeValueAsString(message);
                session.sendMessage(new TextMessage(jsonMessage));
            } catch (IOException e) {
                // Silenciar error
            }
        }
    }

    public static boolean isUserConnected(Integer userId) {
        WebSocketSession session = userSessions.get(userId);
        return session != null && session.isOpen();
    }
}
