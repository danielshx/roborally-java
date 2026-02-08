package de.lmu.roborally.network.message;

/**
 * Wraps a {@link Message} with metadata about its sender.
 * <p>
 * This is used to identify the origin of a client message on the server side.
 * 
 * @see de.lmu.roborally.network.server.ServerMessageDispatcher#dispatch(MessageContext) dispatch(MessageContext)
 * */
public record MessageContext(int senderID, Message message) {
}
