package de.lmu.roborally.network.message.payload.move.phase.programming;

import de.lmu.roborally.network.message.payload.Payload;

public class CardSelectedPayload implements Payload {

    private final int clientID;
    private final int register;
    private final boolean filled;

    public CardSelectedPayload(int clientID, int register, boolean filled) {
        this.clientID = clientID;
        this.register = register;
        this.filled = filled;
    }

    public int getClientID() {
        return clientID;
    }

    public int getRegister() {
        return register;
    }

    public boolean isFilled() {
        return filled;
    }
}
