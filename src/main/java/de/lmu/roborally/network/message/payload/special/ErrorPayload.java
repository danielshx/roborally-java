package de.lmu.roborally.network.message.payload.special;

import de.lmu.roborally.network.message.payload.Payload;

public class ErrorPayload implements Payload {

    private final String error;

    public ErrorPayload(String error) {
        this.error = error;
    }

    public String getError() {
        return error;
    }
}
