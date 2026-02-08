package de.lmu.roborally.network.client;

import de.lmu.roborally.common.JSONUtility;
import de.lmu.roborally.network.message.Message;
import lombok.Getter;
import lombok.Setter;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Handles network-related communication on the client side.
 * <p>
 * This class is responsible for managing the connection to the server.
 * It creates and starts a {@link ServerListener} thread used for receiving server messages.
 *
 * @see Message
 * */
public class ClientNetworkService {

    private static final String DEFAULT_HOST = "localhost";
    private static final int DEFAULT_PORT = 8080;
    private static final Logger logger = LogManager.getLogger(ClientNetworkService.class);
    private final ExecutorService listenerExecutor;
    private Socket socket;
    private PrintWriter out;
    // Setter to resolve circular dependency with ClientMessageDispatcher
    @Setter
    @Getter
    private ClientMessageDispatcher messageDispatcher;

    public ClientNetworkService() {
        this.listenerExecutor = Executors.newSingleThreadExecutor();
    }

    /**
     * Attempts to establish a connection to the server with the default host {@value DEFAULT_HOST} and port {@value  DEFAULT_PORT}.
     *
     * @return {@code true} if the attempt was successful, {@code false} otherwise
     * */
    public boolean connect() {
        logger.info("Connecting with default settings...");
        return connect(DEFAULT_HOST, DEFAULT_PORT);
    }

    /**
     * Attempts to establish a connection to the server with the specified host and port.
     *
     * @param host the IP address or host name of the server to connect to
     * @param port the port number on which the server is listening to
     * @return {@code true} if the attempt was successful, {@code false} otherwise
     * */
    public boolean connect(String host, int port) {
        logger.info("Attempting to connect to server at {}: {}", host, port);
        try {
            socket = new Socket(host, port);

            out = new PrintWriter(new OutputStreamWriter(socket.getOutputStream(),
                    StandardCharsets.UTF_8), true);

            ServerListener listener = new ServerListener(socket, this, messageDispatcher);

            listenerExecutor.submit(() -> {
                Thread currentThread = Thread.currentThread();
                currentThread.setName("ServerListener");
                listener.run();
            });
            logger.info("Successfully connected to the server.");
            return true;
        } catch (IOException e) {
            logger.error("Failed to connect to server at {}: {}.", host, port, e);
            return false;
        }
    }

    /**
     * Gracefully closes the connection to the server.
     * */
    public void disconnect() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
                logger.info("Client manually disconnected.");
            }
        } catch (IOException e) {
            logger.error("Error disconnecting from server", e);
        }
    }

    /**
     * Sends a message to the server.
     *
     * @param message the message to be sent
     * */
    public synchronized void sendMessage(Message message) {
        if (message == null) {
            logger.error("Attempted to call sendMessage with null argument.");
            return;
        }

        if (out != null) {
            String messageJSON = JSONUtility.GSON.toJson(message);
            out.println(messageJSON);
            logger.debug("Sent '{}' message to server.", message.messageType());
        } else {
            logger.error("Attempted to send a message but not connected.");
        }
    }

}
