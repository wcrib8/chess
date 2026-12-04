package client;

import client.exceptions.InvalidInputException;
import model.requests.*;
import model.responses.*;
import websocket.GameGateway;

import java.util.Arrays;
import static java.lang.Integer.parseInt;

public class Client {
    private State state = State.SIGNED_OUT;
    private String authToken = null;
    private final GameGateway remote;
    private String teamColor = null;

    public Client(GameGateway remote) {
        this.remote = remote;

    }

    public String evaluateState(String prompt) {
        String[] tokens = prompt.toLowerCase().split(" ");
        String command = (tokens.length > 0) ? tokens[0] : prompt;
        String[] params = Arrays.copyOfRange(tokens, 1, tokens.length);
        return switch (state) {
            case SIGNED_IN -> evaluatePromptSignedIn(command, params);
            case GAME -> evaluatePromptGame(command, params);
            default -> evaluatePromptSignedOut(command, params);
        };
    }

    private String evaluatePromptSignedOut(String command, String[] params) {
        try {
            return switch (command) {
                case "help" -> help(params);
                case "quit" -> "quitting, thanks for playing homeslice ^3^";
                case "register" -> register(params);
                case "login" -> login(params);
                default -> throw new InvalidInputException("Error: " + command + " is not an available option, type 'help' to see options.");
            };
        } catch(Exception error) {
            return error.getMessage();
        }
    }

    private String evaluatePromptSignedIn(String command, String[] params) {
        try {
            return switch (command) {
                case "help" -> help(params);
                case "logout" -> logout(params);
                case "create" -> createGame(params);
                case "list" -> listGames(params);
                case "play" -> playGame(params);
                case "observe" -> observeGame(params);
                default -> throw new InvalidInputException("Error: " + command + " is not an available option, type 'help' to see options.");
            };
        } catch(Exception error) {
            return error.getMessage();
        }
    }

    private String evaluatePromptGame(String command, String[] params) {
        try {
            return switch (command) {
                case "help" -> help(params); // maybe change what help prints for game state?
                case "redraw" -> redraw(params);
                case "move" -> makeMove(params);
                case "leave" -> leave(params);
                case "resign" -> resign(params);
                case "highlight" -> highlightMoves(params);
                default -> throw new InvalidInputException("Error: " + command + " is not an available option, type 'help' to see options.");
            };
        } catch(Exception error) {
            return error.getMessage();
        }

        /* phase 6 tips:
          Command Pattern for UI: Instead of a large switch statement in the ChessClient to handle user input,
          you could use the Command Pattern to map strings to specific executable objects.

          Dependency Injection: Instead of the ServerFacade creating the communicators internally,
          you could "inject" them via the constructor. This makes the code even more flexible and easier to test.

          Error Handling Middleware: Implementing a centralized way to handle network timeouts and malformed JSON
          would make the WebsocketCommunicator cleaner and more resilient.
         */

        // have websocket facade that will handle certain endpoints, initiate messages based on different actions


    }

    public String help(String[] params) throws Exception { // no params check, prolly not important
        if (params.length != 0) {
            throw new InvalidInputException("Error: help requires no extra inputs, just type 'help'");
        }
        if (state == State.SIGNED_OUT) {
            return """
                Available actions, type commands in the format shown:
                  register <USERNAME> <PASSWORD> <EMAIL> : to create an account
                  login <USERNAME> <PASSWORD> : to login to existing account
                  quit : exit the chess application
                  help : displays available actions""";
        } else if (state == State.GAME) {
            return """
                    redraw : to redraw the current chess board
                    move <POSITION> <POSITION> : to make a move. Example: move 1b 2a
                    highlight <POSITION> : to highlight a specified pieces possible moves
                    resign : to forfeit a game
                    leave : to leave a game, whether playing or spectating
                    help : displays available actions""";
        }
        return """
            Available actions, type commands in the format shown:
              logout : sign out of your account
              create <NAME> : create a new chess game
              list : show a list of available games
              play <ID> [WHITE|BLACK] : join a game with its ID and choose your team color
              observe <ID> : spectate a game
              help : displays available actions""";
    }

