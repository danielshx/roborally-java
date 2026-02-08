package de.lmu.roborally.network.message.payload.chat;

import de.lmu.roborally.network.message.payload.Payload;

public class ReceivedChatPayload implements Payload {

    private final String message;
    private final int from;
    private final boolean isPrivate;

    public ReceivedChatPayload(String message, int from, boolean isPrivate) {
        this.message = message;
        this.from = from;
        this.isPrivate = isPrivate;
    }

    public String getMessage() {
        return message;
    }

    public int getFrom() {
        return from;
    }

    public boolean isPrivate() {
        return isPrivate;
    }
}
