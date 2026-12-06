package service;

import chess.ChessGame;
import chess.ChessMove;
import dataaccess.DataAccess;
import model.data.GameData;
import model.responses.*;

import static chess.ChessGame.TeamColor.BLACK;
import static chess.ChessGame.TeamColor.WHITE;

public class GameService {
    private final DataAccess dataAccess;

    public GameService(DataAccess dataAccess) {
        this.dataAccess = dataAccess;
    }

    public ConnectResult connect(String authToken, int gameID) throws Exception {
        String message;
        GameData game = dataAccess.getGame(gameID);
        String username = dataAccess.getAuth(authToken).username(); // catch unauthorized?

        // update game first? then how have team color?

        if (game.whiteUsername().equals(username)) {
            message = String.format("%s has joined the game as white!", username);
        } else if (game.blackUsername().equals(username)) {
            message = String.format("%s has joined the game as black!", username);
        } else {
            message = String.format("%s has joined the game as a spectator!", username);
        }

        return new ConnectResult(game.game(), message); // is this the updated game?
    }

    public MakeMoveResult makeMove(String authToken, int gameID, ChessMove move) throws Exception {
        // validate authtoken, game exists, game not over, this users turn, user is color of piece being moved, move is legal
        String username = dataAccess.getAuth(authToken).username(); // catch unauthorized?
        var auth = dataAccess.getAuth(authToken);
        if (auth == null) {
            throw new Exception(); // fix
        }
        GameData game = dataAccess.getGame(gameID);
        if (game == null) {
            throw new Exception(); // fix
        }

        // check game not over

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

        return new MakeMoveResult(username, game.game(), move, enemyTeamColor); // is this the updated game?
    }

    public ResignResult resign() throws Exception {

        return new ResignResult();
    }

    public LeaveResult leave() throws Exception {
        return new LeaveResult();
    }
}
