package de.lmu.roborally.network.message.payload.card;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

public class CardPlayedPayload implements Payload {

    private final int clientID;
    private final CardType card;

    public CardPlayedPayload(int clientID, CardType card) {
        this.clientID = clientID;
        this.card = card;
    }

    public int getClientID() {
        return clientID;
    }

    public CardType getCard() {
        return card;
    }
}
