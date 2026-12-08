package service;

import chess.ChessGame;
import chess.ChessMove;
import chess.InvalidMoveException;
import dataaccess.DataAccess;
import model.data.GameData;
import model.responses.*;
import server.exceptions.UnauthorizedException;
import websocket.exceptions.InvalidGameCommandException;

import java.util.Objects;

import static chess.ChessGame.TeamColor.BLACK;
import static chess.ChessGame.TeamColor.WHITE;


public class GameService {
    private final DataAccess dataAccess;

    public GameService(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public ConnectResult connect(String authToken, int gameID) throws Exception {
        GameData game = dataAccess.getGame(gameID);
        String username = authorized(authToken);

        String message;
        if (game.whiteUsername().equals(username)) {
            message = String.format("%s has joined the game as white!", username);
        } else if (game.blackUsername().equals(username)) {
            message = String.format("%s has joined the game as black!", username);
        } else {
            message = String.format("%s is spectating!", username);
        }

        return new ConnectResult(game.game(), message);
    }

    public MakeMoveResult makeMove(String authToken, int gameID, ChessMove move) throws Exception {
        // validate authtoken, game exists, game not over, this users turn, user is color of piece being moved, move is legal
        String username = authorized(authToken);
        GameData game = dataAccess.getGame(gameID);
        if (game == null) {
            throw new Exception("trying to play a game that doesn't exist!");
        }
        // check game not over
        if (assertGameOver(game.game())) {
            throw new InvalidMoveException("Game is over! You can't make anymore moves");
        }

        // check if its this users turn //how to get
        ChessGame.TeamColor rootTeamColor = null;
        if (username.equals(game.whiteUsername())) { // already saved to db? need to pass in team turn and team color?
            rootTeamColor = WHITE;
        } else if (username.equals(game.blackUsername())) {
            rootTeamColor = BLACK;
        }
        if (rootTeamColor != game.game().getTeamTurn()) {
            throw new InvalidGameCommandException("It's not your turn!");
        }

        // check user is color of piece being moved
        if (game.game().getBoard().getPiece(move.getStartPosition()).getTeamColor() != rootTeamColor) {
            throw new InvalidMoveException("You can't move an enemy piece!");
        }

        // check if move gets out of check, then apply move, makeMove checks if valid
        if (game.game().isInCheck(rootTeamColor)) {
            ChessGame temporaryGame = new ChessGame(game.game().getBoard(), rootTeamColor);
            temporaryGame.makeMove(move);
            if (game.game().isInCheck(rootTeamColor)) {
                throw new InvalidMoveException("Can't make this move, perform a move to get out of check!");
            }
        }
        game.game().makeMove(move);

        // set other team's turn, check for check/checkmate/stalemate, prepare message
        ChessGame.TeamColor enemyTeamColor = getEnemyColor(rootTeamColor);
        game.game().setTeamTurn(enemyTeamColor);
        String enemyUsername = getEnemyUsername(enemyTeamColor, game);
        String statusMessage = null;
        if (game.game().isInCheckmate(enemyTeamColor)) {
            statusMessage = String.format("%s is in checkmate! Game over!", enemyUsername);
            game.game().setGameOver();
        } else if (game.game().isInStalemate(enemyTeamColor)) {
            statusMessage = String.format("%s is in stalemate! Game over!", enemyUsername);
            game.game().setGameOver();
        } else if (game.game().isInCheck(enemyTeamColor)) {
            statusMessage = String.format("%s is in check!", enemyUsername);
        }

        dataAccess.updateGameplay(game);
        ChessGame newGame = dataAccess.getGame(gameID).game();
        return new MakeMoveResult(username, newGame, move, enemyTeamColor, statusMessage);
    }

    public ResignResult resign(String authToken, int gameID) throws Exception {
        // observers cant resign
        String username = authorized(authToken);
        GameData game = dataAccess.getGame(gameID);
        if (!game.whiteUsername().equals(username) && !game.blackUsername().equals(username)) {
            throw new InvalidGameCommandException("Observers can't resign!");
        }
        // check if game is over, nobody can resign (players not resigning twice check here? just once game over?)
        if (assertGameOver(game.game())) {
            throw new InvalidGameCommandException("Game is over! You can't resign anymore");
        }

        game.game().setGameOver();
        dataAccess.updateGameplay(game);
        return new ResignResult(username);
    }

    public LeaveResult leave(String authToken, int gameID) throws Exception {
        // if player, clear name from db
        String username = authorized(authToken);
        GameData game = dataAccess.getGame(gameID);
        if (Objects.equals(game.whiteUsername(), username)) {
            dataAccess.updateGame(game, "WHITE", null);
        } else if (Objects.equals(game.blackUsername(), username)) {
            dataAccess.updateGame(game, "BLACK", null);
        }

        // ok leaving without resigning or game over?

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
            throw new UnauthorizedException("Error: unauthorized ");
        }
    }

    private boolean assertGameOver(ChessGame game) {
        return game.isGameOver();
    }

    private ChessGame.TeamColor getEnemyColor(ChessGame.TeamColor rootColor) {
        if (rootColor == WHITE) {
            return BLACK;
        } else {
            return WHITE;
        }
    }

    private String getEnemyUsername(ChessGame.TeamColor enemyColor, GameData game) {
        if (enemyColor == WHITE) {
            return game.whiteUsername();
        } else {
            return game.blackUsername();
        }
    }
}
