package de.lmu.roborally.network.message.payload.lobby;

import de.lmu.roborally.network.message.payload.Payload;

public class PlayerAddedPayload implements Payload {

    private final int clientID;
    private final String name;
    private final int figure;

    public PlayerAddedPayload(int clientID, String name, int figure) {
        this.clientID = clientID;
        this.name = name;
        this.figure = figure;
    }

    public int getClientID() {
        return clientID;
    }

    public String getName() {
        return name;
    }

    public int getFigure() {
        return figure;
    }
}
