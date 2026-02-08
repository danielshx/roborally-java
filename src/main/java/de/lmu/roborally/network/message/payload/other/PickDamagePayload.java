package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.CardType;
import de.lmu.roborally.network.message.payload.Payload;

import java.util.List;

public class PickDamagePayload implements Payload {

    private final int count;
    private final List<CardType> availablePiles;

    public PickDamagePayload(int count, List<CardType> availablePiles) {
        this.count = count;
        this.availablePiles = availablePiles;
    }

    public int getCount() {
        return count;
    }

    public List<CardType> getAvailablePiles() {
        return availablePiles;
    }
}
