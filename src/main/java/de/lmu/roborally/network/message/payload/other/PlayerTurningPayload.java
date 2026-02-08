package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.map.Orientation;
import de.lmu.roborally.network.message.payload.Payload;

public class PlayerTurningPayload implements Payload {

    private final int clientID;
    private final Orientation rotation;

    public PlayerTurningPayload(int clientID, Orientation rotation) {
        this.clientID = clientID;
        this.rotation = rotation;
    }

    public int getClientID() {
        return clientID;
    }

    public Orientation getRotation() {
        return rotation;
    }
}
