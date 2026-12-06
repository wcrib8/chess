package server.websocket;

import chess.InvalidMoveException;
import com.google.gson.Gson;
import model.responses.*;
import org.eclipse.jetty.websocket.api.Session;
import io.javalin.websocket.*;
import server.exceptions.UnauthorizedException;
import service.GameService;
import websocket.commands.*;
import websocket.messages.*;
import javax.swing.*;
import static websocket.messages.ServerMessage.ServerMessageType.*;


public class WebSocketHandler implements WsConnectHandler, WsMessageHandler, WsCloseHandler {
    //public static final ServerMessage.ServerMessageType SERVER_MESSAGE_TYPE = ServerMessage.ServerMessageType.NOTIFICATION;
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
        //int gameID = -1;
        Session session = ctx.session;

        try {
            UserGameCommand command = gson.fromJson(ctx.message(), UserGameCommand.class);
            //gameID = command.getGameID();

            switch (command.getCommandType()) {
                case CONNECT -> connect(session, command);
                case MAKE_MOVE -> makeMove(session, gson.fromJson(ctx.message(), MakeMoveCommand.class));
                case LEAVE -> leave(session, command);
                case RESIGN -> resign(session, command);
            }
        } catch (UnauthorizedException error) {
            connections.sendToRoot(session, new ErrorMessage(ERROR, "Error: Unauthorized"));
        } catch (InvalidMoveException error) {
            connections.sendToRoot(session, new ErrorMessage(ERROR, "Error: invalid move"));
        } catch (Exception error) {
            connections.sendToRoot(session, new ErrorMessage(ERROR, "Error: unknown error in websocket handler"));
        }
    }

    @Override
    public void handleClose(WsCloseContext ctx) {
        System.out.println("WebSocket closed");
        connections.remove(ctx.session);
        // more? delete connection?
    }

    private void connect(Session session, UserGameCommand command) throws Exception {
        ConnectResult result = gameService.connect(command.getAuthToken(), command.getGameID());

        // save session
        connections.add(command.getGameID(), session);

        // send board back to root
        connections.sendToRoot(session, new LoadGameMessage(LOAD_GAME, result.game()));

        // send notification that person joined
        connections.broadcast(session, new NotificationMessage(NOTIFICATION, result.connectMessage()), command.getGameID());
    }

    private void makeMove(Session session, MakeMoveCommand command) throws Exception {
        int gameID = command.getGameID();
        MakeMoveResult result = gameService.makeMove(command.getAuthToken(), gameID, command.getMove());

        // send load game to everyone including root
        connections.broadcast(null, new LoadGameMessage(LOAD_GAME, result.game()), gameID); // or result game id?

        // send notification to all others describing move
        var message = String.format("%s moved piece from %s to %s", result.username(), result.move().getStartPosition(), result.move().getEndPosition());
        connections.broadcast(session, new NotificationMessage(NOTIFICATION, message), gameID);

        // check, checkmate, or stalemate
        if (result.statusMessage() != null) {
            connections.broadcast(null, new NotificationMessage(NOTIFICATION, result.statusMessage()), gameID);
        }
    }

    private void leave(Session session, UserGameCommand command) throws Exception {
        LeaveResult result = gameService.leave(command.getAuthToken(), command.getGameID());

        // remove session
        connections.remove(session);

        // send notification
        var message = String.format("%s has left the game", result.username());
        connections.broadcast(session, new NotificationMessage(NOTIFICATION, message), command.getGameID());
    }

    private void resign(Session session, UserGameCommand command) throws Exception {
        ResignResult result = gameService.resign(command.getAuthToken(), command.getGameID());

        // send notification to everyone including root
        var message = String.format("%s has resigned!", result.username());
        connections.broadcast(null, new NotificationMessage(NOTIFICATION, message), command.getGameID());
    }

    private void sendMessage(Session session, int gameID, ServerMessage message) {

    }
}
