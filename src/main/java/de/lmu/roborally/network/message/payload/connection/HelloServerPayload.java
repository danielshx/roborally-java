package de.lmu.roborally.network.message.payload.connection;

import de.lmu.roborally.network.message.payload.Payload;

public class HelloServerPayload implements Payload {

    private final String group;
    private final boolean isAI;
    private final String protocol;

    public HelloServerPayload(String group, boolean isAI, String protocol) {
        this.group = group;
        this.isAI = isAI;
        this.protocol = protocol;
    }

    public String getGroup() {
        return group;
    }

    public boolean isAI() {
        return isAI;
    }

    public String getProtocol() {
        return protocol;
    }
}
