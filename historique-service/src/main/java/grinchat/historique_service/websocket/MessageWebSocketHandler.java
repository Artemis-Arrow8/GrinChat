package grinchat.historique_service.websocket;

import tools.jackson.databind.ObjectMapper;
import grinchat.commun.Message;
import grinchat.historique_service.service.HistoriqueService;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class MessageWebSocketHandler extends TextWebSocketHandler {

    private final HistoriqueService historiqueService;
    private final ObjectMapper objectMapper;

    private final ConcurrentHashMap<String, Set<WebSocketSession>> groupes =
            new ConcurrentHashMap<>();

    public MessageWebSocketHandler(
            HistoriqueService historiqueService,
            ObjectMapper objectMapper) {
        this.historiqueService = historiqueService;
        this.objectMapper = objectMapper;
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        String groupe = extraireGroupe(session);

        if (groupe == null || groupe.isBlank()) {
            try {
                session.close(CloseStatus.BAD_DATA);
            } catch (IOException e) {
                e.printStackTrace();
            }
            return;
        }

        session.getAttributes().put("groupe", groupe);

        groupes.computeIfAbsent(
                groupe,
                key -> ConcurrentHashMap.newKeySet()
        ).add(session);
    }

    @Override
    protected void handleTextMessage(
            WebSocketSession session,
            TextMessage messageTexte) throws IOException {

        Message message = objectMapper.readValue(
                messageTexte.getPayload(),
                Message.class
        );

        String groupe = (String) session.getAttributes().get("groupe");

        if (groupe == null || !groupe.equals(message.getGroupe())) {
            session.close(CloseStatus.BAD_DATA);
            return;
        }

        historiqueService.publier(message);

        TextMessage diffusion = new TextMessage(
                objectMapper.writeValueAsString(message)
        );

        Set<WebSocketSession> sessions = groupes.get(groupe);

        if (sessions != null) {
            for (WebSocketSession destinataire : sessions) {
                if (destinataire.isOpen()) {
                    synchronized (destinataire) {
                        destinataire.sendMessage(diffusion);
                    }
                }
            }
        }
    }

    @Override
    public void afterConnectionClosed(
            WebSocketSession session,
            CloseStatus status) {

        String groupe = (String) session.getAttributes().get("groupe");

        if (groupe != null) {
            Set<WebSocketSession> sessions = groupes.get(groupe);

            if (sessions != null) {
                sessions.remove(session);

                if (sessions.isEmpty()) {
                    groupes.remove(groupe, sessions);
                }
            }
        }
    }

    private String extraireGroupe(WebSocketSession session) {
        if (session.getUri() == null ||
                session.getUri().getQuery() == null) {
            return null;
        }

        for (String parametre : session.getUri().getQuery().split("&")) {
            if (parametre.startsWith("groupe=")) {
                return parametre.substring("groupe=".length());
            }
        }

        return null;
    }
}