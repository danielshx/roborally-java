package de.lmu.roborally.network.message.payload.special;

import de.lmu.roborally.network.message.payload.Payload;

public class ConnectionUpdatePayload implements Payload {

    private final int clientID;
    private final boolean isConnected;
    private final String action;

    public ConnectionUpdatePayload(int clientID, boolean isConnected, String action) {
        this.clientID = clientID;
        this.isConnected = isConnected;
        this.action = action;
    }

    public int getClientID() {
        return clientID;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public String getAction() {
        return action;
    }
}
