package de.lmu.roborally.network.message.payload.lobby;

import de.lmu.roborally.network.message.payload.Payload;

public class PlayerValuesPayload implements Payload {

    private final String name;
    private final int figure;

    public PlayerValuesPayload(String name, int figure) {
        this.name = name;
        this.figure = figure;
    }

    public String getName() {
        return name;
    }

    public int getFigure() {
        return figure;
    }
}
