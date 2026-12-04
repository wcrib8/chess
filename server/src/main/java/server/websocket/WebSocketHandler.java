package server.websocket;

import chess.ChessMove;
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
            //saveSession(gameID, session); // implement this method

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

    private void connect(Session session, String username, UserGameCommand command) throws Exception {
        // save session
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
        connections.broadcast(session, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());

        // send board back to root
        connections.sendToRoot(session, new LoadGameMessage(ServerMessage.ServerMessageType.LOAD_GAME, game.game()));
    }

    private void makeMove(Session session, String username, MakeMoveCommand command) throws Exception {
        // validate authtoken, game exists, game not over, this users turn, user is color of piece being moved, move is legal
        var auth = dataAccess.getAuth(command.getAuthToken());
        if (auth == null) {
            throw new Exception(); // fix
        }
        GameData game = dataAccess.getGame(command.getGameID());
        if (game == null) {
            throw new Exception(); // fix
        }
        // check game not over

        // check if its this users turn //how to get
        if ( != game.game().getTeamTurn()) {
            throw new Exception(); // fix
        }
        // check user is color of piece being moved

        // apply move, makeMove checks if valid, save to db
        ChessMove move = command.getMove();
        game.game().makeMove(move); // already saved to db?  // make sure to catch the invalid move somewhere
        game.game().setTeamTurn();
        dataAccess.updateGame(game, "white", username); // need? how get player color?



        // send load game to everyone including root
        connections.broadcast(null, new LoadGameMessage(ServerMessage.ServerMessageType.LOAD_GAME, game.game()), command.getGameID());

        // send notification to all others describing move
        var message = String.format("%s moved from %s to %s", username, move.getStartPosition(), move.getEndPosition());
        connections.broadcast(session, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());

        // if check/checkmate/stalemate, send another notification
        if (game.game().isInCheckmate()) { // team color, other team only
            message = String.format("%s is in checkmate! Game over!", );// other team color's username
            connections.broadcast(null, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());
            // mark game as ended.....
        } else if (game.game().isInStalemate()) {
            message = String.format("%s is in stalemate! Game over!", );// other team color's username
            connections.broadcast(null, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());
            // mark game as ended.....
        } else if (game.game().isInCheck()) {
            message = String.format("%s is in check!", );// other team color's username
            connections.broadcast(null, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());
        }
    }

    private void leave(Session session, String username, UserGameCommand command) throws Exception {
        // remove session
        connections.remove(session);

        // if player, clear name from db
        GameData game = dataAccess.getGame(command.getGameID());
        if (game.whiteUsername().equals(username)) {
            dataAccess.updateGame(game, "WHITE", null);
        } else if (game.blackUsername().equals(username)) {
            dataAccess.updateGame(game, "BLACK", null);
        }

        // send notification
        var message = String.format("%s has left the game", username);
        connections.broadcast(session, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());
    }

    private void resign(Session session, String username, UserGameCommand command) throws Exception {
        // observers cant resign, player cant resign twice, nobody can resign once game is over
        GameData game = dataAccess.getGame(command.getGameID());
        if (!game.whiteUsername().equals(username) && !game.blackUsername().equals(username)) {
            throw new Exception("oopsies resign"); // fix later
        }
        // check if game is over?

        // mark the game as over?

        // send notification to everyone including root
        var message = String.format("%s has resigned!", username);
        connections.broadcast(null, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());
    }

    private void sendMessage(Session session, int gameID, ServerMessage message) {

    }
}
