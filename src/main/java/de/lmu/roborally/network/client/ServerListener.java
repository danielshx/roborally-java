package de.lmu.roborally.network.client;

import de.lmu.roborally.common.JSONUtility;
import de.lmu.roborally.network.message.Message;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

/**
 * A background listener thread used to receive and process incoming server messages.
 * <p>
 * This class implements {@link Runnable} and is executed as a background thread by {@link ClientNetworkService}.<br>
 * Server messages are dispatched to the appropriate message handlers via {@link ClientMessageDispatcher}.
 *
 * @see Message
 * */
public class ServerListener implements Runnable {

    private static final Logger logger = LogManager.getLogger(ServerListener.class);
    private final ClientNetworkService networkService;
    private final ClientMessageDispatcher messageDispatcher;
    private final Socket socket;

    public ServerListener(Socket socket, ClientNetworkService networkService, ClientMessageDispatcher messageDispatcher) {
        this.socket = socket;
        this.networkService = networkService;
        this.messageDispatcher = messageDispatcher;
    }

    /**
     * Starts a listener loop that continuously reads and processes incoming messages from the server.
     * <p>
     * This method blocks until a message has been received from server, which is then dispatched to the appropriate
     * handler via {@link ClientMessageDispatcher}.<br>
     * It exits when the server disconnected gracefully or an IOException has been thrown.
     *
     * @see ClientNetworkService
     * */
    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String messageJSON;
            while ((messageJSON = in.readLine()) != null) {
                Message message = JSONUtility.GSON.fromJson(messageJSON, Message.class);
                logger.debug("Received message of type '{}' from server.",
                        message.messageType());
                messageDispatcher.dispatch(message);
            }
            logger.info("Server disconnected gracefully.");
        } catch (IOException e) {
            logger.warn("Connection to Server lost.", e);
        }
    }
}
