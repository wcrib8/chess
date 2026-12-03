package server.websocket;

import com.mysql.cj.Session;

import javax.management.Notification;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    private final ConcurrentHashMap<Integer, Session> connections = new ConcurrentHashMap<>();  // key is game id?

    public void add(int gameID, Session session) {
        connections.put(gameID, session); // gameID?
    }

    public void remove(int gameID) { // gameID was Session
        connections.remove(gameID); // gameID?
    }

    public void broadcast(Session excludeSession, Notification notification) throws IOException {
        String message = notification.toString();
        for (Session session : connections.values()) {
            if (session.isOpen()) {
                if (!session.equals(excludeSession)) {
                    session.getRemote().sendString(message);
                }
            }
        }
    }
}
