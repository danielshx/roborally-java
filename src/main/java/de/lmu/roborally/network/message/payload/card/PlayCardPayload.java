package de.lmu.roborally.network.message.payload.card;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

public class PlayCardPayload implements Payload {

    private final CardType card;

    public PlayCardPayload(CardType card) {
        this.card = card;
    }

    public CardType getCard() {
        return card;
    }
}
