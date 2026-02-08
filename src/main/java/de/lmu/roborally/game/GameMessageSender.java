package de.lmu.roborally.game;

import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.server.ClientSession;
import de.lmu.roborally.network.server.SessionRegistry;
import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Handles sending messages to clients during card execution.
 * Simplified version that works with your ServerMessageService system.
 */
public class GameMessageSender {
    private static final Logger logger = LogManager.getLogger(GameMessageSender.class);
    // messageService is no longer needed, therefore removed
    private final SessionRegistry sessionRegistry;
    // Queue for delayed messages
    private final BlockingQueue<DelayedMessage> messageQueue = new LinkedBlockingQueue<>();

    @Setter
    @Getter
    private Game game;
    private boolean gameEnded = false;

    public GameMessageSender(SessionRegistry sessionRegistry) {
        this.sessionRegistry = sessionRegistry;
        startDelayedMessageThread();
    }

    /**
     * Send message to all clients (broadcast)
     * Note: This is a simplified implementation - proper broadcast would iterate through all sessions
     */
    public void broadcast(Message message) {
        if (message != null && sessionRegistry != null && !gameEnded) {
            logger.info("Broadcasting message: " + message.messageType());
            sessionRegistry.broadcastMessage(message); // revised
        }
    }

    /**
     * Send message to specific client
     */
    public void send(Message message, int clientId) {
        if (message != null && sessionRegistry != null && !gameEnded) {
            ClientSession session = sessionRegistry.getSession(clientId);
            if (session != null) {
                session.sendMessage(message);
            }
        }
    }

    /**
     * Send message with delay (for animations)
     */
    public void sendWithDelay(Message message) {
        if (message != null && !gameEnded) {
            messageQueue.add(new DelayedMessage(message, -1, 500)); // -1 = broadcast
        }
    }

    /**
     * Send message to specific client with delay
     */
    public void sendWithDelay(Message message, int clientId) {
        if (message != null && !gameEnded) {
            messageQueue.add(new DelayedMessage(message, clientId, 500));
        }
    }

    /**
     * Send multiple messages with delay
     */
    public void sendWithDelay(List<Message> messages) {
        if (messages != null && !gameEnded) {
            for (Message message : messages) {
                sendWithDelay(message);
            }
        }
    }

    /**
     * Start thread for processing delayed messages
     */
    private void startDelayedMessageThread() {
        Thread delayedMessageThread = new Thread(() -> {
            Thread.currentThread().setName("GameMessageSenderThread");
            while (!Thread.currentThread().isInterrupted()) {
                try {
                    DelayedMessage delayedMessage = messageQueue.take();

                    if (delayedMessage.clientId == -1) {
                        // Broadcast message
                        broadcast(delayedMessage.message);
                    } else {
                        // Send to specific client
                        send(delayedMessage.message, delayedMessage.clientId);
                    }

                    // Wait before sending next message
                    Thread.sleep(delayedMessage.delay);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });

        delayedMessageThread.setDaemon(true);
        delayedMessageThread.start();
    }

    /**
     * Helper class for delayed messages
     */
    private static class DelayedMessage {
        final Message message;
        final int clientId;
        final long delay;

        DelayedMessage(Message message, int clientId, long delay) {
            this.message = message;
            this.clientId = clientId;
            this.delay = delay;
        }
    }

    /**
     * Empty sender for testing purposes
     */
    public static class EmptySender extends GameMessageSender {
        public EmptySender() {
            super(null);
        }

        @Override
        public void broadcast(Message message) {
            // Do nothing
        }

        @Override
        public void send(Message message, int clientId) {
            // Do nothing
        }

        @Override
        public void sendWithDelay(Message message) {
            // Do nothing
        }

        @Override
        public void sendWithDelay(Message message, int clientId) {
            // Do nothing
        }
    }
}
