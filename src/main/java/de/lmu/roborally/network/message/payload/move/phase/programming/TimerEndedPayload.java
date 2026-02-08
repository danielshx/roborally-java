package de.lmu.roborally.network.message.payload.move.phase.programming;

import de.lmu.roborally.network.message.payload.Payload;

import java.util.List;

public class TimerEndedPayload implements Payload {

    private final List<Integer> clientIDs;

    public TimerEndedPayload(List<Integer> clientIDs) {
        this.clientIDs = clientIDs;
    }

    public List<Integer> getClientIDs() {
        return clientIDs;
    }
}
