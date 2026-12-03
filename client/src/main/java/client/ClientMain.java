package client;

import chess.*;
import ui.Repl;
import websocket.RemoteGateway;


public class ClientMain {
    public static void main(String[] args) {
        String serverUrl = "http://localhost:8080";
        try {
            // view object?
            var remote = new RemoteGateway(serverUrl, );
            var client = new Client(remote);
            new Repl(client).run(); // relp also takes a view object? prolly just need repl
        } catch(Exception error) {
            System.out.printf("Unable to start server: %s%n", error.getMessage());
        }
    }
}
