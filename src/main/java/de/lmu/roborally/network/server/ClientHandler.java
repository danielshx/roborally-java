package de.lmu.roborally.network.server;

import de.lmu.roborally.common.JSONUtility;
import de.lmu.roborally.game.Game;
import de.lmu.roborally.network.message.Message;
import de.lmu.roborally.network.message.MessageContext;
import de.lmu.roborally.network.message.MessageType;
import de.lmu.roborally.network.message.factory.ServerMessageFactory;
import de.lmu.roborally.network.message.payload.connection.HelloServerPayload;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.Socket;
import java.net.SocketTimeoutException;
import java.nio.charset.StandardCharsets;

/**
 * Handles communication with a single connected client.
 * <p>
 * This class implements {@link Runnable} and is executed as a separate thread by {@link Server}.<br>
 * It is responsible for verifying the client's protocol compatibility, creating a session and processing messages.
 *
 * @see ClientSession
 * */
public class ClientHandler implements Runnable {

    private static final Logger logger = LogManager.getLogger(ClientHandler.class);
    private static final int SOCKET_TIMEOUT_MS = 1000;
    private static final int CLIENT_TIMEOUT_MS = 10000;
    private static final int HEARTBEAT_INTERVAL_MS = 5000;
    private final Socket clientSocket;
    private final ServerMessageService messageService;
    private final SessionRegistry sessionRegistry;
    private final Lobby lobby;
    private final Game game;
    private final String protocolVersion;
    private long lastHeartbeatSent;
    private long lastHeartbeatReceived;
    private PrintWriter out;
    private BufferedReader in;
    // Initial value is null instead of 0 (0 could be a valid client ID); used for safe session removal during cleanup
    private Integer clientID;

    public ClientHandler(Socket clientSocket, ServerMessageService messageService,
                         SessionRegistry sessionRegistry, Lobby lobby, Game game, String protocolVersion) {
        this.clientSocket = clientSocket;
        this.messageService = messageService;
        this.sessionRegistry = sessionRegistry;
        this.lobby = lobby;
        this.game = game;
        this.protocolVersion = protocolVersion;
    }

    /**
     * This method begins by waiting for an initial {@code HELLO_SERVER} message, which includes a protocol version.
     * If the protocol is supported, a {@link ClientSession} is created and registered with the {@link SessionRegistry}.
     * <p>
     * Once the session is established, the main loop is entered where:
     * <ul>
     *     <li>Incoming client messages are read and dispatched.</li>
     *     <li>A heartbeat is maintained to detect disconnects and timeouts.</li>
     *     <li>Proper resource cleanup is performed in case of errors or disconnects.</li>
     * </ul>
     * */
    @Override
    public void run() {
        try {
            logger.info("Connection received from {}. Starting client protocol validation...",
                    getIDForLog());

            out = new PrintWriter(new OutputStreamWriter(clientSocket.getOutputStream(),
                    StandardCharsets.UTF_8), true);
            in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));

            // Protocol validation step

            Message helloClientMessage = ServerMessageFactory.createHelloClientMessage(protocolVersion);

            final int MAX_HANDSHAKE_ATTEMPTS = 3;
            final int HANDSHAKE_TIMEOUT_MS = 100000;
            clientSocket.setSoTimeout(HANDSHAKE_TIMEOUT_MS);

            String clientResponseJSON;
            boolean isValidated = false;

            // Initialize isAI variable so it can be extracted from payload if the protocol validation succeeds
            boolean isAI = false;
            try {
                for (int i = 1; i <= MAX_HANDSHAKE_ATTEMPTS; i++) {
                    logger.debug("Sending protocol validation request...");
                    sendMessage(helloClientMessage);
                    clientResponseJSON = in.readLine();

                    if (clientResponseJSON == null) {
                        logger.warn("Client {} disconnected during protocol validation.",
                                getIDForLog());
                        cleanup();
                        return;
                    }

                    Message response = JSONUtility.GSON.fromJson(clientResponseJSON, Message.class);
                    logger.debug("Received protocol validation response.");

                    if (response.messageType() == MessageType.HELLO_SERVER &&
                            response.messageBody() instanceof HelloServerPayload payload) {
                        if (payload.getProtocol().equals(protocolVersion)) {
                            // Protocol validation successful
                            logger.info("Protocol validation successful.");
                            isValidated = true;
                            // Extract isAI value from payload so it can be added to client session
                            isAI = payload.isAI();
                            break;
                        } else {
                            logger.warn("Client connection rejected due to protocol mismatch. Server: {}, Client {}.",
                                    protocolVersion, payload.getProtocol());
                            sendMessage(ServerMessageFactory.
                                    createErrorMessage("Protocol version mismatch."));
                            cleanup();
                            return;
                        }
                    } else {
                        logger.warn("Client sent invalid message type during protocol validation.");
                        sendMessage(ServerMessageFactory.
                                createErrorMessage("Invalid message during protocol validation."));
                    }
                }
            } catch (SocketTimeoutException e) {
                logger.warn("Client failed to respond during protocol validation.");
                cleanup();
                return;
            }

