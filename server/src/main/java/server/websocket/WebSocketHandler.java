package server.websocket;

import com.google.gson.Gson;
import dataaccess.DataAccess;
import model.data.GameData;
import org.eclipse.jetty.websocket.api.Session;
import io.javalin.websocket.*;
import server.exceptions.UnauthorizedException;
import websocket.commands.*;
import websocket.messages.*;
import javax.management.Notification;
import javax.swing.*;


public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    private final ConnectionManager connections = new ConnectionManager();
    private final DataAccess dataAccess;

    public WebSocketHandler(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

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
            // deserialize again for make move?
            UserGameCommand command = new Gson().fromJson(ctx.message(), UserGameCommand.class);
            gameID = command.getGameID();
            String username = dataAccess.getUser(command.getAuthToken()).username();
            saveSession(gameID, session); // implement this method

            switch (command.getCommandType()) {
                case CONNECT -> connect(session, username, command);
                case MAKE_MOVE -> makeMove(session, username, (MakeMoveCommand) command);
                case LEAVE -> leave(session, username, command);
                case RESIGN -> resign(session, username, command);
                // have 4 subclasses for each?
            }
        } catch (Exception error) { // unauthorized exception?
            sendMessage(session, gameID, new ErrorMessage(ServerMessage.ServerMessageType.ERROR, "Error: unauthorized"));
        } // catch other exceptions??
    }

    @Override
    public void handleClose(WsCloseContext ctx) {
        System.out.println("WebSocket closed");
        // more? delete connection?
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

    // every command has type, authtoken, and gameid
    private void connect(Session session, String username, UserGameCommand command) throws Exception {
        // send load game message back to root client, notification to everyone else
        connections.add(command.getGameID(), session);

        // send notification that person joined
        String message;
        GameData game = dataAccess.getGame(command.getGameID());
        if (game.whiteUsername().equals(username)) {
            message = String.format("%s has joined the game as white!", username);
        } else if (game.blackUsername().equals(username)) {
            message = String.format("%s has joined the game as black!", username);
        } else {
            message = String.format("%s has joined the game as a spectator!", username);
        }
        connections.broadcast(session, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message));

        // send board back to root

    }

    private void makeMove(Session session, String username, MakeMoveCommand command) {
        // validate authtoken, game exists, game not over, this users turn, user is color of piece being moved, move is legal

        // apply the move and save to db

        // send load game to everyone including root

        // send notification to all others describing move

        // if check/checkmate/stalemate, send another notification

        //connections.
    }

    private void leave(Session session, String username, UserGameCommand command) {
        //connections.remove(); // username? or session?

        // if player, clear name from db

        // remove connection from manager

        // send notification

    }

    private void resign(Session session, String username, UserGameCommand command) {
        // observers cant resign, player cant resign twice, nobody can resign once game is over

        // mark the game as over

        // send notification to everyone including root
    }

    private void saveSession(int gameID, Session session) {
        // do what?
    }

    private void sendMessage(Session session, int gameID, ServerMessage message) {

    }
}
