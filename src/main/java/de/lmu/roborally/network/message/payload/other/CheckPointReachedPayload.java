package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.payload.Payload;

public class CheckPointReachedPayload implements Payload {

    private final int clientID;
    private final int number;

    public CheckPointReachedPayload(int clientID, int number) {
        this.clientID = clientID;
        this.number = number;
    }

    public int getClientID() {
        return clientID;
    }

    public int getNumber() {
        return number;
    }
}
