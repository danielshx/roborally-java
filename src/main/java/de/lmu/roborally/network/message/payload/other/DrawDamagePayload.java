package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

import java.util.List;

public class DrawDamagePayload implements Payload {

    private final int clientID;
    private final List<CardType> cards;

    public DrawDamagePayload(int clientID, List<CardType> cards) {
        this.clientID = clientID;
        this.cards = cards;
    }

    public int getClientID() {
        return clientID;
    }

    public List<CardType> getCards() {
        return cards;
    }
}
