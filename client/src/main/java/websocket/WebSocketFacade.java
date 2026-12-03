package websocket;

import jakarta.websocket.*;

public class WebSocketFacade extends Endpoint {

    Session session;
    NotificationObseerver notificationObserver;

    public WebSocketFacade(String url, NotificationObserver notificationObserver) throws Exception {

    }
}
