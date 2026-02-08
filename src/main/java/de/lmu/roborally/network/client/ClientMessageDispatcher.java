package de.lmu.roborally.network.client;

import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.factory.ClientMessageFactory;
import de.lmu.roborally.network.message.payload.Payload;
import de.lmu.roborally.network.message.payload.connection.AlivePayload;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Consumer;


/**
 * Dispatches incoming messages from the server to the appropriate message handlers.
 * <p>
 * This class is responsible for dispatching server messages received by {@link ServerListener} and routing them to
 * the correct handling logic.
 *
 * @see Message
 * */
public class ClientMessageDispatcher {

    private static final Logger logger = LogManager.getLogger(ClientMessageDispatcher.class);
    protected final ClientNetworkService networkService;
    private final Map<MessageType, Consumer<Message>> messageHandlers = new EnumMap<>(MessageType.class);

    public ClientMessageDispatcher(ClientNetworkService networkService) {
        this.networkService = networkService;
        registerHandlers();
    }

    /**
     * Registers a handler for a specific {@link MessageType} with the dispatcher.
     * <p>
     * This method allows the dispatcher to allow type-safe message handling by associating a message type with both
     * a target {@link Payload} class and a corresponding handler.
     * @param <T> the type of the payload object
     * @param type the type of the message to process
     * @param payloadType the class name of the expected payload type
     * @param handler a consumer that will process the received server message
     * */
    public <T extends Payload> void registerHandler(MessageType type, Class<T> payloadType,
                                                    Consumer<T> handler) {

        Consumer<Message> wrapper = (message) -> {
            Payload payload = message.messageBody();

            if (payloadType.isInstance(payload)) {
                T typedPayload = payloadType.cast(payload);
                handler.accept(typedPayload);
            } else {
                logger.error("Mismatched payload for message type '{}' from server. Expected '{}' but got '{}'.",
                        type, payloadType.getSimpleName(), payload.getClass().getSimpleName());
            }
        };

        messageHandlers.put(type, wrapper);
        logger.debug("Registered handler for message type: {}", type);
    }

    /**
     * Registers all message handlers supported on the client side.
     * <p>
     * This message centralizes the handler configuration to keep the dispatcher setup clean and maintainable.
     * */
    public void registerHandlers() {
        registerHandler(MessageType.ALIVE, AlivePayload.class, payload -> {
            networkService.sendMessage(ClientMessageFactory.createAliveMessage());
        });

        // @see RRClientMessageDispatcher
    }

    /**
     * Dispatches a received server message to the corresponding handler based on its {@link MessageType}.
     *
     * @param message the message to dispatch
     * */
    public void dispatch(Message message) {

        if (message == null) {
            logger.warn("A null message was dispatched. Message will be ignored.");
            return;
        }

        MessageType type = message.messageType();
        //logger.info("Dispatching message of type '{}' sent by server...", type);
        Consumer<Message> handler = messageHandlers.get(type);

        if (handler != null) {
            //logger.debug("Found handler for message type '{}'. Invoking now...", type);
            handler.accept(message);
        } else {
            logger.warn("No handler registered for message type '{}'. Message sent by server will be ignored.",
                    type);
        }
    }
}
