package de.lmu.roborally.network.server;

import de.lmu.roborally.game.Game;
import de.lmu.roborally.network.message.MessageContext;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Central message processing service for handling messages from connected clients.
 * <p>
 * Runs in its own thread and continuously processes {@link MessageContext} instances submitted by active
 * {@link ClientHandler} threads.<br>
 * It decouples message reception from message dispatching to improve concurrency.
 *
 * @see ServerMessageDispatcher
 * */
public class ServerMessageService implements Runnable {

    private static final Logger logger = LogManager.getLogger(ServerMessageService.class);
    private final BlockingQueue<MessageContext> messageQueue;
    private final ServerMessageDispatcher dispatcher;

    public ServerMessageService(SessionRegistry sessionRegistry, Lobby lobby, Game game) {
        this.messageQueue = new LinkedBlockingQueue<>();
        this.dispatcher = new ServerMessageDispatcher(sessionRegistry, lobby, game);
    }

    /**
     * Submits a client message for processing by the server.
     *
     * @param messageContext the {@link MessageContext} the containing the client ID and message
     * */
    public void submit(MessageContext messageContext) {

        if (messageContext == null) {
            logger.warn("A null message context was submitted and will be ignored.");
            return;
        }

        // Non-blocking; ensures responsive server
        boolean success = messageQueue.offer(messageContext);

        if (success) {
            logger.trace("Successfully enqueued message from client {}.", messageContext.senderID());
        } else {
            logger.warn("Message service is overloaded with messages. Message from client {} was dropped.",
                    messageContext.senderID());
        }
    }

    /**
     * Continuously processes submitted messages.
     * <p>
     * This method blocks while waiting for messages and dispatches each {@link MessageContext} to the appropriate
     * handler.
     *
     * @see ServerMessageDispatcher#dispatch(MessageContext)  dispatch(MessageContext)
     * */
    @Override
    public void run() {
        logger.info("Message service is now running.");
        try {
            while (!Thread.currentThread().isInterrupted()) {
                MessageContext messageContext = messageQueue.take();
                try {
                    dispatcher.dispatch(messageContext);
                } catch (Exception e) {
                    logger.error("Error dispatching message {} for client {}.", messageContext.message().messageType(), messageContext.senderID(), e);
                }
            }
        } catch (InterruptedException e) {
            logger.info("Message service was interrupted and is shutting down gracefully.");

            // Restore interrupted status which was reset
            Thread.currentThread().interrupt();
        }
    }
}
