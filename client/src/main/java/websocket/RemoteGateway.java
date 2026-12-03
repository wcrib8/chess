package websocket;

import client.ServerFacade;
import model.requests.*;
import model.responses.*;

public class RemoteGateway implements GameGateway {
    private final ServerFacade serverFacade;
    private final WebSocketFacade ws;

    public RemoteGateway(String serverUrl, NotificationObserver notificationObserver) throws Excetpion {
        this.serverFacade = new ServerFacade(serverUrl);
        this.ws = new WebSocketFacade(serverUrl, notificationObserver);
    }

    @Override
    public RegisterResult register(RegisterRequest request) throws Exception {

    }

    @Override
    public LoginResult login(LoginRequest request) throws Exception {

    }

    @Override
    public void logout(LogoutRequest request) throws Exception {

    }

    @Override
    public CreateGameResult createGame(CreateGameRequest request) throws Exception {

    }

    @Override
    public ListGamesResult listGames(ListGamesRequest request) throws Exception {

    }

    @Override
    public void joinGame(JoinGameRequest request) throws Exception { // use this one? or separate into play and observe?

    }

    @Override
    public void playGame(JoinGameRequest request) throws Exception {

    }

    @Override
    public void observeGame(JoinGameRequest request) throws Exception {

    }

    @Override
    public void makeMove() throws Exception {

    }

    @Override
    public void resign() throws Exception {

    }

    @Override
    public void leave() throws Exception {

    }
}
