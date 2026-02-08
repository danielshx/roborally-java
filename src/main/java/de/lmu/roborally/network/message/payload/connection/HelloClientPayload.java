package de.lmu.roborally.network.message.payload.connection;

import de.lmu.roborally.network.message.payload.Payload;

public class HelloClientPayload implements Payload {

    private final String protocol;

    public HelloClientPayload(String protocol) {
        this.protocol = protocol;
    }

    public String getProtocol() {
        return protocol;
    }
}
