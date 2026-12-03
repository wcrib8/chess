package server.websocket;

import com.google.gson.Gson;
import org.eclipse.jetty.websocket.api.Session;
import io.javalin.websocket.*;
import server.exceptions.UnauthorizedException;
import websocket.commands.UserGameCommand;

import javax.management.Notification;
import javax.swing.*;
import java.io.IOException;

public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    private final ConnectionManager connections = new ConnectionManager();

    @Override
    public void handleConnect(WsConnectContext ctx) {
        ctx.enableAutomaticPings();
        System.out.println("Websocket connected");
    }

    @Override
    public void handleMessage(WsMessageContext ctx) throws Exception {
        int gameID = -1;
        Session session = ctx.session;

        try {
            //Action action = new Gson().fromJson(ctx.message(), Action.class);
            // or use other serializer?   // deserialize again for make move?
            UserGameCommand command = new Gson().fromJson(ctx.message(), UserGameCommand.class);
            gameID = command.getGameID();
            String username = getUsername(command.getAuthToken());
            saveSession(gameID, session);

            switch (command.getCommandType()) {
                case CONNECT -> connect(session, username, command);
                case MAKE_MOVE -> makeMove(session, username, command);
                case LEAVE -> leave(session, username, command);
                case RESIGN -> resign(session, username, command);
                // have 4 subclasses for each?
            }
        } catch (UnauthorizedException error) {
            sendMessage(session, gameID, new ErrorMessage("Error: unauthorized"));
        } // catch other exception??
    }
    //        var response = Map.of("response", ctx.message());
//        ctx.send(new Gson().toJson(response));


    // server will send load game, notification, and error messages

    @Override
    public void handleClose(WsCloseContext ctx) {
        System.out.println("WebSocket closed");
    }

//    private void enter(String visitorName, Session session) throws IOException {
//        connections.add(session);
//        var message = String.format("%s is in the shop", visitorName); // change to chess version...
//        var notification = new Notification(Notification.Type.ARRIVAL, message);
//        connections.broadcast(session, notification);
//    }

//    private void exit(String visitorName, Session session) throws IOException {
//        var message = String.format("%s left the shop", visitorName); // change to chess...
//        var notification = new Notification(Notification.Type.DEPARTURE, message);
//        connections.broadcast(session, notification);
//        connections.remove(session);
//    }

    private void connect(Session session, String username, UserGameCommand command) {
        // send load game message back to root client
        connections.add

        // send notification message to all other clients
    }

    private void makeMove(Session session, String username, UserGameCommand command) {

    }

    private void leave(Session session, String username, UserGameCommand command) {

    }

    private void resign(Session session, String username, UserGameCommand command) {

    }
}
