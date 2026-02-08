package de.lmu.roborally.network.message.payload.lobby;

import de.lmu.roborally.network.message.payload.Payload;

public class SetStatusPayload implements Payload {

    private final boolean ready;

    public SetStatusPayload(boolean ready) {
        this.ready = ready;
    }

    public boolean isReady() {
        return ready;
    }
}
