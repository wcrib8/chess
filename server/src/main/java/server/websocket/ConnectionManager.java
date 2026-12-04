package server.websocket;

import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ServerMessage;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    private final ConcurrentHashMap<Integer, Set<Session>> games = new ConcurrentHashMap<>();

    public void add(int gameID, Session session) {
        games.computeIfAbsent(gameID, key -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public void remove(Session session) {
        for (Set<Session> players : games.values()) {
            players.remove(session);
        }
    }

    public void sendToRoot(Session session, String message) throws Exception {
        if (session.isOpen()) {
            session.getRemote().sendString(message);
        }
    }

    public void broadcast(Session excludeSession, ServerMessage notification, int gameID) throws Exception {
        String message = notification.toString(); // need to string for each server message type?
        for (Session session : games.get(gameID)) { // get specific game
            if (session.isOpen()) {
                if (!session.equals(excludeSession)) {
                    session.getRemote().sendString(message);
                }
            }
        }
    }
}