            if (!isValidated) {
                logger.warn("Protocol validation failed after {} attempts.", MAX_HANDSHAKE_ATTEMPTS);
                cleanup();
                return;
            }

            // Register authenticated client
            clientID = lobby.generateUniqueID();
            logger.info("Client registered with ID: {}.", clientID);
            ClientSession clientSession = new ClientSession(clientID, clientSocket, isAI);
            sessionRegistry.register(clientID, clientSession);

            sessionRegistry.getSession(clientID).sendMessage(ServerMessageFactory.createWelcomeMessage(clientID));

            // Main listening loop

            // Set socket timeout to one second so it can regularly send/receive heartbeats
            clientSocket.setSoTimeout(1000);
            // Initialize heartbeat timers
            this.lastHeartbeatSent = System.currentTimeMillis();
            this.lastHeartbeatReceived = System.currentTimeMillis();

            String messageJSON;
            while (!clientSocket.isClosed()) {
                try {
                    messageJSON = in.readLine();

                    if (messageJSON != null) {
                        Message message = JSONUtility.GSON.fromJson(messageJSON, Message.class);

                        if (message.messageType() == MessageType.ALIVE) {
                            logger.trace("Received '{}' message from client {}.",
                                    message.messageType(), getIDForLog());
                            this.lastHeartbeatReceived = System.currentTimeMillis();
                        } else {
                            logger.debug("Received '{}' message from client {}.",
                                    message.messageType(), getIDForLog());
                            messageService.submit(new MessageContext(clientID, message));
                        }
                    } else {
                        logger.info("Client {} disconnected gracefully.", getIDForLog());
                        break;
                    }
                } catch (SocketTimeoutException e) {
                    long currentTime = System.currentTimeMillis();

                    // Check how long it has been since last 'ALIVE' message received
                    if (currentTime - lastHeartbeatReceived >= CLIENT_TIMEOUT_MS) {
                        logger.warn("Client {} timed out. No 'ALIVE' message received for {} ms.",
                                clientID, CLIENT_TIMEOUT_MS);
                        break;
                    }

                    // Check if it is time to send a new 'ALIVE' message
                    if (currentTime - lastHeartbeatSent >= HEARTBEAT_INTERVAL_MS) {
                        sessionRegistry.getSession(clientID).sendMessage(ServerMessageFactory.createAliveMessage());
                        this.lastHeartbeatSent = currentTime;
                    }
                }
            }
        } catch (IOException e) {
            logger.warn("Connection to client {} lost. {}.", getIDForLog(), e.getMessage());
        } catch (Exception e) {
            // e.g. JsonSyntaxException
            logger.error("Unexpected error in handler for client {}.", getIDForLog(), e);
        } finally {
            cleanup();
        }
    }

    /**
     * Helper method for performing resource cleanup in case of disconnect or fatal error.
     * */
    private void cleanup() {
        // Unregister the client, but only if it has successfully been assigned an ID
        logger.debug("Starting resource cleanup for client {}...", getIDForLog());
        if (clientID != null) {
            sessionRegistry.unregister(clientID);
        }

        // Attempt to close socket
        try {
            if (clientSocket != null && !clientSocket.isClosed()) {
                clientSocket.close();
                logger.debug("Socket closed for client {}.", getIDForLog());
            }
        } catch (IOException e) {
            logger.warn("Error while closing socket for client {}: {}", getIDForLog(), e.getMessage());
        }

        // Remove player from lobby/game
        if (clientID != null) {
            boolean removePlayerSuccess = lobby.removePlayer(clientID);

            if (removePlayerSuccess) {
                // Remove player from the game and check for single player win condition
                game.removePlayer(clientID);
                sessionRegistry.broadcastMessage(ServerMessageFactory.createConnectionUpdate(clientID, false, "Remove"));
            }
        }

        logger.debug("Cleanup completed for client {}.", getIDForLog());
    }

    /**
     * Helper method for sending messages to the client during protocol verification.
     * */
    private void sendMessage(Message message) throws IOException {
        if (out == null) {
            logger.error("Attempted to send message but writer was null.");

        }
        out.println(JSONUtility.GSON.toJson(message));
        if (out.checkError()) {
            throw new IOException();
        }
        logger.debug("Sent '{}' message to client {}.", message.messageType(), getIDForLog());
    }

    /**
     * Helper method for logging.
     */
    private String getIDForLog() {
        return (clientID != null) ? clientID.toString() : String.valueOf(clientSocket.getRemoteSocketAddress());
    }
}
