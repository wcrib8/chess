package model.responses;

import chess.ChessGame;

public record ConnectResult(ChessGame game, String connectMessage) {
}
