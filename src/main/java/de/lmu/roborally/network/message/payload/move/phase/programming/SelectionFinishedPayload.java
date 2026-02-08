package de.lmu.roborally.network.message.payload.move.phase.programming;

import de.lmu.roborally.network.message.payload.Payload;

public class SelectionFinishedPayload implements Payload {

    private final int clientID;

    public SelectionFinishedPayload(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }
}
