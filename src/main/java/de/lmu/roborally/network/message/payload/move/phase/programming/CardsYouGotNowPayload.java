package de.lmu.roborally.network.message.payload.move.phase.programming;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

import java.util.List;

public class CardsYouGotNowPayload implements Payload {

    private final List<CardType> cards;

    public CardsYouGotNowPayload(List<CardType> cards) {
        this.cards = cards;
    }

    public List<CardType> getCards() {
        return cards;
    }
}
