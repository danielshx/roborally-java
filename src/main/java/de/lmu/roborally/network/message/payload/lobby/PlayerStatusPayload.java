package de.lmu.roborally.network.message.payload.lobby;

import de.lmu.roborally.network.message.payload.Payload;

public class PlayerStatusPayload implements Payload {
    private final int clientID;
    private final boolean ready;

    public PlayerStatusPayload(int clientID, boolean ready) {
        this.clientID = clientID;
        this.ready = ready;
    }

    public int getClientID() {
        return clientID;
    }

    public boolean isReady() {
        return ready;
    }
}
