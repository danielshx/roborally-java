package de.lmu.roborally.network.message.payload.lobby;

import de.lmu.roborally.network.message.payload.Payload;

import java.util.List;

public class SelectMapPayload implements Payload {

    private final List<String> availableMaps;

    public SelectMapPayload(List<String> availableMaps) {
        this.availableMaps = availableMaps;
    }

    public List<String> getAvailableMaps() {
        return availableMaps;
    }
}
