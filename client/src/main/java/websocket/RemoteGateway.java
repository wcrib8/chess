package websocket;

import client.ServerFacade;
import model.requests.*;

public class RemoteGateway implements GameGateway {
    private final ServerFacade serverFacade;
    private final WebSocketFacade ws;

    public RemoteGateway(String serverUrl, NotificationObserver notificationObserver) throws Excetpion {
        this.serverFacade = new ServerFacade(serverUrl);
        this.ws = new WebSocketFacade(serverUrl, notificationObserver);
    }

    @Override
    public void register(RegisterRequest request) throws Exception {

    }

    @Override
    public void login(LoginRequest request) throws Exception {

    }

    @Override
    public void logout(LogoutRequest request) throws Exception {

    }

    @Override
    public void createGame(CreateGameRequest request) throws Exception {

    }

    @Override
    public void listGames(ListGamesRequest request) throws Exception {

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
