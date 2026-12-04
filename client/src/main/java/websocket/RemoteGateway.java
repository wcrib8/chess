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
    public void makeMove() throws Exception {
        ws.makeMove();
    }

    @Override
    public void resign() throws Exception {
        ws.resign();
    }

    @Override
    public void leave() throws Exception {
        ws.leave();
    }
}
