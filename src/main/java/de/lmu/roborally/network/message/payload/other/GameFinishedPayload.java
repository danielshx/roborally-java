package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.payload.Payload;

public class GameFinishedPayload implements Payload {

    private final int clientID;

    public GameFinishedPayload(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }
}