    public String register(String[] params) throws Exception {
        if (params.length != 3) {
            throw new InvalidInputException("Error: register needs username, password, and email separated by one space");
        }
        RegisterResult result = remote.register(new RegisterRequest(params[0], params[1], params[2]));
        authToken = result.authToken();
        state = State.SIGNED_IN;
        return "Registered user: " + params[0];
    }

    public String login(String[] params) throws Exception {
        if (params.length != 2) {
            throw new InvalidInputException("Error: login needs username and password separated by one space");
        }
        LoginResult result = remote.login(new LoginRequest(params[0], params[1]));
        authToken = result.authToken();
        state = State.SIGNED_IN;
        return "Logged in as " + params[0];
    }

    public String logout(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: logout requires no extra inputs, just type 'logout'");
        }
        remote.logout(new LogoutRequest(authToken));
        state = State.SIGNED_OUT;
        return "logged out";
    }

    public String createGame(String[] params) throws Exception {
        if (params.length != 1) {
            throw new InvalidInputException("Error: create takes one word for the name of your chess game after 'create' and a space");
        }
        remote.createGame(new CreateGameRequest(authToken, params[0]));
        return String.format("Created game %s", params[0]);
    }

    public String listGames(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: list requires no extra inputs, just type 'list'");
        }
        ListGamesResult result = remote.listGames(new ListGamesRequest(authToken));
        StringBuilder gameList = new StringBuilder();
        for (int gameNum=0; gameNum < result.games().size(); gameNum++) {
            var white = result.games().get(gameNum).whiteUsername();
            var whiteName = (white != null) ? white : "*not taken yet*";
            var black = result.games().get(gameNum).blackUsername();
            var blackName = (black != null) ? black : "*not taken yet*";

            gameList.append(gameNum+1).append(". ").append(result.games().get(gameNum).gameName())
                    .append(" | white player: ").append(whiteName)
                    .append(" | black player: ").append(blackName)
                    .append("\n");
        }

        // if empty list have placeholder string
        if (result.games().isEmpty()) {
            return "no games yet!";
        }
        return String.valueOf(gameList);
    }

    public String playGame(String[] params) throws Exception {
        if (params.length != 2) {
            throw new InvalidInputException("Error: play needs the chosen game's ID and then the chosen team color separated by a space");
        }
        int gameID;
        try {
            gameID = parseInt(params[0]);
        } catch(Exception error) {
            throw new InvalidInputException("Error: gameID is specified first, and should only be a number separated by spaces");
        }
        remote.joinGame(new JoinGameRequest(authToken, params[1].toUpperCase(), gameID));

        state = State.GAME;
        teamColor = params[1];
        return String.format("joined game %s as team %s", params[0], teamColor);
    }

    public String observeGame(String[] params) throws Exception {
        if (params.length != 1) {
            throw new InvalidInputException("Error: observe only needs the ID of the game you want to spectate");
        }
        remote.joinGame(new JoinGameRequest(authToken, "SPECTATOR", parseInt(params[0]))); // change string and int
        // observers don't call the join endpoint?

        state = State.GAME;
        teamColor = "spectator";
        return String.format("spectating game %s", params[0]);
    }

    public String redraw(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: redraw requires no extra inputs, just type 'redraw'");
        }

        return "";
    }

    public String makeMove(String[] params) throws Exception {
        // board updates to show that move, updates all players/viewers

        return "";
    }

    public String highlightMoves(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: highlight requires no extra inputs, just type 'highlight'");
        }
        // highlights specified pieces possible moves
        return "";
    }

    public String resign(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: resign requires no extra inputs, just type 'resign'");
        }
        // prompt user to confirm, if yes game is over, not left game yet tho
        return "";
    }

    public String leave(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: leave requires no extra inputs, just type 'leave'");
        }
        // removes user, back to post login ui, alerts clients
        return "";
    }

    public State getState() {
        return state;
    }

    public void changeState() {
        state = State.SIGNED_IN; // temporary function for phase 5, delete later
    }

    public String getTeamColor() {
        return teamColor;
    }
}
