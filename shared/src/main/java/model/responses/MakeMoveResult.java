package model.responses;

import chess.ChessGame;
import chess.ChessMove;

public record MakeMoveResult(String username, ChessGame game, ChessMove move, ChessGame.TeamColor enemyTeamColor, String statusMessage) {// have both positions instead of move?
}
