package client;

import chess.*;
import ui.Repl;
import websocket.RemoteGateway;


public class ClientMain {
    public static void main(String[] args) {
        String serverUrl = "http://localhost:8080";
        try {
//            var remote = new RemoteGateway(serverUrl);
//            var client = new Client(remote);
//            new Repl(client).run();
            var repl = new Repl();
            var remote = new RemoteGateway(serverUrl, repl);
            repl.setClient(new Client(remote));
            repl.run();
        } catch(Exception error) {
            System.out.printf("Unable to start server: %s%n", error.getMessage());
        }
    }
}
