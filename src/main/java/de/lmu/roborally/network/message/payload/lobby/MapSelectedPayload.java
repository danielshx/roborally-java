package de.lmu.roborally.network.message.payload.lobby;

import de.lmu.roborally.network.message.MapType;
import de.lmu.roborally.network.message.payload.Payload;

public class MapSelectedPayload implements Payload {

    private final MapType map;

    public MapSelectedPayload(MapType map) {
        this.map = map;
    }

    public MapType getMap() {
        return map;
    }
}
