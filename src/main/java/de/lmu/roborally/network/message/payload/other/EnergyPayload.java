package de.lmu.roborally.network.message.payload.other;

import de.lmu.roborally.network.message.EnergySource;
import de.lmu.roborally.network.message.payload.Payload;

public class EnergyPayload implements Payload {

    private final int clientID;
    private final int count;
    private final EnergySource source;

    public EnergyPayload(int clientID, int count, EnergySource source) {
        this.clientID = clientID;
        this.count = count;
        this.source = source;
    }

    public int getClientID() {
        return clientID;
    }

    public int getCount() {
        return count;
    }

    public EnergySource getSource() {
        return source;
    }
}
