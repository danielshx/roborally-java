package de.lmu.roborally.network.message.payload.connection;

import de.lmu.roborally.network.message.payload.Payload;

public class WelcomePayload implements Payload {

    private final int clientID;

    public WelcomePayload(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }
}
