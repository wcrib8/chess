package websocket;

import chess.ChessMove;
import com.google.gson.Gson;
import jakarta.websocket.*;
import websocket.commands.MakeMoveCommand;
import websocket.commands.UserGameCommand;
import websocket.messages.*;

import java.net.URI;

public class WebSocketFacade extends Endpoint {
    Session session;
    NotificationObserver notificationObserver;

    public WebSocketFacade(String url, NotificationObserver notificationObserver) throws Exception {
        try {
            url = url.replace("http", "ws");
            URI socketURI = new URI(url + "/ws");
            this.notificationObserver = notificationObserver;

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            this.session = container.connectToServer(this, socketURI);

            this.session.addMessageHandler(String.class, message -> {
                ServerMessage serverMessage = new Gson().fromJson(message, ServerMessage.class);
                switch (serverMessage.getServerMessageType()) {
                    case LOAD_GAME -> notificationObserver.notify(new Gson().fromJson(message, LoadGameMessage.class));
                    case ERROR -> notificationObserver.notify(new Gson().fromJson(message, ErrorMessage.class));
                    case NOTIFICATION -> notificationObserver.notify(new Gson().fromJson(message, NotificationMessage.class));
                };
            });
        } catch(Exception error) {
            throw new Exception("Something wrong in websocket facade");
        }
    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {}

    public void connect(String authToken, int gameID) throws Exception {
        try {
            var command = new UserGameCommand(UserGameCommand.CommandType.CONNECT, authToken, gameID);
            this.session.getBasicRemote().sendText(new Gson().toJson(command));
        } catch(Exception error) {
            throw new Exception("oopsies in websocketfacade connect"); // change handling
        }
    }

    public void makeMove(String authToken, int gameID, ChessMove move) throws Exception {
        try {
            var command = new MakeMoveCommand(UserGameCommand.CommandType.MAKE_MOVE, authToken, gameID, move);
            this.session.getBasicRemote().sendText(new Gson().toJson(command));
        } catch(Exception error) {
            throw new Exception("oopsies in websocketfacade makeMove"); // change handling
        }
    }

    public void resign(String authToken, int gameID) throws Exception {
        try {
            var command = new UserGameCommand(UserGameCommand.CommandType.RESIGN, authToken, gameID);
            this.session.getBasicRemote().sendText(new Gson().toJson(command));
        } catch(Exception error) {
            throw new Exception("oopsies in websocketfacade resign"); // change handling
        }
    }

    public void leave(String authToken, int gameID) throws Exception {
        try {
            var command = new UserGameCommand(UserGameCommand.CommandType.LEAVE, authToken, gameID);
            this.session.getBasicRemote().sendText(new Gson().toJson(command));
        } catch(Exception error) {
            throw new Exception("oopsies in websocketfacade leave"); // change handling
        }
    }
}
