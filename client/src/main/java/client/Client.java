package client;

import chess.*;
import client.exceptions.InvalidInputException;
import model.requests.*;
import model.responses.*;
import websocket.GameGateway;

import java.util.Arrays;
import java.util.Scanner;

import static java.lang.Integer.parseInt;

public class Client {
    private State state = State.SIGNED_OUT;
    private String authToken = null;
    private final GameGateway remote;
    private String teamColor = null;
    //private ChessGame myGame = null;
    private int myGameID = -1;
    private ChessPosition highlightPosition = null;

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
                    move <POSITION> <POSITION> : to make a move. Example: move b1 a2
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
        remote.joinGame(new JoinGameRequest(authToken, params[1].toUpperCase(), gameID)); // or play game?
        remote.connect(authToken, gameID);

        state = State.GAME;
        myGameID = gameID;
        teamColor = params[1];
        return String.format("joined game %s as team %s", params[0], teamColor);
    }

    public String observeGame(String[] params) throws Exception {
        if (params.length != 1) {
            throw new InvalidInputException("Error: observe only needs the ID of the game you want to spectate");
        }
        int gameID = parseInt(params[0]);
        remote.joinGame(new JoinGameRequest(authToken, "SPECTATOR", gameID));
        remote.connect(authToken, gameID);
        // observers don't call the join endpoint? just ws?

        state = State.GAME;
        myGameID = gameID;
        teamColor = "spectator";
        return String.format("spectating game %s", params[0]);
    }

    public String redraw(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: redraw requires no extra inputs, just type 'redraw'");
        }
        return "redrawing board";
    }

    public String makeMove(String[] params) throws Exception {
        if (params.length != 2) {
            throw new InvalidInputException("Error: move requires 2 extra inputs, the beginning position, " +
                    "and ending position of the piece you want to move");
        }
        if (params[0].length() != 2 || params[1].length() != 2) {
            throw new InvalidInputException("Error: move input positions need to be a character followed by a number, " +
                    "separated by a space");
        }

        // letter and number check
        var initialColumn = params[0].charAt(0);
        var initialRow = params[0].charAt(1);
        var finalColumn = params[1].charAt(0);
        var finalRow = params[1].charAt(1);

        int initialRowNum;
        int finalRowNum;
        if (!(Character.isLetter(initialColumn)) || !(Character.isLetter(finalColumn))) {
            throw new InvalidInputException("Error: ensure your move input positions start with a letter to the corresponding column!");
        }
        try {
            initialRowNum = Character.getNumericValue(initialRow);
            finalRowNum = Character.getNumericValue(finalRow);
        } catch(Exception error) {
            throw new InvalidInputException("Error: ensure your move input positions end with a number to the corresponding row!");
        }

        // change column letter to number
        int initialColumnNum = convertColumnToNum(initialColumn, "initial");
        int finalColumnNum = convertColumnToNum(finalColumn, "final");

        // check that rows are not 0 or 9
        if (initialRowNum == 0 || initialRowNum == 9 || finalRowNum == 0 || finalRowNum == 9) {
            throw new InvalidInputException("Error: your initial or final row position cannot be 0 or 9, recheck the board");
        }

        // send off
        ChessMove move = new ChessMove(new ChessPosition(initialRowNum, initialColumnNum),
                new ChessPosition(finalRowNum, finalColumnNum), null); // null for promotion piece?
        remote.makeMove(authToken, myGameID, move);

        return "made move!";
    }

    public String highlightMoves(String[] params) throws Exception {
        if (params.length != 1) {
            throw new InvalidInputException("Error: highlight requires one extra input, the specified piece");
        }
        if (params[0].length() != 2) {
            throw new InvalidInputException("Error: highlight input needs to be a character (column) followed by a number (row)");
        }

        var column = params[0].charAt(0);
        var row = params[0].charAt(1);
        int rowNum;
        if (!(Character.isLetter(column))) {
            throw new InvalidInputException("Error: ensure your highlight input position starts with a letter to the corresponding column!");
        }
        try {
            rowNum = Character.getNumericValue(row);
        } catch(Exception error) {
            throw new InvalidInputException("Error: ensure your highlight input position ends with a number to the corresponding row!");
        }

        // change column letter to number
        int columnNum = convertColumnToNum(column, "");

        // check that rows are not 0 or 9
        if (rowNum == 0 || rowNum == 9) {
            throw new InvalidInputException("Error: your row position cannot be 0 or 9, recheck the board");
        }

        highlightPosition = new ChessPosition(rowNum, columnNum);

        // highlights specified pieces possible moves. call valid moves, redraw with those moves highlighted
        return "highlighting possible moves";
    }

    public String resign(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: resign requires no extra inputs, just type 'resign'");
        }
        // prompt user to confirm, if yes game is over, not left game yet tho
        System.out.println("Are you sure you want to resign and forfeit the game? type 'yes' to resign");
        Scanner scanner = new Scanner(System.in);
        String prompt = scanner.nextLine();
        if (prompt.equals("yes")) {
            remote.resign(authToken, myGameID); // same thing, local gameID? or game object, no param needed?
            return "Resigned from the game. Leave to play or observe another game";
        }
        return "Resign failed";
    }

    public String leave(String[] params) throws Exception {
        if (params.length != 0) {
            throw new InvalidInputException("Error: leave requires no extra inputs, just type 'leave'");
        }
        // removes user, back to post login ui, alerts clients
        remote.leave(authToken, myGameID); // don't input gameID, just local one?
        state = State.SIGNED_IN;
        myGameID = -1;
        return "You have left the game";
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

    private int convertColumnToNum(Character column, String columnOrder) throws Exception {
        return switch (column) {
            case 'a' -> 1;
            case 'b' -> 2;
            case 'c' -> 3;
            case 'd' -> 4;
            case 'e' -> 5;
            case 'f' -> 6;
            case 'g' -> 7;
            case 'h' -> 8;
            default -> throw new InvalidInputException("Error: your " + columnOrder + "column is not a letter option on the board, try again");
        };
    }

    public ChessPosition getHighlightPosition() {
        return highlightPosition;
    }
}
