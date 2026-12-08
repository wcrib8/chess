package dataaccess;

import model.data.AuthData;
import model.data.GameData;
import model.data.UserData;

import java.util.ArrayList;
import java.util.HashMap;

public class MemoryDataAccess implements DataAccess {
    private final HashMap<String, UserData> users = new HashMap<>();
    private final HashMap<String, AuthData> authorized = new HashMap<>();
    private final ArrayList<GameData> games = new ArrayList<>();

    public MemoryDataAccess() {}
    // void insertUser(UserData u) throws DataAccessException
    // from masteryLS for reference

    public void clear() {
        users.clear();
        authorized.clear();
        games.clear();
    }

    public void createUser(UserData userData) {
        users.put(userData.username(), userData);
    }

    public UserData getUser(String username) {
        return users.get(username);
    }

    public int numUsers() {
        return users.size();
    }

    public int createGame(GameData gameData) {
        games.add(gameData);
        return games.size()-1;
    }

    public GameData getGame(int gameID) {
        for (GameData game : games) {
            if (game.gameID() == gameID) {
                return game;
            }
        }
        return null;
    }

    public ArrayList<GameData> listGames() {
        return games;
    }

    public void updateGame(GameData gameData, String playerColor, String username) {
        for (GameData game : games) {
            if (game.gameID() == gameData.gameID()) {
                if (playerColor.equals("WHITE")) {
                    games.add(new GameData(game.gameID(), username, game.blackUsername(), game.gameName(), game.game()));
                } else {
                    games.add(new GameData(game.gameID(), game.whiteUsername(), username, game.gameName(), game.game()));
                }
                games.remove(game);
                return;
            }
        }
    }

    public void updateGameplay(GameData gameData) {
    }

    public void createAuth(AuthData authData) {
        authorized.put(authData.authToken(), authData);
    }

    public AuthData getAuth(String authToken) {
        return authorized.get(authToken);
    }

    public void deleteAuth(AuthData authData) {
        authorized.remove(authData.authToken());
    }

    public int numAuthTokens() {return authorized.size();}
}
