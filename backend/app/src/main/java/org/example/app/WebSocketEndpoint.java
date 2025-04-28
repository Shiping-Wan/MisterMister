package org.example.app;

import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import org.json.JSONObject;

@ServerEndpoint(value = "/ws")
public class WebSocketEndpoint {

    private static final Set<Session> sessions = new CopyOnWriteArraySet<>();

    @OnOpen
    public void onOpen(Session session) {
        sessions.add(session);
        System.out.println("Connected: " + session.getId());
    }

    @OnMessage
    public String onMessage(String message, Session session) {
        System.out.println("Received from " + session.getId() + ": " + message);
        return "Echo: " + message;
    }

    @OnClose
    public void onClose(Session session) {
        sessions.remove(session);
        System.out.println("Disconnected: " + session.getId());
    }

    public static void forwardMessage(String topic, String payload) {
        for (Session session : sessions) {
            if (session.isOpen()) {
                String message = buildJSONLikeString(topic, payload);
                session.getAsyncRemote().sendText(message);
            }
        }
    }

    private static String buildJSONLikeString(String topic, String payload) {
        topic = parseTopic(topic);
        String jsonMessage = new JSONObject()
                            .put("topic", topic)
                            .put("message", payload)
                            .toString();
        return jsonMessage; 
    }

    private static String parseTopic(String topic) {
        int i = topic.length() - 1;
        char slash = '/';
        
        while (!(Character.compare(topic.charAt(i), slash) == 0)){
            i--;
        }
        
        return topic.substring(i + 1);
    }
}
