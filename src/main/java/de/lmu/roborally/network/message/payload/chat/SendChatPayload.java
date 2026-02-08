package de.lmu.roborally.network.message.payload.chat;

import de.lmu.roborally.network.message.payload.Payload;

public class SendChatPayload implements Payload {

    private final String message;
    private final int to;

    public SendChatPayload(String message, int to) {
        this.message = message;
        this.to = to;
    }

    public String getMessage() {
        return message;
    }

    public int getTo() {
        return to;
    }
}
