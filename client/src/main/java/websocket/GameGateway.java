package websocket;

import model.requests.*;

public interface GameGateway { // maybe not all void?
    void register(RegisterRequest request) throws Exception;

    void login(LoginRequest request) throws Exception;

    void logout(LogoutRequest request) throws Exception;

    void createGame(CreateGameRequest request) throws Exception;

    void listGames(ListGamesRequest request) throws Exception;

    void playGame(JoinGameRequest request) throws Exception;

    void observeGame(JoinGameRequest request) throws Exception;

    void makeMove() throws Exception;

    void resign() throws Exception;

    void leave() throws Exception;

    // redraw or highlight need??
}
