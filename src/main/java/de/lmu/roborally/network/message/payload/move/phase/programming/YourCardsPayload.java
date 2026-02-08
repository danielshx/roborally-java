package de.lmu.roborally.network.message.payload.move.phase.programming;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

import java.util.List;

public class YourCardsPayload implements Payload {

    private final List<CardType> cardsInHand;

    public YourCardsPayload(List<CardType> cardsInHand) {
        this.cardsInHand = cardsInHand;
    }

    public List<CardType> getCardsInHand() {
        return cardsInHand;
    }
}
