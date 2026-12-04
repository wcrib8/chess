package websocket;

import com.google.gson.Gson;
import jakarta.websocket.*;
import websocket.messages.ServerMessage;

import java.net.URI;

public class WebSocketFacade extends Endpoint {

    Session session;
    NotificationObserver notificationObserver;

    //, NotificationObserver notificationObserver
    public WebSocketFacade(String url, NotificationObserver notificationObserver) throws Exception {
        try {
            url = url.replace("http", "ws");
            URI socketURI = new URI(url + "/ws");
            this.notificationObserver = notificationObserver;

            WebSocketContainer container = ContainerProvider.getWebSocketContainer();
            this.session = container.connectToServer(this, socketURI);

            this.session.addMessageHandler(String.class, message -> {
                ServerMessage serverMessage = new Gson().fromJson(message, ServerMessage.class);
                notificationObserver.notify(serverMessage);
            });
        } catch(Exception error) {
            throw new Exception("something wrong websocket facade"); // change what exceptions I catch and throw!!!!
        }
    }

    @Override
    public void onOpen(Session session, EndpointConfig endpointConfig) {}

    // connect, make move, leave, resign
    public void connect() throws Exception {// what parameters?
        try {

        } catch(Exception error) {
            throw new Exception("oopsies in websocketfacade connect"); // change handling
        }
    }

    public void makeMove() throws Exception { // move parameter?
        try {

        } catch(Exception error) {
            throw new Exception("oopsies in websocketfacade makeMove"); // change handling
        }
    }

    public void resign() throws Exception {
        try {

        } catch(Exception error) {
            throw new Exception("oopsies in websocketfacade resign"); // change handling
        }
    }

    public void leave() throws Exception {
        try {

        } catch(Exception error) {
            throw new Exception("oopsies in websocketfacade leave"); // change handling
        }
    }
}
