package server.websocket;

import org.eclipse.jetty.websocket.api.Session;

import javax.management.Notification;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    private final ConcurrentHashMap<Integer, Session> games = new ConcurrentHashMap<>();  // key is game id?

    public void add(int gameID, Session session) {
        games.put(gameID, session); // gameID?
    }

    public void remove(int gameID) { // gameID was Session
        games.remove(gameID); // gameID?
    }

    public void broadcast(Session excludeSession, Notification notification) throws IOException {
        String message = notification.toString();
        for (Session session : games.values()) {
            if (session.isOpen()) {
                if (!session.equals(excludeSession)) {
                    session.getRemote().sendString(message);
                }
            }
        }
    }
}
