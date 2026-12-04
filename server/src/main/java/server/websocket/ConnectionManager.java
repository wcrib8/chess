package server.websocket;

import com.google.gson.Gson;
import org.eclipse.jetty.websocket.api.Session;
import websocket.messages.ServerMessage;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ConnectionManager {
    private final ConcurrentHashMap<Integer, Set<Session>> games = new ConcurrentHashMap<>();
    private final Gson gson = new Gson();

    public void add(int gameID, Session session) {
        games.computeIfAbsent(gameID, key -> ConcurrentHashMap.newKeySet()).add(session);
    }

    public void remove(Session session) {
        for (Set<Session> players : games.values()) {
            players.remove(session);
        }
    }

    public void sendToRoot(Session session, ServerMessage notification) throws Exception {
        if (session.isOpen()) {
            session.getRemote().sendString(gson.toJson(notification));
        }
    }

    public void broadcast(Session excludeSession, ServerMessage notification, int gameID) throws Exception {
        //String message = notification.toString(); // need toString for each server message type?
        for (Session session : games.get(gameID)) { // get specific game
            if (session.isOpen()) {
                if (!session.equals(excludeSession)) {
                    session.getRemote().sendString(gson.toJson(notification));
                }
            }
        }
    }
}
