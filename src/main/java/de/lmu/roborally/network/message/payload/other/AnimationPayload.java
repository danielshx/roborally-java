package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.payload.Payload;

public class AnimationPayload implements Payload {

    // Change type to enum if this Payload is actually needed
    private final String type;

    public AnimationPayload(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
