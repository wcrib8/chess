package websocket;

import model.requests.*;
import model.responses.*;

public interface GameGateway { // maybe not all void?
    RegisterResult register(RegisterRequest request) throws Exception;

    LoginResult login(LoginRequest request) throws Exception;

    void logout(LogoutRequest request) throws Exception;

    CreateGameResult createGame(CreateGameRequest request) throws Exception;

    ListGamesResult listGames(ListGamesRequest request) throws Exception;

    void joinGame(JoinGameRequest request) throws Exception;

    void playGame(JoinGameRequest request) throws Exception;

    void observeGame(JoinGameRequest request) throws Exception;

    void makeMove() throws Exception;

    void resign() throws Exception;

    void leave() throws Exception;

    // redraw or highlight need??
}
