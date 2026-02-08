package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.payload.Payload;

public class MovementPayload implements Payload {

    private final int clientID;
    private final int x;
    private final int y;


    public MovementPayload(int clientID, int x, int y) {
        this.clientID = clientID;
        this.x = x;
        this.y = y;
    }

    public int getClientID() {
        return clientID;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
