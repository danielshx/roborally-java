package de.lmu.roborally.network.message.payload.move.phase.programming;

import de.lmu.roborally.network.message.payload.Payload;

public class NotYourCardsPayload implements Payload {

    private final int clientID;
    private final int cardsInHand;

    public NotYourCardsPayload(int clientID, int cardsInHand) {
        this.clientID = clientID;
        this.cardsInHand = cardsInHand;
    }

    public int getClientID() {
        return clientID;
    }

    public int getCardsInHand() {
        return cardsInHand;
    }
}
