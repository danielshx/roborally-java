package de.lmu.roborally.network.server;

import de.lmu.roborally.common.JSONUtility;
import de.lmu.roborally.network.message.Message;
import lombok.Getter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

/**
 * Represents an active session with a connected client.
 * <p>
 * Each {@link ClientSession} is associated with a unique client and manages the outgoing communication to that client.<br>
 * It encapsulates client-specific information such as client ID or whether the client is AI as well as input and output
 * streams.
 * <p>
 * A session is typically created by the {@link ClientHandler} thread after successful protocol verification of the client.
 * */
public class ClientSession {

    private static final Logger logger = LogManager.getLogger(ClientSession.class);
    @Getter
    private final int clientID;
    private final Socket socket;
    @Getter
    private final boolean isAI;
    @Getter
    private final PrintWriter out;
    @Getter
    private final BufferedReader in;

    public ClientSession(int clientID, Socket socket, boolean isAI) throws IOException {
        this.clientID = clientID;
        this.socket = socket;
        this.isAI = isAI;
        this.out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(),
                StandardCharsets.UTF_8), true);
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
    }

    /**
     * Sends a message to the associated client over the network connection.
     *
     * @param message the message to be sent
     * */
    public synchronized void sendMessage(Message message) {
        if (message == null) {
            logger.error("Attempted to call sendMessage with null argument.");
            return;
        }
        String messageJSON = JSONUtility.GSON.toJson(message);
        out.println(messageJSON);
        logger.debug("'{}' Message sent to client {}.", message.messageType(), clientID);
    }
}
