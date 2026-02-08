package de.lmu.roborally.network.server;

import de.lmu.roborally.game.Game;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Main server class responsible for accepting client connections and initializing core components.
 * <p>
 * This class listens on a specified port for incoming client socket connections.<br>
 * For each accepted connection it creates and starts a new {@link ClientHandler} thread to manage communication with that
 * client.
 * <p>
 * During startup, it initializes the core components, such as {@link Lobby}, {@link Game}, {@link SessionRegistry} and
 * {@link ServerMessageService}.
 */
public class Server {

    private static final int DEFAULT_PORT = 8080;
    private static final int DEFAULT_MIN_PLAYER = 2;
    private static final String PROTOCOL_VERSION = "Version 1.0";
    private static final Logger logger = LogManager.getLogger(Server.class);
    private final int port;
    private final SessionRegistry sessionRegistry;
    private final ServerMessageService messageService;
    private final Lobby lobby;
    private final Game game;
    // Thread pool for better life cycle management
    private final ExecutorService clientThreadPool;
    private final Thread.UncaughtExceptionHandler uncaughtExceptionHandler;
    private Thread messageServiceThread;
    private Thread gameThread;
    private volatile boolean isRunning = false;
    private ServerSocket serverSocket;

    /**
     * Initializes the server with default settings, with the minimum player amount set to {@value #DEFAULT_MIN_PLAYER}
     * and port set to {@value  #DEFAULT_PORT}.
     * <p>
     * {@link #Server(int) Server(int minPlayer)} can be used to specify a different minimum player amount.
     * <br>
     * {@link #Server(int, int) Server(int minPlayer, int port)} can be used to additionally specify a different port.
     * <br>
     * If you just want to specify a different port, call the latter constructor with {@code minPlayer} set to
     * {@value #DEFAULT_MIN_PLAYER}, as there is no constructor that that takes a single port as argument.
     */
    public Server() {
        this(DEFAULT_MIN_PLAYER, DEFAULT_PORT);
        logger.info("No arguments specified. Using default settings.");
    }

    /**
     * Initializes the server with a specific minimum player amount and default port set to {@value #DEFAULT_PORT}.
     * <br>
     * {@link #Server(int, int) Server(int minPlayer, int port)} can be used to additionally specify a different port.
     * <br>
     * If you just want to specify a different port, call the latter constructor with {@code minPlayer} set to
     * {@value #DEFAULT_MIN_PLAYER}, as there is no constructor that that takes a single port as argument.
     * */
    public Server(int minPlayer) {
        this(minPlayer, DEFAULT_PORT);
        logger.info("No port specified. Using default port: {}.", DEFAULT_PORT);
    }

    /**
     * Initializes the server with a specific minimum player amount and port.
     *
     * @param minPlayer The minimum player amount
     * @param port The port on which the server will listen for incoming connections.
     */
    public Server(int minPlayer, int port) {
        this.port = port;
        logger.info("Minimum player amount set to '{}'.", minPlayer);
        logger.info("Initializing server at port {}...", this.port);
        this.sessionRegistry = new SessionRegistry();
        this.game = new Game(sessionRegistry);
        this.lobby = new Lobby(minPlayer, sessionRegistry, game);
        this.messageService = new ServerMessageService(sessionRegistry, lobby, game);
        this.clientThreadPool = Executors.newCachedThreadPool();
        this.uncaughtExceptionHandler = (thread, throwable) -> logger.fatal("Fatal error in thread {}.", thread.getName(), throwable);

        logger.info("Server successfully initialized.");
    }

    /**
     * Starts the server and begins listening for incoming client connections.
     */
    public void start() {
        logger.info("Starting server...");
        isRunning = true;

        messageServiceThread = new Thread(messageService, "ServerMessageServiceThread");
        messageServiceThread.setUncaughtExceptionHandler(uncaughtExceptionHandler);
        messageServiceThread.start();
        logger.info("Message service started.");

        logger.info("Initializing game...");
        gameThread = new Thread(game, "GameThread");
        gameThread.start();
        logger.info("Game initialized.");

        // Try-with-resources guarantees that server socket is closed
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            this.serverSocket = serverSocket;
            logger.info("Server started and listening at port {}...", port);

            // Second try-catch block to ensure one error during accept call doesn't crash the entire server
            try {
                while (isRunning) {
                    Socket clientSocket = serverSocket.accept();
                    logger.info("Accepted new connection from {}.", clientSocket.getRemoteSocketAddress());

                    ClientHandler clientHandler = new ClientHandler(clientSocket, messageService,
                            sessionRegistry, lobby, game, PROTOCOL_VERSION);
                    clientThreadPool.submit(() -> {
                        Thread currentThread = Thread.currentThread();

                        currentThread.setName("ClientHandler-" + clientSocket.getRemoteSocketAddress());
                        clientHandler.run();
                    });
                }
            } catch (IOException e) {
                if (isRunning) {
                    // Unexpected exception, server is supposed to be running
                    logger.error("An unexpected error occurred, preventing new connections.", e);
                } else {
                    // Expected exception, shutdown method has been called
                    logger.info("Server socket closed as part of the shutdown process.");
                }
            }
        } catch (IOException e) {
            logger.fatal("Could not start server on port {}. Is port already in use?", port, e);
        } catch (Exception e) {
            logger.fatal("An unexpected error occurred.", e);
        } finally {
            logger.info("Server main loop has terminated.");
        }
    }

    /**
     * Shuts down the server gracefully.
     * This method will close the server socket, interrupt the message service thread,
     */
    public void shutdown() {
        logger.info("Server shutdown sequence initiated.");

        isRunning = false;

        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                logger.debug("Closing server socket to interrupt accept() call...");
                serverSocket.close();
            }
        } catch (IOException e) {
            logger.error("Error while closing server socket during shutdown.", e);
        }

        if (messageServiceThread != null) {
            logger.debug("Interrupting ServerMessageService thread...");
            messageServiceThread.interrupt();
        }

        logger.info("Shutting down thread pool...");
        clientThreadPool.shutdown();

        try {
            if (!clientThreadPool.awaitTermination(3, TimeUnit.SECONDS)) {
                logger.warn("Thread pool did not terminate gracefully after 3 seconds. Forcing shutdown.");
                clientThreadPool.shutdownNow();

                if (!clientThreadPool.awaitTermination(5, TimeUnit.SECONDS)) {
                    logger.error("Thread pool did not terminate even after forceful shutdown.");
                }
            }
        } catch (InterruptedException e) {
            logger.error("Shutdown was interrupted. Forcing immediate shutdown.", e);
            clientThreadPool.shutdownNow();

            // Restore interrupted status which was reset
            Thread.currentThread().interrupt();
        }
        logger.info("Server shutdown sequence completed.");
    }
}
