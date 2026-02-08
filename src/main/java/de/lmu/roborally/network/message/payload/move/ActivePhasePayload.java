package de.lmu.roborally.network.message.payload.move;

import de.lmu.roborally.network.message.payload.Payload;

public class ActivePhasePayload implements Payload {

    private final int phase;

    public ActivePhasePayload(int phase) {
        this.phase = phase;
    }

    public int getPhase() {
        return phase;
    }
}
