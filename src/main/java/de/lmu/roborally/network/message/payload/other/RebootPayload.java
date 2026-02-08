package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.payload.Payload;

public class RebootPayload implements Payload {

    private final int clientID;

    public RebootPayload(int clientID) {
        this.clientID = clientID;
    }

    public int getClientID() {
        return clientID;
    }
}
