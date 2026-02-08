package de.lmu.roborally.network.message.payload.move.phase.activation;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

public class ReplaceCardPayload implements Payload {

    private final int register;
    private final CardType newCard;
    private final int clientID;

    public ReplaceCardPayload(int register, CardType newCard, int clientID) {
        this.register = register;
        this.newCard = newCard;
        this.clientID = clientID;
    }

    public int getRegister() {
        return register;
    }

    public CardType getNewCard() {
        return newCard;
    }

    public int getClientID() {
        return clientID;
    }
}
