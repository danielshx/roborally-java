package de.lmu.roborally.network.message.payload.move.phase.setup;

import de.lmu.roborally.network.message.map.Orientation;
import de.lmu.roborally.network.message.payload.Payload;

public class StartingPointTakenPayload implements Payload {

    private final int x;
    private final int y;
    private final Orientation direction;
    private final int clientID;

    public StartingPointTakenPayload(int x, int y, Orientation direction, int clientID) {
        this.x = x;
        this.y = y;
        this.direction = direction;
        this.clientID = clientID;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public Orientation getDirection() {
        return direction;
    }

    public int getClientID() {
        return clientID;
    }
}
