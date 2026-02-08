package de.lmu.roborally.network.message.payload.move.phase.setup;

import de.lmu.roborally.network.message.payload.Payload;

public class SetStartingPointPayload implements Payload {

    private final int x;
    private final int y;

    public SetStartingPointPayload(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }
}
