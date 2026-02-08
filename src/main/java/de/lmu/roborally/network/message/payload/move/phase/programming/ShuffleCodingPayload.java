package de.lmu.roborally.network.message.payload.move.phase.programming;

import de.lmu.roborally.network.message.payload.Payload;

public class ShuffleCodingPayload implements Payload {

    private final int clientID;

    public ShuffleCodingPayload(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }
}
