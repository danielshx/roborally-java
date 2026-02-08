package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.map.Orientation;
import de.lmu.roborally.network.message.payload.Payload;

public class RebootDirectionPayload implements Payload {

    private final Orientation direction;

    public RebootDirectionPayload(Orientation direction) {
        this.direction = direction;
    }

    public Orientation getDirection() {
        return direction;
    }
}
