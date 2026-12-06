package server.websocket;

import chess.ChessGame;
import chess.ChessMove;
import com.google.gson.Gson;
import model.data.GameData;
import model.responses.*;
import org.eclipse.jetty.websocket.api.Session;
import io.javalin.websocket.*;
import server.exceptions.UnauthorizedException;
import service.GameService;
import websocket.commands.*;
import websocket.messages.*;
import javax.management.Notification;
import javax.swing.*;

import static chess.ChessGame.TeamColor.BLACK;
import static chess.ChessGame.TeamColor.WHITE;
import static websocket.messages.ServerMessage.ServerMessageType.*;


public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    public static final ServerMessage.ServerMessageType SERVER_MESSAGE_TYPE = ServerMessage.ServerMessageType.NOTIFICATION;
    private final ConnectionManager connections = new ConnectionManager();
    private final GameService gameService;
    private final Gson gson = new Gson();

    public WebSocketHandler(GameService gameService) {
        this.gameService = gameService;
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
            UserGameCommand command = gson.fromJson(ctx.message(), UserGameCommand.class);
            gameID = command.getGameID();
            //String username = dataAccess.getUser(command.getAuthToken()).username();  can do this in service
            //saveSession(gameID, session); // implement this method; do this with connections.add

            switch (command.getCommandType()) {
                case CONNECT -> connect(session, command);
                case MAKE_MOVE -> makeMove(session, (MakeMoveCommand) command);
                case LEAVE -> leave(session, command);
                case RESIGN -> resign(session, command);
                // have 4 subclasses for each?
            }
        } catch (Exception error) { // unauthorized exception? prolly handle in service..?
            sendMessage(session, gameID, new ErrorMessage(ERROR, "Error: unauthorized"));
        } // catch other exceptions??
    }

    @Override
    public void handleClose(WsCloseContext ctx) {
        System.out.println("WebSocket closed");
        // more? delete connection?
    }

    private void connect(Session session, UserGameCommand command) throws Exception {
        // save session
        connections.add(command.getGameID(), session);

        // send notification that person joined
        ConnectResult result = gameService.connect(command.getAuthToken(), command.getGameID());
        connections.broadcast(session, new NotificationMessage(SERVER_MESSAGE_TYPE, result.connectMessage()), command.getGameID());

        // send board back to root
        connections.sendToRoot(session, new LoadGameMessage(ServerMessage.ServerMessageType.LOAD_GAME, result.game()));
    }

    private void makeMove(Session session, MakeMoveCommand command) throws Exception {
//        // validate authtoken, game exists, game not over, this users turn, user is color of piece being moved, move is legal
//        var auth = dataAccess.getAuth(command.getAuthToken());
//        if (auth == null) {
//            throw new Exception(); // fix
//        }
//        GameData game = dataAccess.getGame(command.getGameID());
//        if (game == null) {
//            throw new Exception(); // fix
//        }
        // check game not over

//        // check if its this users turn //how to get
//        ChessGame.TeamColor rootTeamColor = null;
//        if (username.equals(game.whiteUsername())) {
//            rootTeamColor = WHITE;
//        } else if (username.equals(game.blackUsername())) {
//            rootTeamColor = BLACK;
//        }
//        if (rootTeamColor != game.game().getTeamTurn()) {
//            throw new Exception(); // fix
//        }
//        // check user is color of piece being moved

//        // apply move, makeMove checks if valid, save to db
//        ChessMove move = command.getMove();
//        game.game().makeMove(move); // already saved to db?  // make sure to catch the invalid move somewhere
//        if (rootTeamColor == WHITE) {
//            game.game().setTeamTurn(BLACK);
//        }
//        game.game().setTeamTurn();
//        dataAccess.updateGame(game, "white", username); // need? how get player color?

        MakeMoveResult result = gameService.makeMove(command.getAuthToken(), command.getGameID(), command.getMove());


        // send load game to everyone including root
        connections.broadcast(null, new LoadGameMessage(ServerMessage.ServerMessageType.LOAD_GAME, result.game()), command.getGameID()); // or result game id?

        // send notification to all others describing move
        var message = String.format("%s moved from %s to %s", result.username(), result.move().getStartPosition(), result.move().getEndPosition());
        connections.broadcast(session, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());

        // if check/checkmate/stalemate, send another notification
        if (result.game().isInCheckmate(result.enemyTeamColor())) { // team color, other team only
            message = String.format("%s is in checkmate! Game over!", );// other team color's username
            connections.broadcast(null, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());
            // mark game as ended.....
        } else if (result.game().isInStalemate(result.enemyTeamColor())) {
            message = String.format("%s is in stalemate! Game over!", );// other team color's username
            connections.broadcast(null, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());
            // mark game as ended.....
        } else if (result.game().isInCheck(result.enemyTeamColor())) {
            message = String.format("%s is in check!", );// other team color's username
            connections.broadcast(null, new NotificationMessage(ServerMessage.ServerMessageType.NOTIFICATION, message), command.getGameID());
        }
    }

    private void leave(Session session, UserGameCommand command) throws Exception {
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

    private void resign(Session session, UserGameCommand command) throws Exception {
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
