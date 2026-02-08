package de.lmu.roborally.network.message;

import de.lmu.roborally.network.message.payload.Payload;

/**
 * Represents a generic message exchanged between client and server.
 * <p>
 * An instance of this class always contains a {@link MessageType} and a {@link Payload}.
 * */
public record Message(MessageType messageType, Payload messageBody) {
}
