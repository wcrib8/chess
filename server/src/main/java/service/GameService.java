package service;

import chess.ChessGame;
import chess.ChessMove;
import dataaccess.DataAccess;
import model.data.GameData;
import model.responses.*;
import server.exceptions.UnauthorizedException;
import websocket.messages.NotificationMessage;

import static chess.ChessGame.TeamColor.BLACK;
import static chess.ChessGame.TeamColor.WHITE;
import static websocket.messages.ServerMessage.ServerMessageType.NOTIFICATION;

public class GameService {
    private final DataAccess dataAccess;

    public GameService(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public ConnectResult connect(String authToken, int gameID) throws Exception {
        GameData game = dataAccess.getGame(gameID);
        String username = authorized(authToken);

        String message;
        if (game.whiteUsername().equals(username)) {   // make this method
            message = String.format("%s has joined the game as white!", username);
        } else if (game.blackUsername().equals(username)) {
            message = String.format("%s has joined the game as black!", username);
        } else {
            message = String.format("%s is spectating!", username);
        }

        return new ConnectResult(game.game(), message); // is this the updated game?
    }

    public MakeMoveResult makeMove(String authToken, int gameID, ChessMove move) throws Exception {
        // validate authtoken, game exists, game not over, this users turn, user is color of piece being moved, move is legal
        String username = authorized(authToken);
        GameData game = dataAccess.getGame(gameID);
        if (game == null) {
            throw new Exception(); // fix  // need this?
        }
        assertGameNotOver(game.game());

        // check game not over

        // check what exception catches i need in handler.......


        // check if its this users turn //how to get
        ChessGame.TeamColor rootTeamColor = null;
        if (username.equals(game.whiteUsername())) { // already saved to db? need to pass in team turn and team color?
            rootTeamColor = WHITE;
        } else if (username.equals(game.blackUsername())) {
            rootTeamColor = BLACK;
        }
        if (rootTeamColor != game.game().getTeamTurn()) {
            throw new Exception(); // fix
        }
        // check user is color of piece being moved

        // apply move, makeMove checks if valid, save to db
        game.game().makeMove(move); // already saved to db?  // make sure to catch the invalid move somewhere

        ChessGame.TeamColor enemyTeamColor;
        if (rootTeamColor == WHITE) {
            enemyTeamColor = BLACK;
        }
        else {
            enemyTeamColor = WHITE;
        }
        game.game().setTeamTurn(enemyTeamColor);
        dataAccess.updateGame(game, "white", username); // need? how get player color?

        String statusMessage = null;
        if (game.game().isInCheckmate(enemyTeamColor)) { // team color, other team only
            statusMessage = String.format("%s is in checkmate! Game over!", );// other team color's username
            // mark game as ended.....
        } else if (game.game().isInStalemate(enemyTeamColor)) {
            statusMessage = String.format("%s is in stalemate! Game over!", );// other team color's username
            // mark game as ended.....
        } else if (game.game().isInCheck(enemyTeamColor)) {
            statusMessage = String.format("%s is in check!", );// other team color's username
        }

        return new MakeMoveResult(username, game.game(), move, enemyTeamColor, statusMessage); // is this the updated game?
    }

    public ResignResult resign(String authToken, int gameID) throws Exception {
        // observers cant resign, player cant resign twice, nobody can resign once game is over
        String username = authorized(authToken);
        GameData game = dataAccess.getGame(gameID);
        if (!game.whiteUsername().equals(username) && !game.blackUsername().equals(username)) { // this way? or pass in team color?
            throw new Exception("oopsies resign"); // fix later
        }
        // check if game is over?

        // mark the game as over?

        return new ResignResult(username);
    }

    public LeaveResult leave(String authToken, int gameID) throws Exception {
        // if player, clear name from db
        String username = authorized(authToken);
        GameData game = dataAccess.getGame(gameID);
        if (game.whiteUsername().equals(username)) { // check this way? or pass team color?
            dataAccess.updateGame(game, "WHITE", null);
        } else if (game.blackUsername().equals(username)) {
            dataAccess.updateGame(game, "BLACK", null);
        }

        return new LeaveResult(username);
    }

    private String authorized(String authToken) throws Exception {
        try {
            String username = dataAccess.getAuth(authToken).username();
            if (username == null) {
                throw new UnauthorizedException("Error: unauthorized");
            }
            return username;
        } catch (Exception error) {
            throw new UnauthorizedException("Error: unauthorized " + error);
        }
    }

    private void assertGameNotOver(ChessGame game) {
        // verify a game's game over attribute?
    }
}
