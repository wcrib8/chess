package websocket;

import client.ServerFacade;
import model.data.*;
import model.requests.*;
import model.responses.*;

public class RemoteGateway implements GameGateway {
    private final ServerFacade serverFacade;
    private final WebSocketFacade ws;

    public RemoteGateway(String serverUrl, NotificationObserver notificationObserver) throws Exception {
        this.serverFacade = new ServerFacade(serverUrl);
        this.ws = new WebSocketFacade(serverUrl, notificationObserver); // have web socket make its own object? take out and let client implement?
    }

    @Override
    public RegisterResult register(RegisterRequest request) throws Exception {
        return serverFacade.register(request);
    }

    @Override
    public LoginResult login(LoginRequest request) throws Exception {
        return serverFacade.login(request);
    }

    @Override
    public void logout(LogoutRequest request) throws Exception {
        serverFacade.logout(request);
    }

    @Override
    public CreateGameResult createGame(CreateGameRequest request) throws Exception {
        return serverFacade.createGame(request);
    }

    @Override
    public ListGamesResult listGames(ListGamesRequest request) throws Exception {
        return serverFacade.listGames(request);
    }

    @Override
    public void joinGame(JoinGameRequest request) throws Exception { // use this one? or separate into play and observe?
        serverFacade.joinGame(request);
    }

    @Override
    public void playGame(JoinGameRequest request) throws Exception {
        serverFacade.joinGame(request);
    }

    @Override
    public void observeGame(JoinGameRequest request) throws Exception {
        serverFacade.joinGame(request);
    }

    @Override
    public void connect(String authToken, int gameID) throws Exception {
        ws.connect(authToken, gameID);
    }

    @Override
    public void makeMove(String authToken, int gameID) throws Exception {
        ws.makeMove(authToken, gameID);
    }

    @Override
    public void resign(String authToken, int gameID) throws Exception {
        ws.resign(authToken, gameID);
    }

    @Override
    public void leave(String authToken, int gameID) throws Exception {
        ws.leave(authToken, gameID);
    }
}
