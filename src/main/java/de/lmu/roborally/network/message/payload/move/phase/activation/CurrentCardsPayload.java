package de.lmu.roborally.network.message.payload.move.phase.activation;

import de.lmu.roborally.network.message.ActiveCard;
import de.lmu.roborally.network.message.payload.Payload;

import java.util.List;

public class CurrentCardsPayload implements Payload {

    private final List<ActiveCard> activeCards;

    public CurrentCardsPayload(List<ActiveCard> activeCards) {
        this.activeCards = activeCards;
    }

    public List<ActiveCard> getActiveCards() {
        return activeCards;
    }
}
