package de.lmu.roborally.network.message.payload.move;

import de.lmu.roborally.network.message.payload.Payload;

public class CurrentPlayerPayload implements Payload {

    private final int clientID;

    public CurrentPlayerPayload(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }
}
