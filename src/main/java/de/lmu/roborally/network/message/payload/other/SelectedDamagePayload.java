package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

import java.util.List;

public class SelectedDamagePayload implements Payload {

    private final List<CardType> cards;

    public SelectedDamagePayload(List<CardType> cards) {
        this.cards = cards;
    }

    public List<CardType> getCards() {
        return cards;
    }
}
