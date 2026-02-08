package de.lmu.roborally.network.message.payload.move.phase.programming;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

public class SelectedCardPayload implements Payload {

    private final CardType card;
    private final int register;

    public SelectedCardPayload(CardType card, int register) {
        this.card = card;
        this.register = register;
    }

    public CardType getCard() {
        return card;
    }

    public int getRegister() {
        return register;
    }
}
