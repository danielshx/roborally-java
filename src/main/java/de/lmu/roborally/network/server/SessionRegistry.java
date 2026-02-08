package de.lmu.roborally.network.server;

import de.lmu.roborally.network.message.Message;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.Arrays;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.stream.Collectors;

/**
 * Maintains and manages active {@link ClientSession} instances on the server.
 * <p>
 * The class provides methods to register, unregister and retrieve client session based on client IDs.<br>
 * Also supports broadcasting messages to all connected clients.
 * */
public class SessionRegistry {

    private static final Logger logger = LogManager.getLogger(SessionRegistry.class);
    private final ConcurrentMap<Integer, ClientSession> sessions = new ConcurrentHashMap<>();

    /**
     * Registers a new client session under the specified client ID.
     *
     * @param clientID the unique identifier for the connected client
     * @param clientSession the {@link ClientSession} instance to register
     * */
    public synchronized void register(int clientID, ClientSession clientSession) {
        sessions.put(clientID, clientSession);
        logger.info("Session registered for client {}.", clientID);
    }

    /**
     * Unregisters the client session associated with the specified client ID.
     *
     * @param clientID the ID of the client to remove
     * */
    public synchronized void unregister(int clientID) {
        sessions.remove(clientID);
        logger.info("Session unregistered for client {}.", clientID);
    }

    /**
     * Retrieves the client session associated with the specified client ID.
     *
     * @param clientID the ID of the client session to retrieve
     * @return the {@link ClientSession} if registered, or {@code null} otherwise
     * */
    public ClientSession getSession(int clientID) {
        return sessions.get(clientID);
    }

    /**
     * Sends a given message to all registered clients, excluding any specified client IDs.
     *
     * @param message the message to broadcast
     * @param excludedClientIDs optional list of client IDs to exclude from the broadcast
     * */
    public void broadcastMessage(Message message, Integer... excludedClientIDs) {
        if (message == null) {
            logger.error("Attempted to call broadcastMessage with null argument.");
            return;
        }

        Set<Integer> exclusionSet = Arrays.stream(excludedClientIDs).collect(Collectors.toSet());

        for (ClientSession session : sessions.values()) {
            if (!exclusionSet.contains(session.getClientID())) {
                session.sendMessage(message);
            }
        }
    }
}
